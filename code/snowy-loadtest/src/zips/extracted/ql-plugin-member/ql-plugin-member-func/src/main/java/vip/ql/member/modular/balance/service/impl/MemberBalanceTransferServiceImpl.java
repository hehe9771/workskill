/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;
import vip.ql.legacy.sync.fund.persist.LegacyFundExitHook;
import vip.ql.finance.api.FinanceMemberSupportApi;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeItemResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.finance.modular.rule.result.FinanceTransferLimitRulesResult;
import vip.ql.finance.modular.rule.support.FinanceTransferFeeSupport;
import vip.ql.member.modular.balance.entity.MemberBalanceTransfer;
import vip.ql.member.modular.balance.enums.MemberBalanceTransferRiskEnum;
import vip.ql.member.modular.balance.mapper.MemberBalanceTransferMapper;
import vip.ql.member.modular.balance.param.MemberBalanceTransferPageParam;
import vip.ql.member.modular.balance.param.MemberBalanceTransferExportRow;
import vip.ql.member.modular.balance.param.MemberBalanceTransferParam;
import vip.ql.member.modular.balance.result.MemberBalanceTransferSummaryResult;
import vip.ql.member.modular.balance.service.MemberBalanceLogService;
import vip.ql.member.modular.balance.service.MemberBalanceTransferService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.enums.MemberBalanceSceneEnum;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.member.modular.user.service.MemberUserExtService;
import vip.ql.member.modular.user.support.MemberUserIdResolveSupport;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 会员余额转账服务实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class MemberBalanceTransferServiceImpl extends ServiceImpl<MemberBalanceTransferMapper, MemberBalanceTransfer>
        implements MemberBalanceTransferService {

    private static final String STATUS_SUCCESS = "SUCCESS";
    private static final String STATUS_RISK_REJECTED = "RISK_REJECTED";

    @Resource
    private MemberUserExtService memberUserExtService;

    @Resource
    private MemberBalanceLogService memberBalanceLogService;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private MemberUserExtMapper memberUserExtMapper;

    @Resource
    private FinanceMemberSupportApi financeMemberSupportApi;

    @Resource
    private ObjectProvider<LegacyFundExitHook> legacyFundExit;

    @Resource
    private MemberUserIdResolveSupport memberUserIdResolveSupport;

    @Override
    public Page<MemberBalanceTransfer> page(MemberBalanceTransferPageParam pageParam) {
        return queryPage(pageParam, null);
    }

    @Override
    public void export(MemberBalanceTransferPageParam pageParam, HttpServletResponse response) throws IOException {
        QueryWrapper<MemberBalanceTransfer> queryWrapper = buildQueryWrapper(pageParam, null);
        queryWrapper.lambda().orderByDesc(MemberBalanceTransfer::getCreateTime);
        queryWrapper.last("LIMIT 5000");
        List<MemberBalanceTransfer> list = this.list(queryWrapper);
        if (ObjectUtil.isEmpty(list)) {
            throw new CommonException("没有可导出的数据");
        }
        fillUserInfo(list);
        List<MemberBalanceTransferExportRow> rows = list.stream().map(record -> {
            MemberBalanceTransferExportRow row = new MemberBalanceTransferExportRow();
            row.setId(record.getId());
            row.setTransferNo(record.getTransferNo());
            row.setTransferType(transferTypeLabel(record.getTransferType()));
            row.setFromCid(record.getFromCid());
            row.setFromAccount(record.getFromAccount());
            row.setFromUserName(record.getFromUserName());
            row.setToCid(record.getToCid());
            row.setToAccount(record.getToAccount());
            row.setToUserName(record.getToUserName());
            row.setAmount(record.getAmount());
            row.setServiceFee(record.getServiceFee());
            row.setFeeMode(feeModeLabel(record.getFeeMode()));
            row.setFromBeforeBalance(record.getFromBeforeBalance());
            row.setFromAfterBalance(record.getFromAfterBalance());
            row.setToBeforeBalance(record.getToBeforeBalance());
            row.setToAfterBalance(record.getToAfterBalance());
            row.setStatus(transferStatusLabel(record.getStatus()));
            row.setFailReason(record.getFailReason());
            row.setRiskFlag("Y".equals(record.getRiskFlag()) ? "是" : "N".equals(record.getRiskFlag()) ? "否" : record.getRiskFlag());
            row.setRiskCode(record.getRiskCode());
            row.setRiskReason(record.getRiskReason());
            row.setRemark(record.getRemark());
            row.setCreateTime(record.getCreateTime());
            row.setFinishTime(record.getFinishTime());
            return row;
        }).collect(Collectors.toList());

        File tempFile = null;
        try {
            String fileName = "转账记录_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), MemberBalanceTransferExportRow.class).sheet("转账记录").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 转账记录导出失败：", e);
            CommonResponseUtil.renderError(response, "转账记录导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    @Override
    public Page<MemberBalanceTransfer> clientPage(Long userId, MemberBalanceTransferPageParam pageParam) {
        pageParam.setUserId(userId);
        return queryPage(pageParam, userId);
    }

    @Override
    public MemberBalanceTransferSummaryResult summary(MemberBalanceTransferPageParam pageParam) {
        QueryWrapper<MemberBalanceTransfer> baseWrapper = buildQueryWrapper(pageParam, null);
        MemberBalanceTransferSummaryResult result = new MemberBalanceTransferSummaryResult();
        result.setTotalCount(this.count(baseWrapper));

        QueryWrapper<MemberBalanceTransfer> successOutWrapper = buildQueryWrapper(pageParam, null);
        successOutWrapper.lambda().eq(MemberBalanceTransfer::getStatus, STATUS_SUCCESS);
        successOutWrapper.select("IFNULL(SUM(amount),0) AS totalAmount");
        Map<String, Object> outAmountMap = this.getMap(successOutWrapper);
        result.setOutAmount(toBigDecimal(outAmountMap == null ? null : outAmountMap.get("totalAmount")));

        QueryWrapper<MemberBalanceTransfer> successInWrapper = buildQueryWrapper(pageParam, null);
        successInWrapper.lambda().eq(MemberBalanceTransfer::getStatus, STATUS_SUCCESS);
        successInWrapper.select("IFNULL(SUM(amount - IFNULL(service_fee,0)),0) AS totalAmount");
        Map<String, Object> inAmountMap = this.getMap(successInWrapper);
        result.setInAmount(toBigDecimal(inAmountMap == null ? null : inAmountMap.get("totalAmount")));

        QueryWrapper<MemberBalanceTransfer> riskWrapper = buildQueryWrapper(pageParam, null);
        riskWrapper.lambda().eq(MemberBalanceTransfer::getRiskFlag, "Y");
        result.setRiskCount(this.count(riskWrapper));

        List<MemberBalanceTransferSummaryResult.RiskTypeCount> riskTypeCounts = Arrays.stream(MemberBalanceTransferRiskEnum.values())
                .map(item -> {
                    QueryWrapper<MemberBalanceTransfer> typeWrapper = buildQueryWrapper(pageParam, null);
                    typeWrapper.lambda().eq(MemberBalanceTransfer::getRiskFlag, "Y")
                            .eq(MemberBalanceTransfer::getRiskCode, item.getCode());
                    MemberBalanceTransferSummaryResult.RiskTypeCount typeCount = new MemberBalanceTransferSummaryResult.RiskTypeCount();
                    typeCount.setCode(item.getCode());
                    typeCount.setLabel(item.getLabel());
                    typeCount.setCount(this.count(typeWrapper));
                    return typeCount;
                })
                .collect(Collectors.toList());
        result.setRiskTypeCounts(riskTypeCounts);
        return result;
    }

    /**
     * 同步转账：锁双方账户后先过风控限额，再扣手续费入对方账。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public MemberBalanceTransfer transfer(MemberBalanceTransferParam param, String operatorFromUserId) {
        Long fromUserId = StrUtil.isNotBlank(operatorFromUserId)
                ? Long.valueOf(operatorFromUserId) : param.getFromUserId();
        if (fromUserId == null) {
            throw new CommonException("转出用户不能为空");
        }
        if (java.util.Objects.equals(fromUserId, param.getToUserId())) {
            throw new CommonException("不能向自己转账");
        }
        if (param.getAmount() == null || param.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("转账金额必须大于0");
        }
        if (StrUtil.isBlank(param.getClientRequestId())) {
            throw new CommonException("clientRequestId不能为空");
        }
        MemberBalanceTransfer existing = findIdempotentTransfer(param.getClientRequestId());
        if (existing != null) {
            return requireSameIdempotentRequest(existing, fromUserId, param);
        }
        validateUserExists(fromUserId);
        validateUserExists(param.getToUserId());

        Map<Long, MemberUserExt> lockedAccounts = lockAccounts(fromUserId, param.getToUserId());
        existing = findIdempotentTransfer(param.getClientRequestId());
        if (existing != null) {
            return requireSameIdempotentRequest(existing, fromUserId, param);
        }
        MemberUserExt fromExt = lockedAccounts.get(fromUserId);
        MemberUserExt toExt = lockedAccounts.get(param.getToUserId());
        BigDecimal fromBefore = ObjectUtil.defaultIfNull(fromExt.getBalance(), BigDecimal.ZERO);
        BigDecimal toBefore = ObjectUtil.defaultIfNull(toExt.getBalance(), BigDecimal.ZERO);

        MemberBalanceTransfer record = new MemberBalanceTransfer();
        Long id = com.baomidou.mybatisplus.core.toolkit.IdWorker.getId();
        record.setId(id);
        record.setTenantId(fromExt.getTenantId());
        record.setTransferNo("BT" + id);
        record.setClientRequestId(param.getClientRequestId());
        record.setClientIp(param.getClientIp());
        record.setDeviceId(param.getDeviceId());
        record.setFromUserId(fromUserId);
        record.setToUserId(param.getToUserId());
        record.setAmount(param.getAmount());
        record.setFromBeforeBalance(fromBefore);
        record.setToBeforeBalance(toBefore);
        record.setRemark(param.getRemark());

        String riskCode = evaluateRisk(fromUserId, param.getToUserId(), param.getAmount(), fromBefore);
        if (StrUtil.isNotBlank(riskCode)) {
            return rejectTransfer(record, riskCode);
        }

        FinanceTransferFeeRulesResult feeRules = financeMemberSupportApi.getTransferFeeRules();
        FinanceTransferFeeItemResult feeRule = FinanceTransferFeeSupport.mergeItem(
                feeRules == null ? null : feeRules.getBalanceTransfer());
        FinanceTransferFeeSupport.validateForTransfer(feeRule, param.getAmount());
        BigDecimal fee = FinanceTransferFeeSupport.calcFee(feeRule, param.getAmount());
        BigDecimal arrive = FinanceTransferFeeSupport.arriveAmount(param.getAmount(), fee);
        record.setServiceFee(fee);
        record.setFeeMode(feeRule.getMode());
        record.setArriveAmount(arrive);

        BigDecimal fromAfter = fromBefore.subtract(param.getAmount());
        BigDecimal toAfter = toBefore.add(arrive);
        if (memberUserExtMapper.debitBalance(fromUserId, param.getAmount()) != 1) {
            throw new CommonException("余额不足");
        }
        if (memberUserExtMapper.creditBalance(param.getToUserId(), arrive) != 1) {
            throw new CommonException("转入用户余额账户不存在");
        }

        record.setStatus(STATUS_SUCCESS);
        record.setFinishTime(new Date());
        record.setRiskFlag("N");
        record.setFromAfterBalance(fromAfter);
        record.setToAfterBalance(toAfter);
        saveTransferRecord(record);

        memberBalanceLogService.appendLog(fromUserId, fromExt.getTenantId(),
                MemberBalanceSceneEnum.TRANSFER_OUT.getValue(), param.getAmount().negate(), fromAfter,
                MemberBalanceSceneEnum.TRANSFER_OUT.getLabel(), param.getRemark(), record.getId(), record.getTransferNo());
        memberBalanceLogService.appendLog(param.getToUserId(), toExt.getTenantId(),
                MemberBalanceSceneEnum.TRANSFER_IN.getValue(), arrive, toAfter,
                MemberBalanceSceneEnum.TRANSFER_IN.getLabel(), param.getRemark(), record.getId(), record.getTransferNo());
        pauseTransfer(fromUserId, param.getToUserId(), record.getTransferNo());
        triggerConfiguredTransferAlerts(record, toBefore);
        return record;
    }

    private MemberBalanceTransfer findIdempotentTransfer(String clientRequestId) {
        if (StrUtil.isBlank(clientRequestId)) {
            return null;
        }
        return this.lambdaQuery()
                .eq(MemberBalanceTransfer::getClientRequestId, clientRequestId)
                .last("LIMIT 1")
                .one();
    }

    private MemberBalanceTransfer requireSameIdempotentRequest(MemberBalanceTransfer existing, Long fromUserId,
                                                                 MemberBalanceTransferParam param) {
        boolean sameRequest = java.util.Objects.equals(existing.getFromUserId(), fromUserId)
                && java.util.Objects.equals(existing.getToUserId(), param.getToUserId())
                && existing.getAmount() != null && existing.getAmount().compareTo(param.getAmount()) == 0;
        if (!sameRequest) {
            throw new CommonException("幂等键已被其他转账请求使用");
        }
        return existing;
    }

    private void saveTransferRecord(MemberBalanceTransfer record) {
        try {
            if (!this.save(record)) {
                throw new CommonException("转账记录保存失败");
            }
        } catch (DuplicateKeyException e) {
            throw new CommonException("转账请求重复，请勿重复提交");
        }
    }

    /** 按用户 id 排序加锁，避免 AB/BA 转账互相死锁。 */
    private Map<Long, MemberUserExt> lockAccounts(Long fromUserId, Long toUserId) {
        List<Long> userIds = Stream.of(fromUserId, toUserId).distinct().sorted(Comparator.naturalOrder()).toList();
        userIds.forEach(userId -> memberUserExtService.ensureExt(userId, "-1"));
        Map<Long, MemberUserExt> result = userIds.stream()
                .map(memberUserExtMapper::selectByIdForUpdate)
                .filter(ObjectUtil::isNotEmpty)
                .collect(Collectors.toMap(MemberUserExt::getId, item -> item));
        if (result.size() != userIds.size()) {
            throw new CommonException("用户余额账户不存在");
        }
        return result;
    }

    /** 余额不够记 R5，超单笔/日/月限额记 R4，通过才返回空。 */
    private String evaluateRisk(Long fromUserId, Long toUserId, BigDecimal amount, BigDecimal fromBefore) {
        if (fromBefore.compareTo(amount) < 0) {
            return MemberBalanceTransferRiskEnum.R5.getCode();
        }
        FinanceTransferLimitRulesResult limits = financeMemberSupportApi.getTransferLimitRules();
        if (limits != null && limits.getSingleLimit() != null && amount.compareTo(limits.getSingleLimit()) > 0) {
            return MemberBalanceTransferRiskEnum.R4.getCode();
        }
        if (limits != null && exceedsAccumulatedLimit(fromUserId, amount, limits.getDailyLimit(), true)) {
            return MemberBalanceTransferRiskEnum.R4.getCode();
        }
        if (limits != null && exceedsAccumulatedLimit(fromUserId, amount, limits.getMonthlyLimit(), false)) {
            return MemberBalanceTransferRiskEnum.R4.getCode();
        }
        return null;
    }

    /** 风控规则中“预警”类规则只产生告警，不阻断已经通过转账限额校验的交易。 */
    private void triggerConfiguredTransferAlerts(MemberBalanceTransfer record, BigDecimal toBefore) {
        vip.ql.finance.modular.rule.result.FinanceRiskRulesResult rules = financeMemberSupportApi.getRiskRules();
        if (rules == null || !Boolean.TRUE.equals(rules.getEnabled()) || ObjectUtil.isEmpty(rules.getRules())) {
            return;
        }
        List<vip.ql.finance.modular.rule.result.FinanceRiskRulesResult.RuleItem> triggered = new ArrayList<>();
        vip.ql.finance.modular.rule.result.FinanceRiskRulesResult.RuleItem frequent = riskRule(rules, "FREQUENT_TRANSFER");
        if (frequent != null && Boolean.TRUE.equals(frequent.getEnabled())) {
            int dailyLimit = ObjectUtil.defaultIfNull(frequent.getPrimaryValue(), new BigDecimal("50")).intValue();
            int minutes = ObjectUtil.defaultIfNull(frequent.getSecondaryValue(), new BigDecimal("10")).intValue();
            int windowLimit = ObjectUtil.defaultIfNull(frequent.getTertiaryValue(), new BigDecimal("5")).intValue();
            long dailyCount = this.lambdaQuery().eq(MemberBalanceTransfer::getFromUserId, record.getFromUserId())
                    .eq(MemberBalanceTransfer::getStatus, STATUS_SUCCESS)
                    .ge(MemberBalanceTransfer::getCreateTime, DateUtil.beginOfDay(new Date())).count();
            long windowCount = this.lambdaQuery().eq(MemberBalanceTransfer::getFromUserId, record.getFromUserId())
                    .eq(MemberBalanceTransfer::getStatus, STATUS_SUCCESS)
                    .ge(MemberBalanceTransfer::getCreateTime, DateUtil.offsetMinute(new Date(), -minutes)).count();
            if (dailyCount >= dailyLimit || windowCount >= windowLimit) {
                triggered.add(frequent);
            }
        }
        vip.ql.finance.modular.rule.result.FinanceRiskRulesResult.RuleItem surge = riskRule(rules, "BALANCE_SURGE");
        if (surge != null && Boolean.TRUE.equals(surge.getEnabled())) {
            BigDecimal multiple = ObjectUtil.defaultIfNull(surge.getPrimaryValue(), new BigDecimal("5"));
            if (toBefore.compareTo(BigDecimal.ZERO) > 0 && record.getAmount().compareTo(toBefore.multiply(multiple)) >= 0) {
                triggered.add(surge);
            }
        }
        vip.ql.finance.modular.rule.result.FinanceRiskRulesResult.RuleItem newAccount = riskRule(rules, "NEW_ACCOUNT_LARGE_OPERATION");
        if (newAccount != null && Boolean.TRUE.equals(newAccount.getEnabled())) {
            MemberClientUser user = memberClientUserMapper.selectById(record.getFromUserId());
            int days = ObjectUtil.defaultIfNull(newAccount.getPrimaryValue(), new BigDecimal("7")).intValue();
            BigDecimal threshold = ObjectUtil.defaultIfNull(newAccount.getSecondaryValue(), new BigDecimal("20000"));
            if (user != null && user.getCreateTime() != null
                    && !user.getCreateTime().before(DateUtil.offsetDay(new Date(), -days))
                    && record.getAmount().compareTo(threshold) >= 0) {
                triggered.add(newAccount);
            }
        }
        vip.ql.finance.modular.rule.result.FinanceRiskRulesResult.RuleItem sameIp = riskRule(rules, "SAME_IP_MULTI_ACCOUNT");
        if (sameIp != null && Boolean.TRUE.equals(sameIp.getEnabled()) && StrUtil.isNotBlank(record.getClientIp())) {
            int hours = ObjectUtil.defaultIfNull(sameIp.getPrimaryValue(), new BigDecimal("24")).intValue();
            int accountLimit = ObjectUtil.defaultIfNull(sameIp.getSecondaryValue(), new BigDecimal("3")).intValue();
            Date since = DateUtil.offsetHour(new Date(), -hours);
            Set<String> accountIds = new HashSet<>();
            this.lambdaQuery().eq(MemberBalanceTransfer::getClientIp, record.getClientIp())
                    .ge(MemberBalanceTransfer::getCreateTime, since).list()
                    .forEach(item -> accountIds.add(item.getFromUserId() == null ? null : String.valueOf(item.getFromUserId())));
            financeMemberSupportApi.listUserCashByClientIpSince(record.getClientIp(), since)
                    .forEach(item -> accountIds.add(item.getUserId() == null ? null : String.valueOf(item.getUserId())));
            if (accountIds.size() >= accountLimit) {
                triggered.add(sameIp);
            }
        }
        if (!triggered.isEmpty()) {
            record.setRiskFlag("Y");
            record.setRiskReason(triggered.stream().map(vip.ql.finance.modular.rule.result.FinanceRiskRulesResult.RuleItem::getRuleName)
                    .collect(Collectors.joining("、")));
            this.updateById(record);
            for (vip.ql.finance.modular.rule.result.FinanceRiskRulesResult.RuleItem item : triggered) {
                financeMemberSupportApi.triggerAlert("TRANSFER", record.getId(),
                        record.getFromUserId(),
                        StrUtil.blankToDefault(item.getRiskLevel(), "medium"), item.getRuleName(), item.getRuleCode());
                applyAutoAction(item, record.getFromUserId());
            }
        }
    }

    private void applyAutoAction(vip.ql.finance.modular.rule.result.FinanceRiskRulesResult.RuleItem item, Long userId) {
        if (!"FREEZE_ACCOUNT".equalsIgnoreCase(item.getAutoAction())) {
            return;
        }
        MemberClientUser user = memberClientUserMapper.selectById(userId);
        if (user != null && !"DISABLE".equals(user.getUserStatus())) {
            user.setUserStatus("DISABLE");
            memberClientUserMapper.updateById(user);
        }
    }

    private vip.ql.finance.modular.rule.result.FinanceRiskRulesResult.RuleItem riskRule(
            vip.ql.finance.modular.rule.result.FinanceRiskRulesResult rules, String code) {
        return rules.getRules().stream().filter(item -> code.equals(item.getRuleCode())).findFirst().orElse(null);
    }

    private boolean exceedsAccumulatedLimit(Long userId, BigDecimal amount, BigDecimal limit, boolean daily) {
        if (limit == null) {
            return false;
        }
        Date now = new Date();
        Date start = daily ? DateUtil.beginOfDay(now) : DateUtil.beginOfMonth(now);
        QueryWrapper<MemberBalanceTransfer> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(MemberBalanceTransfer::getFromUserId, userId)
                .eq(MemberBalanceTransfer::getStatus, STATUS_SUCCESS)
                .ge(MemberBalanceTransfer::getCreateTime, start);
        wrapper.select("IFNULL(SUM(amount),0) AS totalAmount");
        Map<String, Object> totalMap = this.getMap(wrapper);
        BigDecimal used = toBigDecimal(totalMap == null ? null : totalMap.get("totalAmount"));
        return used.add(amount).compareTo(limit) > 0;
    }

    /** 限额/风控拦截：记失败单并告警，余额不动。 */
    private MemberBalanceTransfer rejectTransfer(MemberBalanceTransfer record, String riskCode) {
        record.setStatus(STATUS_RISK_REJECTED);
        record.setRiskFlag("Y");
        record.setRiskCode(riskCode);
        record.setRiskReason(MemberBalanceTransferRiskEnum.labelOf(riskCode));
        record.setFromAfterBalance(record.getFromBeforeBalance());
        record.setToAfterBalance(record.getToBeforeBalance());
        saveTransferRecord(record);
        financeMemberSupportApi.triggerAlert("TRANSFER", record.getId(),
                record.getFromUserId(),
                "R4".equals(riskCode) || "R5".equals(riskCode) ? "high" : "medium",
                record.getRiskReason(), "R4".equals(riskCode) ? "ABNORMAL_AMOUNT" : "FREQUENT_TRANSFER");
        return record;
    }

    private long countOutSuccessInMinute(Long userId) {
        return countSuccessInMinute(userId, true);
    }

    private long countInSuccessInMinute(Long userId) {
        return countSuccessInMinute(userId, false);
    }

    private long countSuccessInMinute(Long userId, boolean asSender) {
        Date oneMinuteAgo = DateUtil.offsetMinute(new Date(), -1);
        return this.lambdaQuery()
                .eq(asSender ? MemberBalanceTransfer::getFromUserId : MemberBalanceTransfer::getToUserId, userId)
                .eq(MemberBalanceTransfer::getStatus, STATUS_SUCCESS)
                .ge(MemberBalanceTransfer::getCreateTime, oneMinuteAgo)
                .count();
    }

    private void validateUserExists(Long userId) {
        MemberClientUser user = memberClientUserMapper.selectById(userId);
        if (ObjectUtil.isEmpty(user)) {
            throw new CommonException("用户不存在，id值为：{}", userId);
        }
    }

    private Page<MemberBalanceTransfer> queryPage(MemberBalanceTransferPageParam pageParam, Long fixedUserId) {
        QueryWrapper<MemberBalanceTransfer> queryWrapper = buildQueryWrapper(pageParam, fixedUserId);
        queryWrapper.lambda().orderByDesc(MemberBalanceTransfer::getCreateTime);
        Page<MemberBalanceTransfer> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        fillUserInfo(page.getRecords());
        return page;
    }

    private QueryWrapper<MemberBalanceTransfer> buildQueryWrapper(MemberBalanceTransferPageParam pageParam, Long fixedUserId) {
        QueryWrapper<MemberBalanceTransfer> queryWrapper = new QueryWrapper<MemberBalanceTransfer>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(fixedUserId)) {
            queryWrapper.lambda().and(w -> w.eq(MemberBalanceTransfer::getFromUserId, fixedUserId)
                    .or().eq(MemberBalanceTransfer::getToUserId, fixedUserId));
        } else if (ObjectUtil.isNotEmpty(pageParam.getUserId())) {
            Long userId = memberUserIdResolveSupport.resolveForFilter(pageParam.getUserId());
            queryWrapper.lambda().and(w -> w.eq(MemberBalanceTransfer::getFromUserId, userId)
                    .or().eq(MemberBalanceTransfer::getToUserId, userId));
        }
        if (ObjectUtil.isNotEmpty(pageParam.getFromUserId())) {
            queryWrapper.lambda().eq(MemberBalanceTransfer::getFromUserId,
                    memberUserIdResolveSupport.resolveForFilter(pageParam.getFromUserId()));
        }
        if (ObjectUtil.isNotEmpty(pageParam.getToUserId())) {
            queryWrapper.lambda().eq(MemberBalanceTransfer::getToUserId,
                    memberUserIdResolveSupport.resolveForFilter(pageParam.getToUserId()));
        }
        if (ObjectUtil.isNotEmpty(pageParam.getTransferNo())) {
            queryWrapper.lambda().like(MemberBalanceTransfer::getTransferNo, pageParam.getTransferNo());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getStatus())) {
            queryWrapper.lambda().eq(MemberBalanceTransfer::getStatus, pageParam.getStatus());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getRiskFlag())) {
            queryWrapper.lambda().eq(MemberBalanceTransfer::getRiskFlag, pageParam.getRiskFlag());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getRiskCode())) {
            queryWrapper.lambda().eq(MemberBalanceTransfer::getRiskCode, pageParam.getRiskCode());
        }
		if (ObjectUtil.isNotEmpty(pageParam.getStartTime())) {
			queryWrapper.lambda().ge(MemberBalanceTransfer::getCreateTime, DateUtil.parse(pageParam.getStartTime()));
		}
		if (ObjectUtil.isNotEmpty(pageParam.getEndTime())) {
			queryWrapper.lambda().le(MemberBalanceTransfer::getCreateTime, DateUtil.parse(pageParam.getEndTime()));
		}
		if ("PLATFORM_TO_USER".equals(pageParam.getTransferType())) {
			queryWrapper.lambda().isNull(MemberBalanceTransfer::getFromUserId)
					.isNotNull(MemberBalanceTransfer::getToUserId);
		} else if ("USER_TO_PLATFORM".equals(pageParam.getTransferType())) {
			queryWrapper.lambda().isNotNull(MemberBalanceTransfer::getFromUserId)
					.isNull(MemberBalanceTransfer::getToUserId);
		} else if ("USER_TO_USER".equals(pageParam.getTransferType())) {
			queryWrapper.lambda().isNotNull(MemberBalanceTransfer::getFromUserId)
					.isNotNull(MemberBalanceTransfer::getToUserId);
		}
        return queryWrapper;
    }

    private void fillUserInfo(List<MemberBalanceTransfer> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        List<Long> userIds = records.stream()
                .flatMap(r -> Stream.of(r.getFromUserId(), r.getToUserId()))
                .filter(java.util.Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<String, MemberClientUser> userMap = memberClientUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(u -> String.valueOf(u.getId()), u -> u, (a, b) -> a));
        records.forEach(record -> {
            MemberClientUser fromUser = userMap.get(record.getFromUserId() == null ? null : String.valueOf(record.getFromUserId()));
            if (ObjectUtil.isNotEmpty(fromUser)) {
                record.setFromAccount(fromUser.getAccount());
                record.setFromCid(fromUser.getCid());
                record.setFromUserName(fromUser.getName());
            }
            MemberClientUser toUser = userMap.get(record.getToUserId() == null ? null : String.valueOf(record.getToUserId()));
            if (ObjectUtil.isNotEmpty(toUser)) {
                record.setToAccount(toUser.getAccount());
                record.setToCid(toUser.getCid());
                record.setToUserName(toUser.getName());
            }
        });
    }

    private String transferTypeLabel(String transferType) {
        if ("BALANCE".equals(transferType)) {
            return "余额";
        }
        if ("COMMISSION".equals(transferType)) {
            return "佣金";
        }
        if ("REFUND_FUND".equals(transferType)) {
            return "退款金";
        }
        return transferType;
    }

    private String feeModeLabel(String feeMode) {
        if ("RATE".equals(feeMode)) {
            return "按比例";
        }
        if ("FIXED".equals(feeMode)) {
            return "固定";
        }
        return feeMode;
    }

    private String transferStatusLabel(String status) {
        if ("PENDING".equals(status)) {
            return "待处理";
        }
        if ("PROCESSING".equals(status)) {
            return "处理中";
        }
        if ("SUCCESS".equals(status)) {
            return "已完成";
        }
        if ("REFUNDED".equals(status)) {
            return "已退回";
        }
        if ("RISK_REJECTED".equals(status)) {
            return "风控拦截";
        }
        if ("RETRY_WAIT".equals(status)) {
            return "待重试";
        }
        return status;
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        return new BigDecimal(String.valueOf(value));
    }

    private void pauseTransfer(Long fromUserId, Long toUserId, String transferNo) {
        LegacyFundExitHook hook = legacyFundExit == null ? null : legacyFundExit.getIfAvailable();
        if (hook == null) {
            return;
        }
        hook.pause(fromUserId, "TRANSFER_OUT", transferNo);
        hook.pause(toUserId, "TRANSFER_IN", transferNo);
    }
}
