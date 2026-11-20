/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.refundfund.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.api.FinanceMemberSupportApi;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeItemResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.finance.modular.rule.support.FinanceExchangeCalculator;
import vip.ql.finance.modular.rule.support.FinanceTransferFeeSupport;
import vip.ql.legacy.sync.fund.LegacyFundPayloads;
import vip.ql.legacy.sync.fund.persist.LegacyFundExitHook;
import vip.ql.member.modular.balance.entity.MemberBalanceTransfer;
import vip.ql.member.modular.balance.mapper.MemberBalanceTransferMapper;
import vip.ql.member.modular.refundfund.entity.MemberRefundFundLog;
import vip.ql.member.modular.refundfund.enums.MemberRefundFundSceneEnum;
import vip.ql.member.modular.refundfund.param.MemberRefundFundConvertParam;
import vip.ql.member.modular.refundfund.param.MemberRefundFundLogPageParam;
import vip.ql.member.modular.refundfund.result.MemberRefundFundProfileResult;
import vip.ql.member.modular.refundfund.result.MemberRefundFundRecordResult;
import vip.ql.member.modular.rechargefund.enums.MemberRechargeFundSceneEnum;
import vip.ql.member.modular.rechargefund.service.MemberRechargeFundService;
import vip.ql.member.modular.refundfund.service.MemberRefundFundLogService;
import vip.ql.member.modular.refundfund.service.MemberRefundFundService;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.enums.MemberBalanceSceneEnum;
import vip.ql.member.modular.user.service.MemberUserExtService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

/**
 * C端退款金 Service 实现
 *
 * @author lyq
 */
@Service
public class MemberRefundFundServiceImpl implements MemberRefundFundService {

    private static final String STATUS_SUCCESS = "SUCCESS";
    private static final String TRANSFER_TYPE_REFUND_FUND = "REFUND_FUND";
    private static final String TRANSFER_TYPE_REFUND_TO_RECHARGE = "REFUND_TO_RECHARGE";

    @Resource
    private MemberUserExtService memberUserExtService;

    @Resource
    private FinanceMemberSupportApi financeMemberSupportApi;

    @Resource
    private MemberBalanceTransferMapper memberBalanceTransferMapper;

    @Resource
    private MemberRefundFundLogService memberRefundFundLogService;

    @Resource
    private ObjectProvider<LegacyFundExitHook> legacyFundExit;

    @Resource
    private MemberRechargeFundService memberRechargeFundService;

    @Override
    public MemberRefundFundProfileResult profile(Long userId) {
        MemberUserExt ext = memberUserExtService.ensureExt(userId, "-1");
        FinanceTransferFeeRulesResult rules = financeMemberSupportApi.getTransferFeeRules();
        FinanceTransferFeeItemResult convert = FinanceTransferFeeSupport.mergeItem(
                rules == null ? null : rules.getRefundGoldToBalance());

        MemberRefundFundProfileResult result = new MemberRefundFundProfileResult();
        result.setBalance(ObjectUtil.defaultIfNull(ext.getRefundCredit(), BigDecimal.ZERO));
        result.setConversionRatio(ratioOf(convert));
        result.setConvertFeeMode(convert.getMode());
        result.setConvertFixedFee(convert.getFixedAmount());
        result.setExchangeRate(rules == null || rules.getRefundToBalanceRate() == null
                ? BigDecimal.ONE : rules.getRefundToBalanceRate());
        result.setExchangeScale(rules == null || rules.getRefundToBalanceScale() == null
                ? 2 : rules.getRefundToBalanceScale());
        result.setConvertMinAmount(convert.getMinAmount());
        result.setConvertMaxAmount(convert.getMaxAmount());
        FinanceTransferFeeItemResult recharge = FinanceTransferFeeSupport.mergeItem(
                rules == null ? null : rules.getRefundGoldToRecharge());
        result.setRechargeExchangeRate(rules == null || rules.getRefundToRechargeRate() == null
                ? BigDecimal.ONE : rules.getRefundToRechargeRate());
        result.setRechargeExchangeScale(rules == null || rules.getRefundToRechargeScale() == null
                ? 2 : rules.getRefundToRechargeScale());
        result.setRechargeConvertMinAmount(recharge.getMinAmount());
        result.setRechargeConvertMaxAmount(recharge.getMaxAmount());
        return result;
    }

    @Override
    public Page<MemberRefundFundRecordResult> clientRecords(Long userId, MemberRefundFundLogPageParam pageParam) {
        Page<MemberRefundFundLog> source = memberRefundFundLogService.clientPage(userId, pageParam);
        Page<MemberRefundFundRecordResult> result =
                new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(source.getRecords().stream().map(MemberRefundFundRecordResult::from).toList());
        return result;
    }

    /**
     * 退款金转余额：clientRequestId 幂等；按汇率截断到账额。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public String convertToBalance(Long userId, MemberRefundFundConvertParam param) {
        if (userId == null) {
            throw new CommonException("转出用户不能为空");
        }
        if (param == null || StrUtil.isBlank(param.getClientRequestId())) {
            throw new CommonException("clientRequestId不能为空");
        }
        if (param.getAmount() == null || param.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("转账金额必须大于0");
        }
        BigDecimal amount = param.getAmount().setScale(2, RoundingMode.HALF_UP);

        MemberBalanceTransfer existing = findIdempotentTransfer(param.getClientRequestId());
        if (existing != null) {
            return requireSameIdempotentRequest(existing, userId, amount, TRANSFER_TYPE_REFUND_FUND);
        }

        FinanceTransferFeeRulesResult feeRules = financeMemberSupportApi.getTransferFeeRules();
        FinanceTransferFeeItemResult feeRule = FinanceTransferFeeSupport.mergeItem(
                feeRules == null ? null : feeRules.getRefundGoldToBalance());
        validateTransferLimits(feeRule, amount);
        BigDecimal rate = feeRules == null || feeRules.getRefundToBalanceRate() == null
                ? BigDecimal.ONE : feeRules.getRefundToBalanceRate();
        int scale = feeRules == null || feeRules.getRefundToBalanceScale() == null
                ? 2 : feeRules.getRefundToBalanceScale();
        BigDecimal arrive = FinanceExchangeCalculator.targetAmount(amount, rate, scale);

        MemberUserExt ext = memberUserExtService.ensureExt(userId, "-1");
        existing = findIdempotentTransfer(param.getClientRequestId());
        if (existing != null) {
            return requireSameIdempotentRequest(existing, userId, amount, TRANSFER_TYPE_REFUND_FUND);
        }

        Long recordId = IdWorker.getId();
        String transferNo = "BT" + recordId;
        BigDecimal refundBefore = ObjectUtil.defaultIfNull(ext.getRefundCredit(), BigDecimal.ZERO);
        BigDecimal balanceBefore = ObjectUtil.defaultIfNull(ext.getBalance(), BigDecimal.ZERO);

        MemberBalanceTransfer record = new MemberBalanceTransfer();
        record.setId(recordId);
        record.setTenantId(StrUtil.blankToDefault(ext.getTenantId(), "-1"));
        record.setTransferNo(transferNo);
        record.setClientRequestId(param.getClientRequestId());
        record.setFromUserId(userId);
        record.setToUserId(userId);
        record.setAmount(amount);
        record.setServiceFee(BigDecimal.ZERO);
        record.setFeeMode("EXCHANGE");
        record.setExchangeRate(rate);
        record.setExchangeScale(scale);
        record.setArriveAmount(arrive);
        record.setTransferType(TRANSFER_TYPE_REFUND_FUND);
        record.setFromBeforeBalance(refundBefore);
        record.setFromAfterBalance(refundBefore.subtract(amount));
        record.setToBeforeBalance(balanceBefore);
        record.setToAfterBalance(balanceBefore.add(arrive));
        record.setStatus(STATUS_SUCCESS);
        record.setFinishTime(new Date());
        record.setRiskFlag("N");
        record.setRemark("退款金转余额");
        try {
            if (memberBalanceTransferMapper.insert(record) != 1) {
                throw new CommonException("转账记录保存失败");
            }
        } catch (DuplicateKeyException e) {
            existing = findIdempotentTransfer(param.getClientRequestId());
            if (existing != null) {
                return requireSameIdempotentRequest(existing, userId, amount, TRANSFER_TYPE_REFUND_FUND);
            }
            throw e;
        }

        memberUserExtService.debitRefundCredit(userId, amount,
                MemberRefundFundSceneEnum.CONVERT_OUT.getValue(),
                recordId, transferNo, param.getClientRequestId(), "退款金转余额");
        memberUserExtService.creditBalancePlain(userId, arrive,
                MemberBalanceSceneEnum.REFUND_FUND_CONVERT.getValue(),
                recordId, transferNo, "退款金转入");
        LegacyFundExitHook hook = legacyFundExit == null ? null : legacyFundExit.getIfAvailable();
        if (hook != null) {
            hook.enqueue(LegacyFundPayloads.exchange(userId, "TKJ", "BALANCE", amount, BigDecimal.ZERO, arrive,
                    refundBefore, balanceBefore, transferNo));
        }
        return String.valueOf(recordId);
    }

    /**
     * 退款金转本人充值金：按手续费配置的汇率截断到账额，clientRequestId 唯一键挡住重复提交和并发重入。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public String convertToRecharge(Long userId, MemberRefundFundConvertParam param) {
        if (userId == null) {
            throw new CommonException("转出用户不能为空");
        }
        if (param == null || StrUtil.isBlank(param.getClientRequestId())) {
            throw new CommonException("clientRequestId不能为空");
        }
        if (param.getAmount() == null || param.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("转账金额必须大于0");
        }
        BigDecimal amount = param.getAmount().setScale(2, RoundingMode.HALF_UP);
        MemberBalanceTransfer existing = findIdempotentTransfer(param.getClientRequestId());
        if (existing != null) {
            return requireSameIdempotentRequest(existing, userId, amount, TRANSFER_TYPE_REFUND_TO_RECHARGE);
        }
        FinanceTransferFeeRulesResult feeRules = financeMemberSupportApi.getTransferFeeRules();
        FinanceTransferFeeItemResult feeRule = FinanceTransferFeeSupport.mergeItem(
                feeRules == null ? null : feeRules.getRefundGoldToRecharge());
        validateTransferLimits(feeRule, amount);
        BigDecimal rate = feeRules == null || feeRules.getRefundToRechargeRate() == null
                ? BigDecimal.ONE : feeRules.getRefundToRechargeRate();
        int scale = feeRules == null || feeRules.getRefundToRechargeScale() == null
                ? 2 : feeRules.getRefundToRechargeScale();
        BigDecimal arrive = FinanceExchangeCalculator.targetAmount(amount, rate, scale);

        MemberUserExt ext = memberUserExtService.ensureExt(userId, "-1");
        existing = findIdempotentTransfer(param.getClientRequestId());
        if (existing != null) {
            return requireSameIdempotentRequest(existing, userId, amount, TRANSFER_TYPE_REFUND_TO_RECHARGE);
        }
        Long recordId = IdWorker.getId();
        String transferNo = "RT" + recordId;
        BigDecimal refundBefore = ObjectUtil.defaultIfNull(ext.getRefundCredit(), BigDecimal.ZERO);
        BigDecimal rechargeBefore = ObjectUtil.defaultIfNull(ext.getRechargeCredit(), BigDecimal.ZERO);
        MemberBalanceTransfer record = new MemberBalanceTransfer();
        record.setId(recordId);
        record.setTenantId(StrUtil.blankToDefault(ext.getTenantId(), "-1"));
        record.setTransferNo(transferNo);
        record.setClientRequestId(param.getClientRequestId());
        record.setFromUserId(userId);
        record.setToUserId(userId);
        record.setAmount(amount);
        record.setServiceFee(BigDecimal.ZERO);
        record.setFeeMode("EXCHANGE");
        record.setExchangeRate(rate);
        record.setExchangeScale(scale);
        record.setArriveAmount(arrive);
        record.setTransferType(TRANSFER_TYPE_REFUND_TO_RECHARGE);
        record.setFromBeforeBalance(refundBefore);
        record.setFromAfterBalance(refundBefore.subtract(amount));
        record.setToBeforeBalance(rechargeBefore);
        record.setToAfterBalance(rechargeBefore.add(arrive));
        record.setStatus(STATUS_SUCCESS);
        record.setFinishTime(new Date());
        record.setRiskFlag("N");
        record.setRemark("退款金转充值金");
        try {
            if (memberBalanceTransferMapper.insert(record) != 1) {
                throw new CommonException("转账记录保存失败");
            }
        } catch (DuplicateKeyException e) {
            existing = findIdempotentTransfer(param.getClientRequestId());
            if (existing != null) {
                return requireSameIdempotentRequest(existing, userId, amount, TRANSFER_TYPE_REFUND_TO_RECHARGE);
            }
            throw e;
        }
        memberUserExtService.debitRefundCredit(userId, amount,
                MemberRefundFundSceneEnum.CONVERT_RECHARGE.getValue(),
                recordId, transferNo, param.getClientRequestId(), "退款金转充值金");
        memberRechargeFundService.change(userId, MemberRechargeFundSceneEnum.REFUND_FUND_IN, arrive,
                param.getClientRequestId(), "退款金转入", recordId, transferNo);
        LegacyFundExitHook hook = legacyFundExit == null ? null : legacyFundExit.getIfAvailable();
        if (hook != null) {
            hook.enqueue(LegacyFundPayloads.exchange(userId, "TKJ", "CZJ", amount, BigDecimal.ZERO, arrive,
                    refundBefore, rechargeBefore, transferNo));
        }
        return String.valueOf(recordId);
    }

    private MemberBalanceTransfer findIdempotentTransfer(String clientRequestId) {
        if (StrUtil.isBlank(clientRequestId)) {
            return null;
        }
        return memberBalanceTransferMapper.selectOne(new LambdaQueryWrapper<MemberBalanceTransfer>()
                .eq(MemberBalanceTransfer::getClientRequestId, clientRequestId)
                .last("LIMIT 1"));
    }

    private String requireSameIdempotentRequest(
            MemberBalanceTransfer existing, Long userId, BigDecimal amount, String transferType) {
        if (!java.util.Objects.equals(existing.getFromUserId(), userId)
                || (transferType != null && !transferType.equals(existing.getTransferType()))) {
            throw new CommonException("幂等键已被其他转账请求使用");
        }
        if (existing.getAmount() == null || existing.getAmount().compareTo(amount) != 0) {
            throw new CommonException("重复请求参数不一致");
        }
        return existing.getId() == null ? null : String.valueOf(existing.getId());
    }

    private void validateTransferLimits(FinanceTransferFeeItemResult item, BigDecimal amount) {
        if (item.getMinAmount().compareTo(BigDecimal.ZERO) > 0
                && amount.compareTo(item.getMinAmount()) < 0) {
            throw new CommonException("转出金额不能低于最低转出金额 ¥{}",
                    item.getMinAmount().setScale(2, RoundingMode.HALF_UP));
        }
        if (item.getMaxAmount().compareTo(BigDecimal.ZERO) > 0
                && amount.compareTo(item.getMaxAmount()) > 0) {
            throw new CommonException("转出金额不能超过最多转出金额 ¥{}",
                    item.getMaxAmount().setScale(2, RoundingMode.HALF_UP));
        }
    }

    private static BigDecimal ratioOf(FinanceTransferFeeItemResult item) {
        if (!FinanceTransferFeeSupport.MODE_RATE.equals(item.getMode())) {
            return null;
        }
        return new BigDecimal("100").subtract(ObjectUtil.defaultIfNull(item.getRatePercent(), BigDecimal.ZERO));
    }
}
