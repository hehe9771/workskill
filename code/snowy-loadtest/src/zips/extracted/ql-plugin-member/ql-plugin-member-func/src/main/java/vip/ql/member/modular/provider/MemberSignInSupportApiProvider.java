/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.provider;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.revenue.enums.FinanceRevenueTypeEnum;
import vip.ql.finance.api.FinanceMemberSupportApi;
import vip.ql.member.api.MemberSignInSupportApi;
import vip.ql.member.api.param.MemberSignInCreditParam;
import vip.ql.member.api.param.MemberSignInRewardQueryParam;
import vip.ql.member.api.result.MemberSignInRewardLogResult;
import vip.ql.member.modular.balance.entity.MemberBalanceLog;
import vip.ql.member.modular.log.support.MemberSignRewardLogStore;
import vip.ql.member.modular.log.td.TdengineRedPacketSignReader;
import vip.ql.member.modular.balance.service.MemberBalanceLogService;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;
import vip.ql.member.modular.subsidy.enums.MemberSubsidySceneEnum;
import vip.ql.member.modular.subsidy.service.MemberSubsidyLogService;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.enums.BeneficiaryMemberRoleMapper;
import vip.ql.member.modular.user.util.LotteryAccountResolver;
import vip.ql.member.modular.user.enums.MemberBalanceSceneEnum;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.member.modular.user.service.MemberUserExtService;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.business.entity.ShopOrderAllocDetail;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 签到红包会员支撑（部署于 ql-biz-app，供 ql-signin-app Feign）。
 *
 * @author lyq
 */
@Service
@RestController
public class MemberSignInSupportApiProvider implements MemberSignInSupportApi {

    private static final String BALANCE_LOG = "member_balance_log";
    private static final String SUBSIDY_LOG = "member_subsidy_log";

    @Resource
    private MemberSignRewardLogStore signRewardLogStore;
    @Resource
    private org.springframework.beans.factory.ObjectProvider<vip.ql.legacy.sync.fund.persist.LegacyFundExitHook> legacyFundExit;
    @Resource
    private MemberBalanceLogService memberBalanceLogService;
    @Resource
    private MemberUserExtService memberUserExtService;
    @Resource
    private MemberUserExtMapper memberUserExtMapper;
    @Resource
    private MemberSubsidyLogService memberSubsidyLogService;
    @Resource
    private OrderApi orderApi;
    @Lazy
    @Resource
    private FinanceMemberSupportApi financeMemberSupportApi;
    @Resource
    private TdengineRedPacketSignReader redPacketSignReader;

    @Override
    @PostMapping("/feign/member/signInSupport/countRewardLogs")
    public long countRewardLogs(@RequestBody(required = false) MemberSignInRewardQueryParam param) {
        if (param == null || param.getUserId() == null || param.getOrderId() == null
                || param.getFromInclusive() == null || param.getToInclusive() == null) {
            return 0L;
        }
        return countBalanceRewards(MemberSignRewardLogStore.ORDER_ID, param.getUserId(),
                List.of(param.getOrderId()), param.getFromInclusive(), param.getToInclusive())
                .getOrDefault(param.getOrderId(), 0L);
    }

    @Override
    @PostMapping("/feign/member/signInSupport/countRewardLogsByOrderIds")
    public Map<Long, Long> countRewardLogsByOrderIds(@RequestBody(required = false) MemberSignInRewardQueryParam param) {
        if (param == null || param.getUserId() == null || CollUtil.isEmpty(param.getOrderIds())
                || param.getFromInclusive() == null || param.getToInclusive() == null) {
            return Map.of();
        }
        return countBalanceRewards(MemberSignRewardLogStore.ORDER_ID, param.getUserId(),
                param.getOrderIds(), param.getFromInclusive(), param.getToInclusive());
    }

    @Override
    @PostMapping("/feign/member/signInSupport/countRewardLogsByPackageId")
    public long countRewardLogsByPackageId(@RequestBody(required = false) MemberSignInRewardQueryParam param) {
        if (param == null || param.getUserId() == null || param.getSignPackageId() == null
                || param.getFromInclusive() == null || param.getToInclusive() == null) {
            return 0L;
        }
        List<Long> packageIds = List.of(param.getSignPackageId());
        long balance = countBalanceRewards(MemberSignRewardLogStore.SIGN_PACKAGE_ID, param.getUserId(),
                packageIds, param.getFromInclusive(), param.getToInclusive())
                .getOrDefault(param.getSignPackageId(), 0L);
        long subsidy = countSubsidyRewards(param.getUserId(), packageIds,
                param.getFromInclusive(), param.getToInclusive())
                .getOrDefault(param.getSignPackageId(), 0L);
        return balance + subsidy + countCommissionDraws(param.getUserId(), packageIds,
                param.getFromInclusive(), param.getToInclusive())
                .getOrDefault(param.getSignPackageId(), 0L);
    }

    @Override
    @PostMapping("/feign/member/signInSupport/countRewardLogsByPackageIds")
    public Map<Long, Long> countRewardLogsByPackageIds(@RequestBody(required = false) MemberSignInRewardQueryParam param) {
        if (param == null || param.getUserId() == null || CollUtil.isEmpty(param.getSignPackageIds())
                || param.getFromInclusive() == null || param.getToInclusive() == null) {
            return Map.of();
        }
        Map<Long, Long> result = new HashMap<>();
        countBalanceRewards(MemberSignRewardLogStore.SIGN_PACKAGE_ID, param.getUserId(),
                param.getSignPackageIds(), param.getFromInclusive(), param.getToInclusive())
                .forEach((id, count) -> result.merge(id, count, Long::sum));
        countSubsidyRewards(param.getUserId(), param.getSignPackageIds(),
                param.getFromInclusive(), param.getToInclusive())
                .forEach((id, count) -> result.merge(id, count, Long::sum));
        countCommissionDraws(param.getUserId(), param.getSignPackageIds(),
                param.getFromInclusive(), param.getToInclusive())
                .forEach((id, count) -> {
                    if (id != null) {
                        result.merge(id, count, Long::sum);
                    }
                });
        return result;
    }

    @Override
    @PostMapping("/feign/member/signInSupport/findRoleCodesJson")
    public String findRoleCodesJson(@RequestParam(value = "userId", required = false) Long userId) {
        if (userId == null) {
            return "[]";
        }
        MemberUserExt ext = memberUserExtService.getById(userId);
        if (ext == null) {
            return "[]";
        }
        if (StrUtil.isNotBlank(ext.getRoleCodesJson())) {
            return ext.getRoleCodesJson();
        }
        if (StrUtil.isNotBlank(ext.getSpecialIdentity())) {
            String code = BeneficiaryMemberRoleMapper.canonicalizeBeneficiaryCode(ext.getSpecialIdentity());
            return "[{\"beneficiaryCode\":\"" + code + "\",\"status\":\"active\"}]";
        }
        return "[]";
    }

    @Override
    @PostMapping("/feign/member/signInSupport/listRewardLogs")
    public List<MemberSignInRewardLogResult> listRewardLogs(
            @RequestBody(required = false) MemberSignInRewardQueryParam param) {
        if (param == null || param.getUserId() == null) {
            return List.of();
        }
        if (param.getSignPackageId() == null && param.getOrderId() == null) {
            return List.of();
        }
        if (param.getSignPackageId() != null && redPacketSignReader != null && redPacketSignReader.available()) {
            List<MemberSignInRewardLogResult> fromTd = redPacketSignReader.listByPackage(
                    param.getUserId(), param.getSignPackageId());
            if (CollUtil.isNotEmpty(fromTd)) {
                return fromTd;
            }
        }
        List<MemberSignInRewardLogResult> result = new java.util.ArrayList<>();
        String keyColumn = param.getSignPackageId() != null
                ? MemberSignRewardLogStore.SIGN_PACKAGE_ID : MemberSignRewardLogStore.ORDER_ID;
        Long key = param.getSignPackageId() != null ? param.getSignPackageId() : param.getOrderId();
        signRewardLogStore.list(BALANCE_LOG, MemberBalanceSceneEnum.REWARD.getValue(), keyColumn,
                        param.getUserId(), key)
                .forEach(row -> result.add(toRewardLog(row.id(), row.amount(), row.createTime(), row.description(), "BALANCE")));
        signRewardLogStore.list(SUBSIDY_LOG, MemberSubsidySceneEnum.LOTTERY_GRANT.getValue(), keyColumn,
                        param.getUserId(), key)
                .forEach(row -> result.add(toRewardLog(row.id(), row.amount(), row.createTime(), row.description(), "SUBSIDY")));
        if (param.getSignPackageId() != null) {
            CollUtil.emptyIfNull(orderApi.listFirstOrderLotteryAllocs(
                    param.getUserId(),
                    List.of(param.getSignPackageId()), null, null))
                    .forEach(detail -> result.add(toCommissionReward(detail)));
        } else if (param.getOrderId() != null) {
            CollUtil.emptyIfNull(orderApi.listAllocDetailsByOrderId(param.getOrderId())).stream()
                    .filter(detail -> FinanceRevenueTypeEnum.FIRST_ORDER_LOTTERY.getValue()
                            .equals(detail.getRevenueType()))
                    .filter(detail -> java.util.Objects.equals(param.getUserId(), detail.getBeneficiaryUserId()))
                    .forEach(detail -> result.add(toCommissionReward(detail)));
        }
        result.sort(java.util.Comparator.comparing(MemberSignInRewardLogResult::getCreateTime,
                java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder())));
        return result;
    }

    private Map<Long, Long> countBalanceRewards(String keyColumn, Long userId, java.util.Collection<Long> keys,
                                                Date fromInclusive, Date toInclusive) {
        return signRewardLogStore.countByKey(BALANCE_LOG, MemberBalanceSceneEnum.REWARD.getValue(), keyColumn,
                userId, keys, fromInclusive, toInclusive);
    }

    private Map<Long, Long> countSubsidyRewards(Long userId, java.util.Collection<Long> packageIds,
                                                Date fromInclusive, Date toInclusive) {
        return signRewardLogStore.countByKey(SUBSIDY_LOG, MemberSubsidySceneEnum.LOTTERY_GRANT.getValue(),
                MemberSignRewardLogStore.SIGN_PACKAGE_ID, userId, packageIds, fromInclusive, toInclusive);
    }

    private static MemberSignInRewardLogResult toRewardLog(Long id, BigDecimal amount, Date createTime,
                                                           String description, String account) {
        MemberSignInRewardLogResult result = new MemberSignInRewardLogResult();
        result.setId(id);
        result.setAmount(ObjectUtil.defaultIfNull(amount, BigDecimal.ZERO));
        result.setCreateTime(createTime == null ? null : DateUtil.formatDateTime(createTime));
        result.setDescription(description);
        result.setAccount(account);
        return result;
    }

    private static MemberSignInRewardLogResult toCommissionReward(ShopOrderAllocDetail detail) {
        String remark = StrUtil.blankToDefault(detail.getRemark(), "首单抽奖");
        MemberSignInRewardLogResult row = toRewardLog(detail.getId(), detail.getAllocAmount(),
                detail.getCreateTime(), remark, "COMMISSION");
        row.setSignedTimes(seqFromRemark(remark));
        return row;
    }

    /** 佣金备注形如「首单抽奖 pack:{包} seq:{次}」。 */
    private static Integer seqFromRemark(String remark) {
        int idx = remark == null ? -1 : remark.lastIndexOf("seq:");
        if (idx < 0) {
            return null;
        }
        String rest = remark.substring(idx + 4).trim();
        int end = 0;
        while (end < rest.length() && Character.isDigit(rest.charAt(end))) {
            end++;
        }
        if (end == 0) {
            return null;
        }
        return Integer.valueOf(rest.substring(0, end));
    }


    /**
     * 签到红包入余额：行锁后 credit，流水 scene 记 REWARD。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @PostMapping("/feign/member/signInSupport/creditRewardBalance")
    public void creditRewardBalance(@RequestBody(required = false) MemberSignInCreditParam param) {
        if (param == null || param.getUserId() == null || param.getAmount() == null) {
            throw new CommonException("签到余额入账参数不完整");
        }
        String bizId = StrUtil.trim(param.getBizId());
        if (StrUtil.isBlank(bizId)) {
            bizId = null;
        }
        memberUserExtService.ensureExt(param.getUserId(), "-1");
        MemberUserExt ext = memberUserExtMapper.selectByIdForUpdate(param.getUserId());
        if (ext == null) {
            throw new CommonException("会员余额账户不存在");
        }
        if (StrUtil.isNotBlank(bizId) && memberBalanceLogService.exists(
                param.getUserId(), MemberBalanceSceneEnum.REWARD.getValue(), bizId)) {
            return;
        }
        BigDecimal after = ObjectUtil.defaultIfNull(ext.getBalance(), BigDecimal.ZERO).add(param.getAmount());
        if (memberUserExtMapper.creditBalance(param.getUserId(), param.getAmount()) != 1) {
            throw new CommonException("签到余额入账失败");
        }
        memberBalanceLogService.appendLog(param.getUserId(), ext.getTenantId(),
                MemberBalanceSceneEnum.REWARD.getValue(), param.getAmount(), after,
                "签到红包", null, param.getOrderId(), param.getOrderNo(), param.getSignPackageId(), bizId);
        pauseReward(param.getUserId(), param.getOrderNo());
    }

    @Override
    @PostMapping("/feign/member/signInSupport/creditRewardSubsidy")
    public void creditRewardSubsidy(@RequestBody(required = false) MemberSignInCreditParam param) {
        if (param == null || param.getUserId() == null || param.getAmount() == null) {
            throw new CommonException("签到补贴券入账参数不完整");
        }
        memberUserExtService.creditSubsidy(param.getUserId(), param.getAmount(), param.getOrderId(),
                param.getOrderNo(), MemberSubsidySceneEnum.LOTTERY_GRANT.getValue(),
                param.getSignPackageId(), null, param.getBizId());
    }

    /**
     * 签到佣金：同一抽奖包的同一次抽取只保留一条明细。结算失败留下明细，下次重试继续结这一笔。
     */
    @Override
    @PostMapping("/feign/member/signInSupport/creditRewardCommission")
    public void creditRewardCommission(@RequestBody(required = false) MemberSignInCreditParam param) {
        if (param == null || param.getUserId() == null || param.getAmount() == null
                || param.getSignPackageId() == null) {
            throw new CommonException("签到佣金入账参数不完整");
        }
        String roleCode = resolveCommissionRole(param.getUserId(), param.getIdentityTagSnapshot());
        if (StrUtil.isBlank(roleCode)) {
            roleCode = "USER";
        }
        String bizId = StrUtil.trim(param.getBizId());
        if (StrUtil.isBlank(bizId)) {
            bizId = null;
        }
        ShopOrderAllocDetail existing = findLotteryAlloc(param.getUserId(), param.getSignPackageId(), bizId);
        if (existing != null) {
            financeMemberSupportApi.settleDetail(existing.getId(), "首单抽奖入账", false);
            return;
        }
        Date now = new Date();
        int seq = param.getExperienceSeq() == null || param.getExperienceSeq() < 1 ? 1 : param.getExperienceSeq();
        ShopOrderAllocDetail detail = new ShopOrderAllocDetail();
        detail.setId(IdWorker.getId());
        detail.setTenantId("-1");
        detail.setOrderId(param.getOrderId());
        detail.setOrderNo(param.getOrderNo());
        detail.setProductId(param.getProductId());
        detail.setBeneficiaryUserId(param.getUserId());
        detail.setRoleCode(roleCode);
        detail.setRevenueType(FinanceRevenueTypeEnum.FIRST_ORDER_LOTTERY.getValue());
        detail.setAllocAmount(param.getAmount());
        detail.setSettleStatus("PENDING");
        detail.setSettleAt(now);
        detail.setAllocRuleId(param.getSignPackageId());
        detail.setBizId(bizId);
        detail.setRemark("首单抽奖 pack:" + param.getSignPackageId() + " seq:" + seq);
        try {
            orderApi.insertAllocDetail(detail);
        } catch (DuplicateKeyException duplicated) {
            existing = findLotteryAlloc(param.getUserId(), param.getSignPackageId(), bizId);
            if (existing == null) {
                throw duplicated;
            }
            financeMemberSupportApi.settleDetail(existing.getId(), "首单抽奖入账", false);
            return;
        }
        financeMemberSupportApi.settleDetail(detail.getId(), "首单抽奖入账", false);
    }

    private ShopOrderAllocDetail findLotteryAlloc(Long userId, Long signPackageId, String bizId) {
        if (StrUtil.isBlank(bizId) || userId == null || signPackageId == null || orderApi == null) {
            return null;
        }
        List<ShopOrderAllocDetail> rows = orderApi.listFirstOrderLotteryAllocs(
                userId, List.of(signPackageId), null, null);
        for (ShopOrderAllocDetail row : CollUtil.emptyIfNull(rows)) {
            if (bizId.equals(row.getBizId())) {
                return row;
            }
        }
        return null;
    }

    /**
     * 同时有服务商和仓储中心时，抽奖佣金进服务商角色账户。
     */
    private String resolveCommissionRole(Long userId, String identityTagSnapshot) {
        if (userId != null && memberUserExtMapper != null) {
            MemberUserExt ext = memberUserExtMapper.selectById(userId);
            if (ext != null
                    && LotteryAccountResolver.extractBeneficiaryCodes(ext.getRoleCodesJson()).contains("providerB")) {
                return "providerB";
            }
        }
        return BeneficiaryMemberRoleMapper.inferBeneficiaryFromIdentity(identityTagSnapshot);
    }

    private Map<Long, Long> countCommissionDraws(Long userId, java.util.Collection<Long> packageIds,
                                                   Date fromInclusive, Date toInclusive) {
        if (userId == null || CollUtil.isEmpty(packageIds) || orderApi == null) {
            return Map.of();
        }
        return CollUtil.emptyIfNull(orderApi.listFirstOrderLotteryAllocs(
                        userId, packageIds, fromInclusive, toInclusive)).stream()
                .filter(detail -> detail.getAllocRuleId() != null)
                .collect(Collectors.groupingBy(ShopOrderAllocDetail::getAllocRuleId, Collectors.counting()));
    }

    private void pauseReward(Long userId, String orderNo) {
        vip.ql.legacy.sync.fund.persist.LegacyFundExitHook hook =
                legacyFundExit == null ? null : legacyFundExit.getIfAvailable();
        if (hook != null) {
            hook.pause(userId, "REWARD", orderNo);
        }
    }
}
