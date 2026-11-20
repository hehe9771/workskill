/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.packagesign.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.client.BoundPhoneGuard;
import vip.ql.client.ClientUserApi;
import vip.ql.common.exception.CommonException;
import vip.ql.signin.api.SignInSupport;
import vip.ql.signin.api.param.GrantSignPackageParam;
import vip.ql.signin.api.support.GrantSignPackageSupport;
import vip.ql.signin.api.support.LegacySignPackageSupport;
import vip.ql.signin.api.support.BalanceLegacyDrawCap;
import vip.ql.signin.api.support.LotteryCreditSupport;
import vip.ql.signin.api.support.SignInAccountSupport;
import vip.ql.signin.api.support.SignInDrawAmountPolicy;
import vip.ql.signin.api.support.SignInOneClickSupport;
import vip.ql.member.modular.user.util.LotteryAccountResolver;
import vip.ql.signin.api.param.SignInChancePageParam;
import vip.ql.signin.api.param.SignInPackageQueryParam;
import vip.ql.signin.api.result.SignInActiveRemainItemResult;
import vip.ql.signin.api.result.SignInChanceDetailResult;
import vip.ql.signin.api.result.SignInChanceItemResult;
import vip.ql.signin.api.result.SignInChanceSummaryResult;
import vip.ql.signin.api.result.SignInOneClickResult;
import vip.ql.signin.api.result.SignInOrderPackageDetailResult;
import vip.ql.signin.api.result.SignInPoolAggResult;
import vip.ql.signin.api.result.SignInReceivedAccountStat;
import vip.ql.signin.api.result.SignInReceivedUserStat;
import vip.ql.signin.modular.packagesign.mapper.MemberFirstOrderSignMapper;
import vip.ql.signin.api.result.SignInReassignResult;
import vip.ql.signin.api.result.SignInResult;
import vip.ql.signin.api.result.SignInRules;
import vip.ql.signin.api.result.SignInUserLotteryStatResult;
import vip.ql.signin.api.result.SignInZoneChanceResult;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;
import vip.ql.signin.modular.packagesign.mapper.LegacyYzBalanceMapper;
import vip.ql.signin.modular.packagesign.service.MemberFirstOrderSignService;
import vip.ql.signin.modular.packagesign.service.SignInPackageService;
import vip.ql.signin.modular.packagesign.support.SignInIdentityResolver;
import vip.ql.signin.modular.packagesign.td.TdengineRedPacketSignMirror;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.IntSupplier;
import java.util.stream.Collectors;

/**
 * 签到到套餐服务实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class SignInPackageServiceImpl implements SignInPackageService {

    private static final String DYNAMIC_RULE_MISS_CONSECUTIVE_DAYS = "MISS_CONSECUTIVE_DAYS";

    @Resource
    private MemberFirstOrderSignService firstOrderSignService;

    @Resource
    private MemberFirstOrderSignMapper memberFirstOrderSignMapper;

    @Resource
    private LegacyYzBalanceMapper legacyYzBalanceMapper;
    @Resource
    private SignInSupport signInSupport;

    @Resource
    private ClientUserApi clientUserApi;

    @Resource
    private TdengineRedPacketSignMirror redPacketSignMirror;
    @Lazy
    @Resource
    private SignInPackageService self;

    private IntSupplier drawBasisPointSupplier =
            () -> ThreadLocalRandom.current().nextInt(
                    SignInDrawAmountPolicy.MIN_BASIS_POINT,
                    SignInDrawAmountPolicy.MAX_BASIS_POINT + 1);

    /**
     * 发放签到包：同订单同商品同体验序号已有有效包则跳过，避免重复入奖池。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void grantPackage(GrantSignPackageParam param) {
        if (param == null || param.getOrderId() == null || param.getProductId() == null || param.getBuyerUserId() == null) {
            throw new CommonException("发放签到包参数不完整");
        }
        if (param.getPayAmount() == null || param.getPayAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("发放签到包支付金额无效");
        }
        int experienceSeq = GrantSignPackageSupport.normalizeExperienceSeq(param.getExperienceSeq());
        LambdaQueryWrapper<MemberFirstOrderSign> existsQuery = new LambdaQueryWrapper<MemberFirstOrderSign>()
                .eq(MemberFirstOrderSign::getOrderId, param.getOrderId())
                .eq(MemberFirstOrderSign::getProductId, param.getProductId())
                .ne(MemberFirstOrderSign::getStatus, "CANCELLED");
        // seq=1 与历史空序号视为同一包，避免旧数据重复发
        if (experienceSeq == 1) {
            existsQuery.and(w -> w.eq(MemberFirstOrderSign::getExperienceSeq, 1)
                    .or()
                    .isNull(MemberFirstOrderSign::getExperienceSeq));
        } else {
            existsQuery.eq(MemberFirstOrderSign::getExperienceSeq, experienceSeq);
        }
        if (firstOrderSignService.count(existsQuery) > 0) {
            return;
        }

        SignInRules redRules = signInSupport.getRules();
        int balanceRatio = param.getBalanceRatio() != null ? param.getBalanceRatio()
                : ObjectUtil.defaultIfNull(redRules.getDefaultBalanceRatio(), 93);
        int signTimes = param.getSignTimes() != null && param.getSignTimes() > 0 ? param.getSignTimes()
                : ObjectUtil.defaultIfNull(redRules.getDefaultSignTimes(), 24);
        // 奖池 = 实付 × 补贴比例，第三位及以后直接舍去，不进位；不足每次 0.01 时补足到次数 × 0.01
        BigDecimal balanceTotal = param.getPayAmount().multiply(BigDecimal.valueOf(balanceRatio))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);

        BigDecimal toppedPool = SignInDrawAmountPolicy.ensureMinimumPool(balanceTotal, signTimes);
        if (toppedPool == null || toppedPool.compareTo(BigDecimal.ZERO) <= 0) {
            log.info("签到包奖池为 0，跳过发放 orderId={}, productId={}, total={}, times={}",
                    param.getOrderId(), param.getProductId(), balanceTotal, signTimes);
            return;
        }
        if (toppedPool.compareTo(balanceTotal) > 0) {
            log.info("签到包单次不足 0.01，奖池补足到每次 0.01 orderId={}, productId={}, origin={}, topped={}, times={}",
                    param.getOrderId(), param.getProductId(), balanceTotal, toppedPool, signTimes);
            balanceTotal = toppedPool;
        }

        Long signUserId = param.getBuyerUserId();
        // 代付代抽：包挂代付人，买家自己抽不到
        if ("Y".equalsIgnoreCase(param.getProxyPayLottery())
                && param.getProxyPayerId() != null) {
            signUserId = param.getProxyPayerId();
        }

        String actual = LotteryAccountResolver.normalizeAccount(param.getLotteryAccount());
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setTenantId(param.getTenantId());
        sign.setUserId(signUserId);
        sign.setOrderId(param.getOrderId());
        sign.setProductId(param.getProductId());
        sign.setTotalSignTimes(signTimes);
        sign.setSignedTimes(0);
        sign.setTotalBalanceAmount(balanceTotal);
        sign.setGrantedBalance(BigDecimal.ZERO);
        // 抵扣券改由订单 timeBasis 一次性发放，签到包不再累计 voucher
        sign.setTotalVoucherAmount(BigDecimal.ZERO);
        sign.setGrantedVoucher(BigDecimal.ZERO);
        sign.setStatus("ACTIVE");
        sign.setExperienceSeq(experienceSeq);
        sign.setLotteryAccount(actual);
        sign.setFallbackAccount(param.getFallbackAccount());
        sign.setActualAccount(actual);
        sign.setMatchedRole(param.getMatchedRole());
        sign.setUnitPayAmount(param.getPayAmount());
        sign.setSubsidyRatioSnapshot(balanceRatio);
        sign.setSignTimesSnapshot(signTimes);
        int dailySignTimes = param.getDailySignTimes() != null && param.getDailySignTimes() > 0
                ? param.getDailySignTimes() : 1;
        sign.setDailySignTimesSnapshot(dailySignTimes);
        sign.setRuleSource(param.getSignTimes() != null && param.getSignTimes() > 0 ? "PRODUCT" : "GLOBAL_DEFAULT");
        sign.setIdentityTagSnapshot(param.getIdentityTag());
        sign.setGrantedSubsidy(BigDecimal.ZERO);
        sign.setGrantedCommission(BigDecimal.ZERO);
        try {
            firstOrderSignService.save(sign);
        } catch (DuplicateKeyException e) {
            // 唯一索引撞了：并发重复发放，当幂等成功
            log.info("签到包已存在，幂等跳过 orderId={}, productId={}, experienceSeq={}",
                    param.getOrderId(), param.getProductId(), experienceSeq);
        }
    }

    /**
     * 每日签到抽奖：锁有效包后按位置权重计算本次金额。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public SignInResult signIn(Long userId) {
        return doSignIn(userId, null);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public SignInResult signIn(Long userId, String account) {
        return doSignIn(userId, SignInAccountSupport.requireAccount(account));
    }

    @Override
    public SignInOneClickResult oneClick(Long userId, String account) {
        String dest = SignInAccountSupport.requireAccount(account);
        SignInRules rules = signInSupport.getRules();
        if (!resolveShowOneClick(userId, rules)) {
            throw new CommonException("暂不支持一键签到");
        }
        int todayRemaining = 0;
        for (SignInZoneChanceResult zone : CollUtil.emptyIfNull(summaryChance(userId).getZones())) {
            if (dest.equals(zone.getAccount())) {
                todayRemaining = ObjectUtil.defaultIfNull(zone.getTodayRemainingChance(), 0);
                break;
            }
        }
        int n = SignInOneClickSupport.drawCount(
                Boolean.TRUE.equals(rules.getOneClickUseTodayRemaining()),
                ObjectUtil.defaultIfNull(rules.getOneClickBatchCount(), 1),
                todayRemaining);
        if (n <= 0) {
            throw new CommonException("今日签到次数已用完，请明天再来");
        }
        int drawnCount = 0;
        BigDecimal totalGain = BigDecimal.ZERO;
        for (int i = 0; i < n; i++) {
            try {
                SignInResult draw = self.signIn(userId, dest);
                drawnCount++;
                totalGain = totalGain.add(ObjectUtil.defaultIfNull(draw.getBalanceGain(), BigDecimal.ZERO));
            } catch (CommonException ex) {
                if (drawnCount == 0) {
                    throw ex;
                }
                break;
            }
        }
        SignInOneClickResult result = new SignInOneClickResult();
        result.setAccount(dest);
        result.setDrawnCount(drawnCount);
        result.setTotalGain(totalGain);
        return result;
    }

    private SignInResult doSignIn(Long userId, String account) {
        BoundPhoneGuard.require(clientUserApi, userId);
        SignInRules redRules = signInSupport.getRules();
        // FOR UPDATE：同一用户并发签到只会命中一个包
        List<MemberFirstOrderSign> lockedSigns = firstOrderSignService.list(new LambdaQueryWrapper<MemberFirstOrderSign>()
                .eq(MemberFirstOrderSign::getUserId, userId)
                .orderByDesc(MemberFirstOrderSign::getCreateTime)
                .orderByDesc(MemberFirstOrderSign::getId)
                .last("FOR UPDATE"));
        if (CollUtil.isEmpty(lockedSigns)) {
            throw new CommonException("暂无可用签到机会");
        }
        if (StrUtil.isNotBlank(account)) {
            lockedSigns = lockedSigns.stream()
                    .filter(item -> account.equals(LotteryCreditSupport.destAccount(item.getActualAccount())))
                    .collect(Collectors.toList());
            if (CollUtil.isEmpty(lockedSigns)) {
                throw new CommonException("暂无可用签到机会");
            }
        }
        boolean userAmountExhausted = LotteryCreditSupport.isUserAmountExhausted(lockedSigns);
        List<MemberFirstOrderSign> signs = lockedSigns.stream()
                .filter(item -> "ACTIVE".equals(item.getStatus()))
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(signs)) {
            throw new CommonException("暂无可用签到机会");
        }
        Date todayStart = DateUtil.beginOfDay(new Date());
        Date todayEnd = DateUtil.endOfDay(new Date());
        MemberFirstOrderSign sign = pickSignInPackage(
                userId, signs, redRules, todayStart, todayEnd, account, userAmountExhausted);

        BigDecimal remainBalance = LotteryCreditSupport.remainPool(sign);
        boolean oneCent = userAmountExhausted || isLegacyOneCent(sign, remainBalance);
        if (!oneCent && !LotteryCreditSupport.canAward(remainBalance)) {
            throw new CommonException("奖池已抽完");
        }
        int signedTimes = ObjectUtil.defaultIfNull(sign.getSignedTimes(), 0);
        int totalTimes = ObjectUtil.defaultIfNull(sign.getTotalSignTimes(), 0);
        BigDecimal lotteryGain = oneCent
                ? LotteryCreditSupport.MIN_AWARD
                : SignInDrawAmountPolicy.draw(
                        totalTimes, signedTimes, remainBalance, drawBasisPointSupplier.getAsInt());
        if (LotteryCreditSupport.BALANCE.equals(LotteryCreditSupport.destAccount(sign.getActualAccount()))) {
            lotteryGain = BalanceLegacyDrawCap.apply(
                    lotteryGain, balanceEntitled(lockedSigns), balanceAlready(lockedSigns).add(legacyYzRedPacket(userId)));
        }

        sign.setSignedTimes(sign.getSignedTimes() + 1);
        LotteryCreditSupport.applyGranted(sign, lotteryGain);
        if (sign.getSignedTimes() >= sign.getTotalSignTimes()) {
            sign.setStatus("COMPLETED");
        }
        firstOrderSignService.updateById(sign);

        String orderNo = signInSupport.findOrderNo(sign.getOrderId());
        creditLotteryGain(userId, sign, lotteryGain, orderNo);
        enqueueRedPacketSign(userId, sign, lotteryGain, orderNo);

        SignInResult result = new SignInResult();
        result.setBalanceGain(lotteryGain);
        result.setVoucherGain(BigDecimal.ZERO);
        result.setSignedTimes(sign.getSignedTimes());
        result.setTotalSignTimes(sign.getTotalSignTimes());
        result.setCompleted(sign.getSignedTimes() >= sign.getTotalSignTimes());
        return result;
    }

    /**
     * 历史包奖池已发完、次数还在时，本次只发 0.01。新订单不走这条。
     */
    private boolean isLegacyOneCent(MemberFirstOrderSign sign, BigDecimal remainBalance) {
        return LegacySignPackageSupport.isHistorical(sign) && !LotteryCreditSupport.canAward(remainBalance);
    }

    /** 只加余额包的奖池。补贴券、佣金包不进这笔应领。 */
    private BigDecimal balanceEntitled(List<MemberFirstOrderSign> signs) {
        BigDecimal entitled = BigDecimal.ZERO;
        if (signs == null) {
            return entitled;
        }
        for (MemberFirstOrderSign item : signs) {
            if (item != null && LotteryCreditSupport.BALANCE.equals(LotteryCreditSupport.destAccount(item.getActualAccount()))) {
                entitled = entitled.add(LotteryCreditSupport.nz(item.getTotalBalanceAmount()));
            }
        }
        return entitled;
    }

    /** 只加余额包已经记在 granted_balance 的金额，不含补贴券和佣金。 */
    private BigDecimal balanceAlready(List<MemberFirstOrderSign> signs) {
        BigDecimal already = BigDecimal.ZERO;
        if (signs == null) {
            return already;
        }
        for (MemberFirstOrderSign item : signs) {
            if (item != null && LotteryCreditSupport.BALANCE.equals(LotteryCreditSupport.destAccount(item.getActualAccount()))) {
                already = already.add(LotteryCreditSupport.nz(item.getGrantedBalance()));
            }
        }
        return already;
    }

    /**
     * 云众红包流水。表还没迁过来时按 0，余额签到保持原来的金额，避免整次签到失败。
     */
    private BigDecimal legacyYzRedPacket(Long userId) {
        if (legacyYzBalanceMapper == null || userId == null) {
            return BigDecimal.ZERO;
        }
        try {
            return LotteryCreditSupport.nz(legacyYzBalanceMapper.sumRedPacketByUserId(userId));
        } catch (DataAccessException ex) {
            if (missingYzBalanceTable(ex)) {
                log.warn("ims_yz_balance 不存在，余额签到暂不计入云众流水 userId={}", userId);
                return BigDecimal.ZERO;
            }
            throw ex;
        }
    }

    private boolean missingYzBalanceTable(Throwable ex) {
        Throwable cursor = ex;
        while (cursor != null) {
            String message = cursor.getMessage();
            if (message != null && message.contains("ims_yz_balance")
                    && (message.contains("doesn't exist") || message.contains("不存在"))) {
                return true;
            }
            cursor = cursor.getCause();
        }
        return false;
    }

    /**
     * 从新到旧挑第一个「还有次数 + 今日未用完」的包。
     * 用户金额未发超时，优先抽还有奖池的包。金额已发超时，有次数就必须抽，金额固定 0.01。
     * 次数已经用超的包不参与。
     */
    private MemberFirstOrderSign pickSignInPackage(Long userId, List<MemberFirstOrderSign> signs,
                                                   SignInRules redRules, Date todayStart, Date todayEnd,
                                                   String account, boolean userAmountExhausted) {
        boolean anyRemainingTimes = false;
        boolean anyPool = false;
        boolean blockedByToday = false;
        MemberFirstOrderSign legacyFallback = null;
        for (MemberFirstOrderSign candidate : signs) {
            if (StrUtil.isNotBlank(account)
                    && !account.equals(LotteryCreditSupport.destAccount(candidate.getActualAccount()))) {
                continue;
            }
            int signedTimes = ObjectUtil.defaultIfNull(candidate.getSignedTimes(), 0);
            int totalTimes = ObjectUtil.defaultIfNull(candidate.getTotalSignTimes(), 0);
            if (signedTimes >= totalTimes) {
                continue;
            }
            anyRemainingTimes = true;
            BigDecimal remainBalance = LotteryCreditSupport.remainPool(candidate);
            boolean oneCent = userAmountExhausted || isLegacyOneCent(candidate, remainBalance);
            if (!LotteryCreditSupport.canAward(remainBalance) && !oneCent) {
                continue;
            }
            if (!oneCent) {
                anyPool = true;
            }
            int dailyLimit = resolveBaseDailyLimit(redRules, candidate);
            int todayAvailable = resolveDailyChance(redRules, userId, candidate);
            int dynamicBonus = todayAvailable - dailyLimit;
            if (dynamicBonus > 0) {
                log.info("[ANTI_ABUSE][SIGN_DYNAMIC] userId={}, orderId={}, dailyLimit={}, dynamicBonus={}, todayAvailable={}, rule={}",
                        userId, candidate.getOrderId(), dailyLimit, dynamicBonus, todayAvailable, DYNAMIC_RULE_MISS_CONSECUTIVE_DAYS);
            }
            long signedTodayCount = signInSupport.countRewardLogsByPackageId(
                    userId, candidate.getId(), todayStart, todayEnd);
            if (signedTodayCount >= todayAvailable) {
                blockedByToday = true;
                continue;
            }
            if (oneCent) {
                if (legacyFallback == null) {
                    legacyFallback = candidate;
                }
                continue;
            }
            return candidate;
        }
        if (legacyFallback != null) {
            return legacyFallback;
        }
        if (!anyRemainingTimes) {
            throw new CommonException("签到次数已用完");
        }
        if (blockedByToday) {
            throw new CommonException("今日签到次数已用完，请明天再来");
        }
        if (!anyPool) {
            throw new CommonException("奖池已抽完");
        }
        throw new CommonException("今日签到次数已用完，请明天再来");
    }

    @Override
    public SignInChanceSummaryResult summaryChance(Long userId) {
        List<MemberFirstOrderSign> signs = CollUtil.emptyIfNull(firstOrderSignService.list(
                new LambdaQueryWrapper<MemberFirstOrderSign>()
                        .eq(MemberFirstOrderSign::getUserId, userId)));
        SignInRules rules = signInSupport.getRules();
        Date todayStart = DateUtil.beginOfDay(new Date());
        Date todayEnd = DateUtil.endOfDay(new Date());
        List<MemberFirstOrderSign> activeSigns = signs.stream()
                .filter(sign -> "ACTIVE".equals(sign.getStatus()))
                .collect(Collectors.toList());
        List<Long> activePackageIds = activeSigns.stream()
                .map(MemberFirstOrderSign::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, Long> todayCounts = activePackageIds.isEmpty()
                ? Map.of()
                : ObjectUtil.defaultIfNull(
                        signInSupport.countRewardLogsByPackageIds(userId, activePackageIds, todayStart, todayEnd),
                        Map.of());
        int totalChance = 0;
        int usedChance = 0;
        int remainingChance = 0;
        int todayChance = 0;
        int todayUsedChance = 0;
        int todayRemainingChance = 0;
        Map<String, Integer> remainingByDest = new HashMap<>();
        Map<String, Integer> todayRemainingByDest = new HashMap<>();
        for (String dest : SignInAccountSupport.ACCOUNTS) {
            remainingByDest.put(dest, 0);
            todayRemainingByDest.put(dest, 0);
        }
        for (MemberFirstOrderSign sign : signs) {
            int total = ObjectUtil.defaultIfNull(sign.getTotalSignTimes(), 0);
            int used = ObjectUtil.defaultIfNull(sign.getSignedTimes(), 0);
            int remaining = Math.max(0, total - used);
            String dest = LotteryCreditSupport.destAccount(sign.getActualAccount());
            // 总次数、已用只汇总有效订单（进行中、已完成）；已失效不计入。剩余和今日只统计进行中
            if (!"CANCELLED".equals(sign.getStatus())) {
                totalChance += total;
                usedChance += used;
            }
            if ("ACTIVE".equals(sign.getStatus())) {
                remainingChance += remaining;
                remainingByDest.merge(dest, remaining, Integer::sum);
                int daily = resolveDailyChance(rules, userId, sign);
                int usedToday = todayCounts.getOrDefault(sign.getId(), 0L).intValue();
                int zoneTodayRemaining = Math.min(remaining, Math.max(0, daily - usedToday));
                todayChance += daily;
                todayUsedChance += usedToday;
                todayRemainingChance += zoneTodayRemaining;
                todayRemainingByDest.merge(dest, zoneTodayRemaining, Integer::sum);
            }
        }
        SignInChanceSummaryResult result = new SignInChanceSummaryResult();
        result.setTotalChance(totalChance);
        result.setUsedChance(usedChance);
        result.setRemainingChance(remainingChance);
        result.setTodayChance(todayChance);
        result.setTodayUsedChance(todayUsedChance);
        result.setTodayRemainingChance(todayRemainingChance);
        result.setOrderCount(signs.size());
        result.setOneClickButtonText(StrUtil.blankToDefault(rules.getOneClickButtonText(), "一键签到"));
        boolean showOneClick = resolveShowOneClick(userId, rules);
        List<SignInZoneChanceResult> zones = new ArrayList<>();
        for (String dest : SignInAccountSupport.ACCOUNTS) {
            SignInZoneChanceResult zone = new SignInZoneChanceResult();
            zone.setAccount(dest);
            zone.setLabel(SignInAccountSupport.labelOf(dest));
            zone.setRemainingChance(remainingByDest.getOrDefault(dest, 0));
            zone.setTodayRemainingChance(todayRemainingByDest.getOrDefault(dest, 0));
            zone.setShowOneClick(showOneClick);
            zones.add(zone);
        }
        result.setZones(zones);
        return result;
    }

    @Override
    public Page<SignInChanceItemResult> pageChance(Long userId, SignInChancePageParam param) {
        SignInChancePageParam query = param == null ? new SignInChancePageParam() : param;
        LambdaQueryWrapper<MemberFirstOrderSign> wrapper = new LambdaQueryWrapper<MemberFirstOrderSign>()
                .eq(MemberFirstOrderSign::getUserId, userId);
        if (StrUtil.isNotBlank(query.getStatus())) {
            wrapper.eq(MemberFirstOrderSign::getStatus,
                    "INVALID".equals(query.getStatus()) ? "CANCELLED" : query.getStatus());
        }
        if (StrUtil.isNotBlank(query.getStartDate())) {
            wrapper.ge(MemberFirstOrderSign::getCreateTime,
                    DateUtil.beginOfDay(DateUtil.parse(query.getStartDate(), "yyyy-MM-dd")));
        }
        if (StrUtil.isNotBlank(query.getEndDate())) {
            wrapper.le(MemberFirstOrderSign::getCreateTime,
                    DateUtil.endOfDay(DateUtil.parse(query.getEndDate(), "yyyy-MM-dd")));
        }
        wrapper.orderByDesc(MemberFirstOrderSign::getCreateTime)
                .orderByDesc(MemberFirstOrderSign::getId);
        Page<MemberFirstOrderSign> signPage = firstOrderSignService.page(
                new Page<>(pageCurrent(query.getCurrent()), pageSize(query.getSize())), wrapper);
        Page<SignInChanceItemResult> result =
                new Page<>(signPage.getCurrent(), signPage.getSize(), signPage.getTotal());
        SignInRules rules = signInSupport.getRules();
        List<MemberFirstOrderSign> signs = CollUtil.emptyIfNull(signPage.getRecords());
        List<Long> orderIds = signs.stream()
                .map(MemberFirstOrderSign::getOrderId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        List<Long> activePackageIds = signs.stream()
                .filter(sign -> "ACTIVE".equals(sign.getStatus()))
                .map(MemberFirstOrderSign::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Date todayStart = DateUtil.beginOfDay(new Date());
        Date todayEnd = DateUtil.endOfDay(new Date());
        Map<Long, String> orderNos = ObjectUtil.defaultIfNull(signInSupport.findOrderNos(orderIds), Map.of());
        Map<Long, Long> todayCounts = activePackageIds.isEmpty()
                ? Map.of()
                : ObjectUtil.defaultIfNull(
                        signInSupport.countRewardLogsByPackageIds(userId, activePackageIds, todayStart, todayEnd),
                        Map.of());
        result.setRecords(signs.stream()
                .map(sign -> buildChanceItem(
                        userId,
                        sign,
                        rules,
                        new SignInChanceItemResult(),
                        orderNos.get(sign.getOrderId()),
                        todayCounts.getOrDefault(sign.getId(), 0L).intValue()))
                .collect(Collectors.toList()));
        return result;
    }

    @Override
    public SignInChanceDetailResult detailChance(Long userId, Long id) {
        MemberFirstOrderSign sign = firstOrderSignService.getById(id);
        if (sign == null) {
            throw new CommonException("签到机会不存在");
        }
        if (!Objects.equals(sign.getUserId(), userId)) {
            throw new CommonException("无权查看该签到机会");
        }
        SignInChanceDetailResult result =
                buildChanceItem(
                        userId,
                        sign,
                        signInSupport.getRules(),
                        new SignInChanceDetailResult(),
                        signInSupport.findOrderNo(sign.getOrderId()),
                        null);
        result.setRecords(signInSupport.listRewardLogs(userId, sign.getOrderId(), sign.getId()));
        return result;
    }

    /**
     * 订单退款撤包：只改状态不回滚已抽金额，已抽过的流水仍留着对账。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void revokeByOrder(Long orderId, List<Long> userIds) {
        if (orderId == null || CollUtil.isEmpty(userIds)) {
            return;
        }
        List<MemberFirstOrderSign> signs = firstOrderSignService.list(new LambdaQueryWrapper<MemberFirstOrderSign>()
                .eq(MemberFirstOrderSign::getOrderId, orderId)
                .in(MemberFirstOrderSign::getUserId, userIds));
        for (MemberFirstOrderSign sign : signs) {
            if (!"CANCELLED".equals(sign.getStatus())) {
                sign.setStatus("CANCELLED");
                firstOrderSignService.updateById(sign);
            }
        }
    }

    /** 按件退款撤包：限定在本订单内，已领金额同样保留对账。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void revokePackages(Long orderId, List<Long> signIds) {
        if (orderId == null || CollUtil.isEmpty(signIds)) {
            return;
        }
        List<MemberFirstOrderSign> signs = firstOrderSignService.list(new LambdaQueryWrapper<MemberFirstOrderSign>()
                .eq(MemberFirstOrderSign::getOrderId, orderId)
                .in(MemberFirstOrderSign::getId, signIds));
        for (MemberFirstOrderSign sign : signs) {
            if (!"CANCELLED".equals(sign.getStatus())) {
                sign.setStatus("CANCELLED");
                firstOrderSignService.updateById(sign);
            }
        }
    }

    /**
     * 退款前检查：已抽过次数或已入账金额的包不能当「未抽」处理。
     */
    @Override
    public boolean hasDrawnReward(Long orderId) {
        if (orderId == null) {
            return false;
        }
        List<MemberFirstOrderSign> signs = firstOrderSignService.list(new LambdaQueryWrapper<MemberFirstOrderSign>()
                .eq(MemberFirstOrderSign::getOrderId, orderId));
        for (MemberFirstOrderSign sign : signs) {
            if (sign == null || "CANCELLED".equalsIgnoreCase(sign.getStatus())) {
                continue;
            }
            if (ObjectUtil.defaultIfNull(sign.getSignedTimes(), 0) > 0) {
                return true;
            }
            if (positive(sign.getGrantedBalance())
                    || positive(sign.getGrantedVoucher())
                    || positive(sign.getGrantedSubsidy())
                    || positive(sign.getGrantedCommission())) {
                return true;
            }
        }
        return false;
    }

    private static boolean positive(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }

    @Override
    public boolean hasNonCancelledPackage(Long orderId, String productId) {
        if (orderId == null || productId == null) {
            return false;
        }
        return firstOrderSignService.count(new LambdaQueryWrapper<MemberFirstOrderSign>()
                .eq(MemberFirstOrderSign::getOrderId, orderId)
                .eq(MemberFirstOrderSign::getProductId, productId)
                .ne(MemberFirstOrderSign::getStatus, "CANCELLED")) > 0;
    }

    @Override
    public Page<MemberFirstOrderSign> pagePackages(SignInPackageQueryParam param) {
        long current = param != null && param.getCurrent() != null && param.getCurrent() > 0
                ? param.getCurrent() : 1L;
        long size = param != null && param.getSize() != null && param.getSize() > 0
                ? param.getSize() : 10L;
        return firstOrderSignService.page(new Page<>(current, size), buildPackageQuery(param));
    }

    @Override
    public List<MemberFirstOrderSign> listPackages(SignInPackageQueryParam param) {
        if (!hasUserOrOrder(param)) {
            throw new CommonException("签到包列表必须指定用户或订单");
        }
        return CollUtil.emptyIfNull(firstOrderSignService.list(buildPackageQuery(param)));
    }

    @Override
    public List<SignInReceivedAccountStat> sumReceivedByAccount(SignInPackageQueryParam param) {
        return CollUtil.emptyIfNull(memberFirstOrderSignMapper.sumReceivedByAccount(
                param == null ? new SignInPackageQueryParam() : param));
    }

    @Override
    public BigDecimal sumReceivedTotal(SignInPackageQueryParam param) {
        BigDecimal total = memberFirstOrderSignMapper.sumReceivedTotal(
                param == null ? new SignInPackageQueryParam() : param);
        return total == null ? BigDecimal.ZERO : total;
    }

    @Override
    public List<SignInReceivedUserStat> sumReceivedByUser(SignInPackageQueryParam param) {
        if (param == null || StrUtil.isBlank(param.getAccount())) {
            throw new CommonException("按用户汇总签到包必须指定账户");
        }
        return CollUtil.emptyIfNull(memberFirstOrderSignMapper.sumReceivedByUser(param));
    }

    private static boolean hasUserOrOrder(SignInPackageQueryParam param) {
        if (param == null) {
            return false;
        }
        return param.getUserId() != null
                || CollUtil.isNotEmpty(param.getUserIds())
                || param.getOrderId() != null
                || CollUtil.isNotEmpty(param.getOrderIds());
    }

    @Override
    public List<SignInOrderPackageDetailResult> listPackageDetails(Long orderId) {
        if (orderId == null) {
            return List.of();
        }
        SignInPackageQueryParam param = new SignInPackageQueryParam();
        param.setOrderId(orderId);
        List<SignInOrderPackageDetailResult> result = new ArrayList<>();
        for (MemberFirstOrderSign sign : CollUtil.emptyIfNull(listPackages(param))) {
            if (sign == null) {
                continue;
            }
            SignInOrderPackageDetailResult item = new SignInOrderPackageDetailResult();
            item.setId(sign.getId());
            item.setProductId(sign.getProductId());
            item.setStatus(sign.getStatus());
            item.setTotalBalanceAmount(ObjectUtil.defaultIfNull(sign.getTotalBalanceAmount(), BigDecimal.ZERO));
            item.setGrantedBalance(LotteryCreditSupport.grantedTotal(sign));
            item.setRemainBalance(LotteryCreditSupport.remainPool(sign));
            item.setTotalSignTimes(ObjectUtil.defaultIfNull(sign.getTotalSignTimes(), 0));
            item.setSignedTimes(ObjectUtil.defaultIfNull(sign.getSignedTimes(), 0));
            item.setLotteryAccount(sign.getLotteryAccount());
            item.setActualAccount(sign.getActualAccount());
            item.setRecords(signInSupport.listRewardLogs(sign.getUserId(), sign.getOrderId(), sign.getId()));
            result.add(item);
        }
        return result;
    }

    @Override
    public MemberFirstOrderSign getPackageById(Long id) {
        if (id == null) {
            return null;
        }
        return firstOrderSignService.getById(id);
    }

    @Override
    public List<SignInUserLotteryStatResult> lotteryStatsByUserIds(List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyList();
        }
        QueryWrapper<MemberFirstOrderSign> wrapper = new QueryWrapper<MemberFirstOrderSign>().checkSqlInjection();
        wrapper.select(
                "user_id AS userId",
                "IFNULL(SUM(IFNULL(granted_balance,0)+IFNULL(granted_subsidy,0)+IFNULL(granted_commission,0)),0) AS grantedAmount",
                "IFNULL(SUM(IFNULL(signed_times,0)),0) AS signedCount");
        wrapper.in("user_id", userIds);
        wrapper.groupBy("user_id");
        List<SignInUserLotteryStatResult> result = new ArrayList<>();
        for (Map<String, Object> row : CollUtil.emptyIfNull(firstOrderSignService.listMaps(wrapper))) {
            Long userId = longOrNull(row, "userId");
            if (userId == null) {
                userId = longOrNull(row, "userid");
            }
            if (userId == null) {
                continue;
            }
            SignInUserLotteryStatResult stat = new SignInUserLotteryStatResult();
            stat.setUserId(userId);
            stat.setGrantedAmount(decimalOf(row, "grantedAmount"));
            if (stat.getGrantedAmount().signum() == 0) {
                stat.setGrantedAmount(decimalOf(row, "grantedamount"));
            }
            long signed = longOf(row, "signedCount");
            if (signed == 0L) {
                signed = longOf(row, "signedcount");
            }
            stat.setSignedCount(signed > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) signed);
            result.add(stat);
        }
        return result;
    }

    @Override
    public SignInPoolAggResult poolAggregate() {
        QueryWrapper<MemberFirstOrderSign> wrapper = new QueryWrapper<MemberFirstOrderSign>().checkSqlInjection();
        wrapper.select(
                "IFNULL(SUM(total_balance_amount),0) AS poolTotal",
                "IFNULL(SUM(IFNULL(granted_balance,0)+IFNULL(granted_subsidy,0)+IFNULL(granted_commission,0)),0) AS drawn",
                "IFNULL(SUM(total_sign_times),0) AS totalTimes",
                "IFNULL(SUM(signed_times),0) AS drawnTimes");
        Map<String, Object> row = firstOrderSignService.getMap(wrapper);
        SignInPoolAggResult result = new SignInPoolAggResult();
        result.setPoolTotal(decimalOf(row, "poolTotal"));
        result.setDrawn(decimalOf(row, "drawn"));
        result.setTotalTimes(longOf(row, "totalTimes"));
        result.setDrawnTimes(longOf(row, "drawnTimes"));
        return result;
    }

    private static Long longOrNull(Map<String, Object> row, String key) {
        Object value = row == null ? null : row.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) {
            return null;
        }
        return Long.valueOf(text);
    }

    private static BigDecimal decimalOf(Map<String, Object> row, String key) {
        Object value = row == null ? null : row.get(key);
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        return new BigDecimal(String.valueOf(value));
    }

    private static long longOf(Map<String, Object> row, String key) {
        Object value = row == null ? null : row.get(key);
        if (value instanceof Number number) {
            return number.longValue();
        }
        return 0L;
    }

    @Override
    public BigDecimal sumActiveRemain() {
        return listActiveRemainUsers(activeRemainQuery(null, null, null)).stream()
                .map(SignInActiveRemainItemResult::getRemainAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public long countByStatus(String status) {
        if (StrUtil.isBlank(status)) {
            return firstOrderSignService.count();
        }
        return firstOrderSignService.count(new LambdaQueryWrapper<MemberFirstOrderSign>()
                .eq(MemberFirstOrderSign::getStatus, status));
    }

    @Override
    public List<SignInActiveRemainItemResult> listActiveRemainUsers(SignInPackageQueryParam param) {
        SignInPackageQueryParam query = param == null ? new SignInPackageQueryParam() : param;
        if (StrUtil.isBlank(query.getStatus())) {
            query.setStatus("ACTIVE");
        }
        List<SignInActiveRemainItemResult> list = new ArrayList<>();
        for (MemberFirstOrderSign sign : CollUtil.emptyIfNull(firstOrderSignService.list(buildPackageQuery(query)))) {
            BigDecimal remain = LotteryCreditSupport.remainPool(sign);
            if (remain.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            SignInActiveRemainItemResult item = new SignInActiveRemainItemResult();
            item.setUserId(sign.getUserId());
            item.setRemainAmount(remain);
            list.add(item);
        }
        return list;
    }

    /**
     * 清退待抽额度：剩余奖池记入已发，状态改 TRANSFERRED，不真正打款。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public BigDecimal transferPendingRedPacketQuota(Long holderUserId) {
        if (holderUserId == null) {
            return BigDecimal.ZERO;
        }
        List<MemberFirstOrderSign> signs = firstOrderSignService.list(new LambdaQueryWrapper<MemberFirstOrderSign>()
                .eq(MemberFirstOrderSign::getUserId, holderUserId)
                .eq(MemberFirstOrderSign::getStatus, "ACTIVE"));
        BigDecimal totalPending = BigDecimal.ZERO;
        for (MemberFirstOrderSign sign : CollUtil.emptyIfNull(signs)) {
            BigDecimal remain = LotteryCreditSupport.remainPool(sign);
            if (remain.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            totalPending = totalPending.add(remain);
            sign.setGrantedBalance(LotteryCreditSupport.nz(sign.getGrantedBalance()).add(remain));
            BigDecimal voucherTotal = ObjectUtil.defaultIfNull(sign.getTotalVoucherAmount(), BigDecimal.ZERO);
            BigDecimal voucherGranted = ObjectUtil.defaultIfNull(sign.getGrantedVoucher(), BigDecimal.ZERO);
            if (voucherGranted.compareTo(voucherTotal) < 0) {
                sign.setGrantedVoucher(voucherTotal);
            }
            sign.setStatus("TRANSFERRED");
            firstOrderSignService.updateById(sign);
        }
        return totalPending;
    }

    /**
     * 改归属：跳过 CANCELLED，移动 ACTIVE 与 COMPLETED；不重算 lotteryAccount。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public SignInReassignResult reassignByOrder(Long orderId, Long fromUserId, Long toUserId) {
        if (orderId == null || fromUserId == null || toUserId == null) {
            throw new CommonException("改签到包归属参数不完整");
        }
        List<MemberFirstOrderSign> signs = firstOrderSignService.list(new LambdaQueryWrapper<MemberFirstOrderSign>()
                .eq(MemberFirstOrderSign::getOrderId, orderId)
                .eq(MemberFirstOrderSign::getUserId, fromUserId)
                .ne(MemberFirstOrderSign::getStatus, "CANCELLED"));
        int remainTimes = 0;
        BigDecimal remainPool = BigDecimal.ZERO;
        for (MemberFirstOrderSign sign : CollUtil.emptyIfNull(signs)) {
            if ("CANCELLED".equals(sign.getStatus())) {
                continue;
            }
            int left = ObjectUtil.defaultIfNull(sign.getTotalSignTimes(), 0)
                    - ObjectUtil.defaultIfNull(sign.getSignedTimes(), 0);
            remainTimes += Math.max(left, 0);
            remainPool = remainPool.add(LotteryCreditSupport.remainPool(sign));
            sign.setUserId(toUserId);
            firstOrderSignService.updateById(sign);
        }
        SignInReassignResult result = new SignInReassignResult();
        result.setRemainSignTimes(remainTimes);
        result.setRemainPoolAmount(remainPool);
        return result;
    }

    private SignInPackageQueryParam activeRemainQuery(Long userId, Date from, Date to) {
        SignInPackageQueryParam param = new SignInPackageQueryParam();
        param.setStatus("ACTIVE");
        param.setUserId(userId);
        param.setCreateTimeFrom(from);
        param.setCreateTimeTo(to);
        return param;
    }

    LambdaQueryWrapper<MemberFirstOrderSign> buildPackageQuery(SignInPackageQueryParam param) {
        LambdaQueryWrapper<MemberFirstOrderSign> qw = new LambdaQueryWrapper<>();
        if (param == null) {
            return qw.orderByDesc(MemberFirstOrderSign::getCreateTime)
                    .orderByDesc(MemberFirstOrderSign::getId);
        }
        if (param.getUserId() != null) {
            qw.eq(MemberFirstOrderSign::getUserId, param.getUserId());
        }
        if (CollUtil.isNotEmpty(param.getUserIds())) {
            qw.in(MemberFirstOrderSign::getUserId, param.getUserIds());
        }
        if (param.getOrderId() != null) {
            qw.eq(MemberFirstOrderSign::getOrderId, param.getOrderId());
        }
        if (CollUtil.isNotEmpty(param.getOrderIds())) {
            qw.in(MemberFirstOrderSign::getOrderId, param.getOrderIds());
        }
        if (StrUtil.isNotBlank(param.getStatus())) {
            qw.eq(MemberFirstOrderSign::getStatus, param.getStatus());
        }
        if (param.getCreateTimeFrom() != null) {
            qw.ge(MemberFirstOrderSign::getCreateTime, param.getCreateTimeFrom());
        }
        if (param.getCreateTimeTo() != null) {
            qw.le(MemberFirstOrderSign::getCreateTime, param.getCreateTimeTo());
        }
        return qw.orderByDesc(MemberFirstOrderSign::getCreateTime)
                .orderByDesc(MemberFirstOrderSign::getId);
    }

    /** 发包时写下的日限优先；没有快照才用全局规则。 */
    int resolveBaseDailyLimit(SignInRules rules, MemberFirstOrderSign sign) {
        Integer snapshot = sign == null ? null : sign.getDailySignTimesSnapshot();
        if (snapshot != null && snapshot >= 1) {
            return snapshot;
        }
        return ObjectUtil.defaultIfNull(rules == null ? null : rules.getDailySignLimit(), 1);
    }

    /**
     * 有日限快照就锁死快照；没有才叠加「连续漏签」动态加次。
     */
    int resolveDailyChance(SignInRules rules, Long userId, MemberFirstOrderSign sign) {
        int base = resolveBaseDailyLimit(rules, sign);
        Integer snapshot = sign == null ? null : sign.getDailySignTimesSnapshot();
        if (snapshot != null && snapshot >= 1) {
            return base;
        }
        return base + resolveDynamicExtraSignTimes(rules, userId, sign);
    }

    int resolveDynamicExtraSignTimes(SignInRules redRules, Long userId, MemberFirstOrderSign sign) {
        if (redRules == null || ObjectUtil.isEmpty(redRules.getDynamicRules()) || sign == null) {
            return 0;
        }
        int bonus = 0;
        for (SignInRules.DynamicRule rule : redRules.getDynamicRules()) {
            if (rule == null || !Boolean.TRUE.equals(rule.getEnabled())) {
                continue;
            }
            if (!DYNAMIC_RULE_MISS_CONSECUTIVE_DAYS.equals(rule.getType())) {
                continue;
            }
            int days = ObjectUtil.defaultIfNull(rule.getDays(), 0);
            int extra = ObjectUtil.defaultIfNull(rule.getExtraSignTimes(), 0);
            if (days < 1 || extra < 1) {
                continue;
            }
            if (missedConsecutiveDaysWithAvailablePackage(userId, sign, days)) {
                bonus += extra;
            }
        }
        return bonus;
    }

    boolean missedConsecutiveDaysWithAvailablePackage(Long userId, MemberFirstOrderSign sign, int days) {
        Date windowStart = DateUtil.beginOfDay(DateUtil.offsetDay(new Date(), -days));
        Date windowEnd = DateUtil.endOfDay(DateUtil.offsetDay(new Date(), -1));
        if (sign.getCreateTime() != null && sign.getCreateTime().after(windowStart)) {
            return false;
        }
        long signedInWindow = signInSupport.countRewardLogs(userId, sign.getOrderId(), windowStart, windowEnd);
        return signedInWindow == 0;
    }

    private <T extends SignInChanceItemResult> T buildChanceItem(
            Long userId,
            MemberFirstOrderSign sign,
            SignInRules rules,
            T result,
            String orderNo,
            Integer batchedTodayUsed) {
        int total = ObjectUtil.defaultIfNull(sign.getTotalSignTimes(), 0);
        int used = ObjectUtil.defaultIfNull(sign.getSignedTimes(), 0);
        boolean active = "ACTIVE".equals(sign.getStatus());
        // 非进行中的包（含退款作废）剩余次数归零，避免列表与详情继续显示未用次数
        int remaining = active ? Math.max(0, total - used) : 0;
        int daily = active ? resolveDailyChance(rules, userId, sign) : 0;
        int usedToday = 0;
        if (active) {
            usedToday = batchedTodayUsed != null
                    ? batchedTodayUsed
                    : (int) signInSupport.countRewardLogsByPackageId(
                            userId,
                            sign.getId(),
                            DateUtil.beginOfDay(new Date()),
                            DateUtil.endOfDay(new Date()));
        }
        result.setId(sign.getId());
        result.setOrderId(sign.getOrderId());
        result.setOrderNo(orderNo);
        result.setCreateTime(sign.getCreateTime() == null ? null : DateUtil.formatDateTime(sign.getCreateTime()));
        result.setStatus(sign.getStatus());
        result.setStatusLabel(statusLabel(sign.getStatus()));
        result.setTotalChance(total);
        result.setUsedChance(used);
        result.setRemainingChance(remaining);
        result.setDailyChance(daily);
        result.setTodayUsedChance(usedToday);
        result.setTodayRemainingChance(Math.min(remaining, Math.max(0, daily - usedToday)));
        result.setTotalAmount(ObjectUtil.defaultIfNull(sign.getTotalBalanceAmount(), BigDecimal.ZERO));
        result.setGrantedAmount(LotteryCreditSupport.grantedTotal(sign));
        return result;
    }

    /** 入账已成功后再记签到事件。队列失败只打日志，避免把已入账的抽取回滚成可再抽。 */
    private void enqueueRedPacketSign(Long userId, MemberFirstOrderSign sign, BigDecimal amount, String orderNo) {
        if (redPacketSignMirror == null || userId == null || sign == null || sign.getId() == null) {
            return;
        }
        try {
            redPacketSignMirror.enqueue(userId, LotteryCreditSupport.destAccount(sign.getActualAccount()), amount,
                    sign.getId(), sign.getOrderId() == null ? 0L : sign.getOrderId(), orderNo,
                    ObjectUtil.defaultIfNull(sign.getSignedTimes(), 0),
                    ObjectUtil.defaultIfNull(sign.getTotalSignTimes(), 0));
        } catch (RuntimeException e) {
            log.error("red packet sign enqueue failed, userId={}, packageId={}", userId, sign.getId(), e);
        }
    }

    /** 按发包快照账户入补贴/佣金/余额，抽取时不再重算身份。 */
    private void creditLotteryGain(Long userId, MemberFirstOrderSign sign, BigDecimal lotteryGain, String orderNo) {
        String dest = LotteryCreditSupport.destAccount(sign.getActualAccount());
        if (LotteryCreditSupport.SUBSIDY.equals(dest)) {
            signInSupport.creditRewardSubsidy(userId, lotteryGain, sign.getOrderId(), orderNo, sign.getId());
        } else if (LotteryCreditSupport.COMMISSION.equals(dest)) {
            signInSupport.creditRewardCommission(userId, lotteryGain, sign.getOrderId(), orderNo,
                    sign.getId(), sign.getProductId(), sign.getIdentityTagSnapshot(), sign.getExperienceSeq());
        } else {
            signInSupport.creditBalance(userId, lotteryGain, sign.getOrderId(), orderNo, sign.getId());
        }
    }

    private boolean resolveShowOneClick(Long userId, SignInRules rules) {
        return SignInOneClickSupport.show(
                SignInIdentityResolver.resolve(signInSupport.findRoleCodesJson(userId)),
                rules,
                signInSupport.findOneClickOverride(userId));
    }

    private String statusLabel(String status) {
        if ("ACTIVE".equals(status)) {
            return "进行中";
        }
        if ("COMPLETED".equals(status)) {
            return "已完成";
        }
        if ("CANCELLED".equals(status)) {
            return "已失效";
        }
        return status;
    }

    private long pageCurrent(Integer current) {
        return current == null || current < 1 ? 1L : current.longValue();
    }

    private long pageSize(Integer size) {
        return size == null || size < 1 ? 10L : size.longValue();
    }

}
