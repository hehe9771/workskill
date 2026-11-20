/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import vip.ql.actionlog.api.param.ActionLogRecordParam;
import vip.ql.actionlog.modular.log.enums.ActionLogResultEnum;
import vip.ql.actionlog.modular.log.enums.ActionLogTypeEnum;
import vip.ql.actionlog.modular.log.service.ActionLogService;
import vip.ql.auth.core.util.StpLoginUserUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;
import vip.ql.finance.modular.bankcard.FinanceUserBankCardRules;
import vip.ql.finance.modular.bankcard.entity.FinanceUserBankCard;
import vip.ql.finance.modular.bankcard.mapper.FinanceUserBankCardMapper;
import vip.ql.finance.modular.cash.entity.FinanceUserCash;
import vip.ql.finance.modular.cash.enums.FinanceCashApplyStatusEnum;
import vip.ql.finance.modular.cash.enums.FinanceCashPayStatusEnum;
import vip.ql.finance.modular.cash.mapper.FinanceUserCashMapper;
import vip.ql.finance.modular.cash.param.FinanceUserCashAuditParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashBatchAuditParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashClientApplyParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashExportRow;
import vip.ql.finance.modular.cash.param.FinanceUserCashPageParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashPayFailParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashPayParam;
import vip.ql.finance.modular.cash.param.FinanceWithdrawRuleSaveParam;
import vip.ql.finance.modular.cash.result.FinanceUserCashSummaryResult;
import vip.ql.finance.modular.cash.result.FinanceUserCashTrialResult;
import vip.ql.finance.modular.cash.service.FinanceUserCashService;
import vip.ql.finance.modular.cash.support.CashAlipayOutBizNo;
import vip.ql.finance.modular.cash.support.FinanceBalanceWithdrawAmount;
import vip.ql.finance.modular.cash.support.FinanceCashAssetType;
import vip.ql.finance.modular.cash.support.FinanceCommissionWithdrawRules;
import vip.ql.finance.modular.cash.support.FinanceWithdrawFeeCalculator;
import vip.ql.finance.modular.cash.support.FinanceWithdrawMessages;
import vip.ql.finance.modular.cash.support.FinanceWithdrawRoleSupport;
import vip.ql.finance.modular.payeechange.service.FinancePayeeChangeService;
import vip.ql.finance.modular.risk.enums.FinanceRiskSourceTypeEnum;
import vip.ql.finance.modular.risk.service.FinanceRiskAlertService;
import vip.ql.finance.modular.rule.result.FinancePlatformWithdrawRulesResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.finance.modular.todo.enums.FinanceTodoSourceTypeEnum;
import vip.ql.finance.modular.todo.service.FinanceTodoService;
import vip.ql.finance.modular.roleaccount.enums.FinanceRoleFlowSceneEnum;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleAccountService;
import vip.ql.advertise.feign.AdvertiseCashFeign;
import vip.ql.ten.core.context.TenContextHolder;
import vip.ql.legacy.sync.fund.LegacyFundPayloads;
import vip.ql.legacy.sync.fund.persist.LegacyFundExitHook;
import vip.ql.member.api.MemberCheckoutApi;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.api.param.MemberClientUserExtParam;
import vip.ql.member.api.param.MemberWalletChangeParam;
import vip.ql.member.api.result.MemberBalanceLogView;
import vip.ql.member.api.result.MemberProfileSnapshot;
import vip.ql.member.api.result.MemberWalletSnapshot;
import vip.ql.member.modular.balance.mapper.MemberBalanceTransferMapper;
import vip.ql.member.modular.rechargefund.enums.MemberRechargeFundSceneEnum;
import vip.ql.member.modular.refundfund.enums.MemberRefundFundSceneEnum;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberClientUserExt;
import vip.ql.member.modular.user.enums.MemberBalanceSceneEnum;
import vip.ql.member.modular.user.mapper.MemberClientUserExtMapper;
import vip.ql.member.modular.user.enums.MemberIdentityTagEnum;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.pay.api.PayApi;
import vip.ql.pay.api.pojo.PayAliTransferParam;
import vip.ql.pay.api.pojo.PayAliTransferResult;
import vip.ql.shopconfig.core.enums.ShopConfigSettingKeyEnum;
import vip.ql.shopconfig.modular.setting.service.ShopConfigSettingService;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 财务用户提现服务实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class FinanceUserCashServiceImpl extends ServiceImpl<FinanceUserCashMapper, FinanceUserCash>
        implements FinanceUserCashService {

    private static final String WITHDRAW_RULES_KEY = "withdrawRules";
    private static final String ASSET_BALANCE = "BALANCE";
    private static final String ASSET_REFUND_CREDIT = "REFUND_CREDIT";
    private static final String ASSET_RECHARGE_CREDIT = "RECHARGE_CREDIT";
    private static final String ASSET_CASH_EARNINGS = "CASH_EARNINGS";
    private static final ZoneId DEFAULT_WITHDRAW_ZONE = ZoneId.of("Asia/Shanghai");
    private static final DateTimeFormatter WITHDRAW_TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    /** 无角色规则时的风控兜底阈值（与默认 autoAuditLimit 一致） */
    private static final BigDecimal DEFAULT_RISK_THRESHOLD = new BigDecimal("5000");
    private Clock clock = Clock.system(DEFAULT_WITHDRAW_ZONE);

    @Resource
    private ShopConfigSettingService shopConfigSettingService;

    @Resource
    private MemberWalletApi memberWalletApi;

    @Resource
    private ObjectProvider<LegacyFundExitHook> legacyFundExit;

    @Resource
    private MemberBalanceTransferMapper memberBalanceTransferMapper;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private MemberClientUserExtMapper memberClientUserExtMapper;

    @Resource
    private MemberProfileApi memberProfileApi;

    @Resource
    private FinanceUserBankCardMapper financeUserBankCardMapper;

    @Resource
    private FinancePayeeChangeService financePayeeChangeService;

    @Resource
    private MemberCheckoutApi memberCheckoutApi;

    @Resource
    private FinanceRoleAccountService financeRoleAccountService;

    @Resource
    private FinanceRiskAlertService financeRiskAlertService;

    @Resource
    private vip.ql.finance.modular.rule.service.FinanceRuleConfigService financeRuleConfigService;

    @Lazy
    @Resource
    private FinanceTodoService financeTodoService;

    @Resource
    private ActionLogService actionLogService;

    /** 现金收益先扣后提：部署于 ql-advertise-app，财务侧只负责传 tenant/userId/cashOrderId/debitAmount。 */
    @Resource
    private AdvertiseCashFeign advertiseCashFeign;

    /** 支付宝单笔转账走 ql-pay-app。 */
    @Resource
    private PayApi payApi;

    private static final Duration ALIPAY_LOCK_TTL = Duration.ofSeconds(120);

    private static final DefaultRedisScript<Long> ALIPAY_UNLOCK = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end",
            Long.class);

    private static final String FUND_HOLDING = "HOLDING";

    @Resource
    private ObjectProvider<StringRedisTemplate> stringRedisTemplateProvider;

    @Resource
    private ObjectProvider<PlatformTransactionManager> transactionManagerProvider;

    @Override
    public Page<FinanceUserCash> page(FinanceUserCashPageParam pageParam) {
        return queryPage(pageParam, null);
    }

    @Override
    public Page<FinanceUserCash> clientPage(Long userId, FinanceUserCashPageParam pageParam) {
        return queryPage(pageParam, userId);
    }

    @Override
    public Page<FinanceUserCash> pageForMember(Long userId, long current, long size, FinanceUserCashPageParam pageParam) {
        FinanceUserCashPageParam param = pageParam == null ? new FinanceUserCashPageParam() : pageParam;
        long pageCurrent = current < 1 ? 1 : current;
        long pageSize = size < 1 ? 10 : Math.min(size, 100);
        Page<FinanceUserCash> page = this.page(new Page<>(pageCurrent, pageSize), buildWrapper(param, userId));
        fillUserInfo(page.getRecords());
        return page;
    }

    /**
     * C 端提现申请。财务单先提交，再按提现单号冻或扣钱包；远程失败把单标成已拒绝，同一请求号可以再试。
     */
    @Override
    public FinanceUserCash clientApply(Long userId, FinanceUserCashClientApplyParam applyParam) {
        String clientRequestId = StrUtil.trim(applyParam.getClientRequestId());
        if (StrUtil.isBlank(clientRequestId)) {
            throw new CommonException("clientRequestId不能为空");
        }
        applyParam.setClientRequestId(clientRequestId);
        FinanceUserCash existing = findByClientRequestId(userId, clientRequestId);
        if (existing != null) {
            return continueApply(userId, existing, applyParam);
        }
        FinanceUserCash cash = new FinanceUserCash();
        cash.setUserId(userId);
        cash.setClientIp(applyParam.getClientIp());
        cash.setDeviceId(applyParam.getDeviceId());
        cash.setClientRequestId(clientRequestId);
        FinanceWithdrawRuleSaveParam.RuleItem rule;
        try {
            // 余额是否够扣由会员服务 freezeBalance 的行锁判断。这里再 FOR UPDATE
            // 会占着同一行等待 Feign 返回，会员服务也在等这把锁。
            PreparedWithdraw prepared = prepareWithdraw(userId, applyParam, false, false);
            BigDecimal money = prepared.money();
            boolean refundCredit = prepared.refundCredit();
            boolean rechargeCredit = prepared.rechargeCredit();
            boolean cashEarnings = prepared.cashEarnings();
            FinancePlatformWithdrawRulesResult platformRules = prepared.platformRules();
            ResolvedPayee payee = prepared.payee();
            MemberWalletSnapshot wallet = prepared.wallet();
            MemberProfileSnapshot profile = prepared.profile();
            rule = prepared.rule();
            FinanceWithdrawFeeCalculator.Result fee = prepared.fee();
            BigDecimal serviceFee = prepared.serviceFee();
            BigDecimal actualMoney = prepared.actualMoney();
            BigDecimal debitAmount = prepared.debitAmount();
            cash.setId(IdWorker.getId());
            cash.setCashNo("WD" + cash.getId());
            cash.setPayeeId(applyParam.getPayeeId());
            if (payee != null) {
                cash.setPayeeType(payee.type());
                cash.setPayeeAccountNo(payee.accountNo());
                cash.setPayeeAccountName(payee.accountName());
                cash.setPayeeBankName(payee.bankName());
            }
            cash.setRiskFlag("N");
            cash.setAssetType(rechargeCredit ? ASSET_RECHARGE_CREDIT
                    : refundCredit ? ASSET_REFUND_CREDIT
                    : cashEarnings ? ASSET_CASH_EARNINGS : ASSET_BALANCE);
            cash.setMoney(money);
            cash.setServiceFee(serviceFee);
            cash.setActualMoney(actualMoney);
            cash.setDebitAmount(debitAmount);
            if (fee != null) {
                cash.setFeeMode(fee.feeMode());
                cash.setFeeRate(fee.feeRate());
            }
            boolean remoteHold = usesRemoteHold(cash);
            cash.setFundHold(remoteHold ? FUND_HOLDING : "DEBITED");
            cash.setApplyStatus(resolveApplyStatus(money, rule, platformRules));
            cash.setPayStatus(FinanceCashPayStatusEnum.WAIT.getValue());
            cash.setPayAttempt(1);
            cash.setIdentityTag(wallet.getIdentityTag());
            cash.setRegionProvince(profile == null ? null : profile.getProvince());
            cash.setRegionCity(profile == null ? null : profile.getCity());
            try {
                if (!remoteHold) {
                    commitNow(() -> {
                        this.save(cash);
                        debitMemberBalance(cash, debitAmount, "提现申请扣减", "余额不足，当前余额为：{}");
                    });
                } else {
                    commitNow(() -> this.save(cash));
                }
            } catch (DuplicateKeyException e) {
                FinanceUserCash raced = findByClientRequestId(userId, clientRequestId);
                if (raced != null) {
                    return continueApply(userId, raced, applyParam);
                }
                throw e;
            }
            if (remoteHold) {
                try {
                    holdWithdrawAssets(cash);
                    commitNow(() -> this.updateById(cash));
                } catch (RuntimeException ex) {
                    cash.setApplyStatus(FinanceCashApplyStatusEnum.REJECTED.getValue());
                    cash.setFundHold(FUND_HOLDING);
                    commitNow(() -> this.updateById(cash));
                    throw ex;
                }
            }
            maybeTriggerWithdrawRisk(cash, rule, "申请", true);
            logCash(cash, ActionLogTypeEnum.WITHDRAW_APPLY.getValue(),
                    ActionLogResultEnum.SUCCESS.getValue(), "申请提现，单号 " + cash.getCashNo(), null, null);
            syncWithdrawApply(cash, prepared.available(), prepared.payee());
        } catch (CommonException e) {
            // 业务拒绝也记失败日志，方便客服核对
            logCash(cash, ActionLogTypeEnum.WITHDRAW_APPLY.getValue(),
                    ActionLogResultEnum.FAIL.getValue(), "申请提现失败", null, null);
            throw e;
        }
        return cash;
    }

    @Override
    public FinanceUserCashTrialResult trial(Long userId, FinanceUserCashClientApplyParam applyParam) {
        PreparedWithdraw prepared = prepareWithdraw(userId, applyParam, false, true);
        FinanceUserCashTrialResult result = new FinanceUserCashTrialResult();
        result.setRequestNo(IdWorker.getIdStr());
        result.setServiceFee(prepared.serviceFee());
        result.setActualMoney(prepared.actualMoney());
        result.setDebitAmount(prepared.debitAmount());
        if (prepared.fee() != null) {
            result.setFeeMode(prepared.fee().feeMode());
            result.setFeeRate(prepared.fee().feeRate());
        }
        result.setAvailable(prepared.available());
        return result;
    }

    private PreparedWithdraw prepareWithdraw(Long userId, FinanceUserCashClientApplyParam applyParam,
                                             boolean lockBalance, boolean quoteOnly) {
        BigDecimal money = applyParam.getMoney();
        boolean refundCredit = isRefundCreditAsset(applyParam.getAssetType());
        boolean rechargeCredit = isRechargeCreditAsset(applyParam.getAssetType());
        boolean cashEarnings = isCashEarningsAsset(applyParam.getAssetType());
        if (rechargeCredit) {
            assertRechargeCreditWithdrawEnabled();
        } else {
            assertBalanceWithdrawEnabled();
        }
        memberCheckoutApi.assertCanWithdraw(userId);
        FinancePlatformWithdrawRulesResult platformRules = financeRuleConfigService.getPlatformWithdrawRules();
        assertWithdrawEnabled(platformRules);
        ZonedDateTime now = ZonedDateTime.now(clock.withZone(withdrawZone(platformRules)));
        ResolvedPayee payee = resolvePayee(userId, applyParam.getPayeeId(), platformRules);
        if (refundCredit && (payee == null || !"alipay".equalsIgnoreCase(payee.type()))) {
            throw new CommonException("退款金仅支持支付宝提现");
        }
        assertWithdrawSchedule(platformRules, now);
        assertAmountMultiple(money, platformRules);
        assertGlobalMinAmount(money, platformRules);
        if (!refundCredit && !rechargeCredit && !cashEarnings) {
            FinanceBalanceWithdrawAmount.assertAmount(money, platformRules);
            assertUserDailyAmount(userId, money,
                    platformRules == null ? null : platformRules.getBalanceUserDailyMax(), ASSET_BALANCE, now);
        }
        assertPlatformDailyTotalCap(money, platformRules, now);
        MemberWalletSnapshot wallet = memberWalletApi.getSnapshot(userId);
        MemberProfileSnapshot profile = memberProfileApi.getSnapshot(userId);
        if (wallet == null) {
            throw new CommonException("用户余额账户不存在，无法申请提现");
        }
        FinanceWithdrawRuleSaveParam.RuleItem rule =
                ObjectUtil.defaultIfNull(findRule(wallet.getIdentityTag()), defaultMemberWithdrawRule());
        if (!FinanceWithdrawRoleSupport.allowed(rule)) {
            throw new CommonException("当前身份暂不可提现");
        }
        boolean levelOn = platformRules == null || !Boolean.FALSE.equals(platformRules.getLevelLimitEnabled());
        BigDecimal available;
        if (refundCredit) {
            available = ObjectUtil.defaultIfNull(wallet.getRefundCredit(), BigDecimal.ZERO);
        } else if (rechargeCredit) {
            available = ObjectUtil.defaultIfNull(wallet.getRechargeCredit(), BigDecimal.ZERO);
        } else if (cashEarnings) {
            // 现金收益不在 finance_user_currency_account；是否够扣完全交给 Feign debit 判断，
            // 这里不预先校验余额，debit 失败即视为余额不足并让整笔 clientApply 回滚。
            available = null;
        } else {
            available = lockBalance ? baseMapper.selectMemberBalanceForUpdate(userId) : wallet.getBalance();
            if (available == null) {
                throw new CommonException("用户余额账户不存在，无法申请提现");
            }
        }
        if (levelOn && !refundCredit && !rechargeCredit && !cashEarnings) {
            BigDecimal minAmount = ObjectUtil.defaultIfNull(rule.getMinAmount(), BigDecimal.valueOf(100));
            if (money.compareTo(minAmount) < 0) {
                throw new CommonException("提现金额不能低于最低限额：{}", minAmount);
            }
        }
        List<FinanceUserCash> effectiveRecords = selectEffectiveWithdrawRecords(userId, rule, now);
        if (levelOn) {
            assertWithdrawMatrixLimits(money, rule, effectiveRecords, now);
            assertWithdrawFrequency(rule, effectiveRecords, now);
        }
        assertAlipayLimits(money, payee, platformRules, now);
        assertIpLimit(applyParam.getClientIp(), platformRules, now);
        assertPayeeSuccessLimit(payee, platformRules, now, quoteOnly);
        if (!quoteOnly) {
            assertSuccessWithdrawCooldown(userId, payee == null ? null : payee.type(),
                    payee == null ? null : payee.accountNo());
        }
        BigDecimal serviceFee;
        BigDecimal actualMoney;
        BigDecimal debitAmount;
        FinanceWithdrawFeeCalculator.Result fee = null;
        if (rechargeCredit) {
            serviceFee = BigDecimal.ZERO;
            actualMoney = money;
            debitAmount = money;
        } else {
            String feeMode = platformRules == null
                    ? FinancePlatformWithdrawRulesResult.FEE_INCLUDED : platformRules.getFeeMode();
            BigDecimal rate = refundCredit
                    ? (platformRules == null ? BigDecimal.ZERO : platformRules.getRefundServiceRate())
                    : cashEarnings
                    ? (platformRules == null ? BigDecimal.ZERO
                            : ObjectUtil.defaultIfNull(platformRules.getCashEarningsRate(), BigDecimal.ZERO))
                    : balanceServiceRate(rule, payee, platformRules);
            fee = FinanceWithdrawFeeCalculator.calculate(money, rate, feeMode);
            serviceFee = fee.serviceFee();
            actualMoney = fee.actualMoney();
            debitAmount = fee.debitAmount();
        }
        if (refundCredit && available.compareTo(debitAmount) < 0) {
            throw new CommonException("退款金不足");
        }
        if (rechargeCredit && available.compareTo(debitAmount) < 0) {
            throw new CommonException("充值金不足");
        }
        if (!refundCredit && !rechargeCredit && !cashEarnings && available.compareTo(debitAmount) < 0) {
            throw new CommonException("余额不足，当前余额为：{}", available);
        }
        return new PreparedWithdraw(money, refundCredit, rechargeCredit, cashEarnings, platformRules, payee, wallet,
                profile, rule, fee, serviceFee, actualMoney, debitAmount, available);
    }

    private FinanceUserCash continueApply(Long userId, FinanceUserCash existing,
                                          FinanceUserCashClientApplyParam applyParam) {
        matchIdempotentRequest(existing, applyParam);
        if (!FUND_HOLDING.equals(existing.getFundHold())) {
            return existing;
        }
        PreparedWithdraw prepared = prepareWithdraw(userId, applyParam, false, false);
        holdWithdrawAssets(existing);
        existing.setApplyStatus(resolveApplyStatus(prepared.money(), prepared.rule(), prepared.platformRules()));
        commitNow(() -> this.updateById(existing));
        maybeTriggerWithdrawRisk(existing, prepared.rule(), "申请", true);
        logCash(existing, ActionLogTypeEnum.WITHDRAW_APPLY.getValue(),
                ActionLogResultEnum.SUCCESS.getValue(), "申请提现，单号 " + existing.getCashNo(), null, null);
        syncWithdrawApply(existing, prepared.available(), prepared.payee());
        return existing;
    }

    private boolean usesRemoteHold(FinanceUserCash cash) {
        return cash.getRoleId() == null
                || isRefundCreditAsset(cash.getAssetType())
                || isRechargeCreditAsset(cash.getAssetType())
                || isCashEarningsAsset(cash.getAssetType());
    }

    private void holdWithdrawAssets(FinanceUserCash cash) {
        BigDecimal debitAmount = cash.getDebitAmount() == null ? cash.getMoney() : cash.getDebitAmount();
        boolean refundCredit = isRefundCreditAsset(cash.getAssetType());
        boolean rechargeCredit = isRechargeCreditAsset(cash.getAssetType());
        boolean cashEarnings = isCashEarningsAsset(cash.getAssetType());
        boolean freezeHold = (refundCredit || (!rechargeCredit && !cashEarnings)) && cash.getRoleId() == null;
        if (freezeHold) {
            MemberWalletChangeParam hold = new MemberWalletChangeParam();
            hold.setUserId(cash.getUserId());
            hold.setAmount(debitAmount);
            hold.setOrderId(cash.getId());
            hold.setOrderNo(cash.getCashNo());
            hold.setBizId(String.valueOf(cash.getId()));
            if (refundCredit) {
                hold.setScene(MemberRefundFundSceneEnum.WITHDRAW.getValue());
                hold.setRemark("退款金提现冻结");
                memberWalletApi.freezeRefundCredit(hold);
            } else {
                hold.setScene(MemberBalanceSceneEnum.WITHDRAW.getValue());
                hold.setRemark("提现申请冻结");
                memberWalletApi.freezeBalance(hold);
            }
            cash.setFundHold("FROZEN");
            return;
        }
        if (rechargeCredit) {
            MemberWalletChangeParam debit = new MemberWalletChangeParam();
            debit.setUserId(cash.getUserId());
            debit.setAmount(cash.getMoney());
            debit.setScene(MemberRechargeFundSceneEnum.WITHDRAW.getValue());
            debit.setOrderId(cash.getId());
            debit.setOrderNo(cash.getCashNo());
            debit.setBizId(String.valueOf(cash.getId()));
            debit.setRemark("充值金提现");
            memberWalletApi.debitRechargeCredit(debit);
        } else if (cashEarnings) {
            advertiseCashFeign.debit(currentAdvertiseTenant(), cash.getUserId(), cash.getId(), debitAmount);
        } else if (refundCredit) {
            MemberWalletChangeParam debit = new MemberWalletChangeParam();
            debit.setUserId(cash.getUserId());
            debit.setAmount(debitAmount);
            debit.setScene(MemberRefundFundSceneEnum.WITHDRAW.getValue());
            debit.setOrderId(cash.getId());
            debit.setOrderNo(cash.getCashNo());
            debit.setBizId(String.valueOf(cash.getId()));
            debit.setRemark("退款金提现");
            memberWalletApi.debitRefundCredit(debit);
        }
        cash.setFundHold("DEBITED");
    }

    private void commitNow(Runnable action) {
        PlatformTransactionManager manager = transactionManagerProvider == null
                ? null : transactionManagerProvider.getIfAvailable();
        if (manager == null) {
            action.run();
            return;
        }
        TransactionTemplate template = new TransactionTemplate(manager);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        template.executeWithoutResult(status -> action.run());
    }

    private FinanceUserCash findByClientRequestId(Long userId, String clientRequestId) {
        if (StrUtil.isBlank(clientRequestId)) {
            return null;
        }
        return baseMapper.selectOne(new LambdaQueryWrapper<FinanceUserCash>()
                .eq(FinanceUserCash::getUserId, userId)
                .eq(FinanceUserCash::getClientRequestId, clientRequestId));
    }

    private FinanceUserCash matchIdempotentRequest(FinanceUserCash existing,
                                                   FinanceUserCashClientApplyParam applyParam) {
        boolean sameMoney = existing.getMoney() != null && applyParam.getMoney() != null
                && existing.getMoney().compareTo(applyParam.getMoney()) == 0;
        boolean sameAsset = normalizeAssetType(existing.getAssetType())
                .equals(normalizeAssetType(applyParam.getAssetType()));
        boolean samePayee = Objects.equals(existing.getPayeeId(), applyParam.getPayeeId());
        if (!sameMoney || !sameAsset || !samePayee) {
            throw new CommonException("重复请求参数不一致");
        }
        return existing;
    }

    private String normalizeAssetType(String assetType) {
        return StrUtil.isBlank(assetType) ? ASSET_BALANCE : assetType.trim().toUpperCase();
    }

    private record PreparedWithdraw(BigDecimal money, boolean refundCredit, boolean rechargeCredit,
                                    boolean cashEarnings,
                                    FinancePlatformWithdrawRulesResult platformRules, ResolvedPayee payee,
                                    MemberWalletSnapshot wallet, MemberProfileSnapshot profile,
                                    FinanceWithdrawRuleSaveParam.RuleItem rule,
                                    FinanceWithdrawFeeCalculator.Result fee, BigDecimal serviceFee,
                                    BigDecimal actualMoney, BigDecimal debitAmount, BigDecimal available) {
    }

    /**
     * 审核通过：待审状态才允许过，重复点会提示刷新。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void auditPass(String auditUserId, FinanceUserCashAuditParam auditParam) {
        doAuditPass(auditUserId, auditParam.getId(), auditParam.getAuditRemark());
    }

    /**
     * 审核拒绝：仅待审可拒，乐观锁失败说明别人先处理了。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void auditReject(String auditUserId, FinanceUserCashAuditParam auditParam) {
        FinanceUserCash cash = requireCashEntity(auditParam.getId());
        if (!FinanceCashApplyStatusEnum.PENDING.getValue().equals(cash.getApplyStatus())) {
            throw new CommonException("该提现申请已审核，无法重复操作");
        }
        // CAS 把 PENDING 改成拒绝，抢不到就当并发冲突
        int transitioned = baseMapper.rejectPending(cash.getId(), auditUserId, auditParam.getAuditRemark());
        if (transitioned != 1) {
            throw new CommonException("该提现申请已被其他操作处理，请刷新后重试");
        }
        refundWithdrawAsset(cash, auditParam.getAuditRemark(), "WITHDRAW_REJECT");
        logCash(cash, ActionLogTypeEnum.WITHDRAW_REJECT.getValue(),
                ActionLogResultEnum.SUCCESS.getValue(), "提现审核拒绝，单号 " + cash.getCashNo(),
                auditUserId, currentOperatorName());
        syncWithdrawFail(cash, 2, auditParam.getAuditRemark());
    }

    /**
     * 取消待审提现：状态抢占成功后把已扣资产退回去。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void cancel(String auditUserId, FinanceUserCashAuditParam auditParam) {
        FinanceUserCash cash = requireCashEntity(auditParam.getId());
        if (!FinanceCashApplyStatusEnum.PENDING.getValue().equals(cash.getApplyStatus())) {
            throw new CommonException("仅待审核的提现申请可取消");
        }
        int transitioned = baseMapper.cancelPending(cash.getId(), auditUserId, auditParam.getAuditRemark());
        if (transitioned != 1) {
            throw new CommonException("该提现申请已被其他操作处理，请刷新后重试");
        }
        refundWithdrawAsset(cash, auditParam.getAuditRemark(), "WITHDRAW_CANCEL");
        logCash(cash, ActionLogTypeEnum.WITHDRAW_CANCEL.getValue(),
                ActionLogResultEnum.SUCCESS.getValue(), "取消提现，单号 " + cash.getCashNo(),
                auditUserId, currentOperatorName());
        syncWithdrawFail(cash, 2, auditParam.getAuditRemark());
    }

    /** 批量取消待审提现，单条失败整批回滚。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void batchCancel(String auditUserId, FinanceUserCashBatchAuditParam batchParam) {
        for (Long id : batchParam.getIds()) {
            FinanceUserCashAuditParam param = new FinanceUserCashAuditParam();
            param.setId(id);
            param.setAuditRemark(batchParam.getAuditRemark());
            cancel(auditUserId, param);
        }
    }

    /** 批量审核通过，逐条走 doAuditPass 的状态抢占。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void batchAuditPass(String auditUserId, FinanceUserCashBatchAuditParam batchParam) {
        for (Long id : batchParam.getIds()) {
            doAuditPass(auditUserId, id, batchParam.getAuditRemark());
        }
    }

    /** 批量审核拒绝，逐条退资产。 */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void batchAuditReject(String auditUserId, FinanceUserCashBatchAuditParam batchParam) {
        for (Long id : batchParam.getIds()) {
            FinanceUserCashAuditParam param = new FinanceUserCashAuditParam();
            param.setId(id);
            param.setAuditRemark(batchParam.getAuditRemark());
            auditReject(auditUserId, param);
        }
    }

    /**
     * 发起打款：按 WAIT/FAILED/PROCESSING 抢占状态，失败重试会再扣一次资产。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void pay(FinanceUserCashPayParam payParam) {
        FinanceUserCash cash = requireCashEntity(payParam.getId());
        if (!FinanceCashApplyStatusEnum.APPROVED.getValue().equals(cash.getApplyStatus())) {
            throw new CommonException("仅已审核通过的提现可发起打款");
        }
        String payStatus = cash.getPayStatus();
        boolean readyToTransfer = false;
        if (FinanceCashPayStatusEnum.FAILED.getValue().equals(payStatus)) {
            // 打款失败重试：PROCESSING 抢占成功才重新扣款
            int transitioned = baseMapper.transitionToPayProcessing(cash.getId(), payStatus,
                    payParam.getPayChannel(), payParam.getPayChannelNo(), payParam.getServiceFeeFlowNo(), true);
            if (transitioned != 1) {
                FinanceUserCash current = requireCashEntity(cash.getId());
                if (FinanceCashPayStatusEnum.PROCESSING.getValue().equals(current.getPayStatus())
                        || FinanceCashPayStatusEnum.COMPLETED.getValue().equals(current.getPayStatus())) {
                    return;
                }
                throw new CommonException("当前打款状态不可发起打款");
            }
            reDebitForRetry(requireCashEntity(cash.getId()));
            readyToTransfer = true;
        } else if (FinanceCashPayStatusEnum.WAIT.getValue().equals(payStatus)) {
            // 首次打款：申请时已扣过钱，这里只切 PROCESSING
            int transitioned = baseMapper.transitionToPayProcessing(cash.getId(), payStatus,
                    payParam.getPayChannel(), payParam.getPayChannelNo(), payParam.getServiceFeeFlowNo(), false);
            if (transitioned == 1) {
                readyToTransfer = true;
            } else {
                FinanceUserCash current = requireCashEntity(cash.getId());
                if (FinanceCashPayStatusEnum.PROCESSING.getValue().equals(current.getPayStatus())
                        || FinanceCashPayStatusEnum.COMPLETED.getValue().equals(current.getPayStatus())) {
                    return;
                }
                throw new CommonException("当前打款状态不可发起打款");
            }
        } else if (FinanceCashPayStatusEnum.PROCESSING.getValue().equals(payStatus)) {
            // 已在打款中只补渠道信息；支付宝在这一步真正转账
            int updated = baseMapper.updateProcessingPayInfo(cash.getId(), payParam.getPayChannel(),
                    payParam.getPayChannelNo(), payParam.getServiceFeeFlowNo());
            if (updated == 1) {
                readyToTransfer = true;
            } else {
                FinanceUserCash current = requireCashEntity(cash.getId());
                if (FinanceCashPayStatusEnum.COMPLETED.getValue().equals(current.getPayStatus())) {
                    return;
                }
                throw new CommonException("当前打款状态不可发起打款");
            }
        } else {
            throw new CommonException("当前打款状态不可发起打款");
        }
        if (readyToTransfer) {
            payoutAlipayIfNeeded(requireCashEntity(cash.getId()));
        }
    }

    /** 收款方式是支付宝时才调单笔转账，银行卡和微信仍走人工确认。 */
    private void payoutAlipayIfNeeded(FinanceUserCash cash) {
        if (!isAlipayPayee(cash)) {
            return;
        }
        String token = lockAlipayPayout(cash.getId());
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    transferAlipay(cash, token);
                }

                @Override
                public void afterCompletion(int status) {
                    if (status != TransactionSynchronization.STATUS_COMMITTED) {
                        unlockAlipayPayout(cash.getId(), token);
                    }
                }
            });
            return;
        }
        transferAlipay(cash, token);
    }

    /**
     * 审核通过自动转账，或后台点打款。事务提交后才调支付宝，避免回滚时外部转账已经发生。
     */
    private void transferAlipay(FinanceUserCash cash, String token) {
        try {
            payoutAlipay(cash);
        } finally {
            unlockAlipayPayout(cash.getId(), token);
        }
    }

    private void payoutAlipay(FinanceUserCash cash) {
        if (StrUtil.hasBlank(cash.getPayeeAccountNo(), cash.getPayeeAccountName())) {
            throw new CommonException("支付宝账号或姓名不能为空");
        }
        if (payApi == null) {
            throw new CommonException("支付宝打款通道未就绪");
        }
        String outBizNo = ensureAlipayOutBizNo(cash);
        PayAliTransferResult existing = payApi.alipayTransferQuery(outBizNo);
        if (existing != null && "SUCCESS".equalsIgnoreCase(existing.getStatus())) {
            markAlipaySuccess(cash.getId(), existing, outBizNo);
            return;
        }
        if (existing != null && !"FAIL".equalsIgnoreCase(existing.getStatus())) {
            return;
        }
        PayAliTransferParam transfer = new PayAliTransferParam();
        transfer.setOutBizNo(outBizNo);
        transfer.setTransAmount(transferAmount(cash).setScale(2, RoundingMode.HALF_UP).toPlainString());
        transfer.setPayeeAccount(StrUtil.trim(cash.getPayeeAccountNo()));
        transfer.setPayeeName(StrUtil.trim(cash.getPayeeAccountName()));
        transfer.setOrderTitle("提现");
        transfer.setRemark("审核通过，平台转账到支付宝账户");
        PayAliTransferResult result = payApi.alipayTransfer(transfer);
        markAlipaySuccess(cash.getId(), result, outBizNo);
    }

    private String lockAlipayPayout(Long cashId) {
        StringRedisTemplate redis = alipayRedis();
        if (redis == null) {
            return null;
        }
        String token = UUID.randomUUID().toString();
        Boolean locked = redis.opsForValue().setIfAbsent(alipayLockKey(cashId), token, ALIPAY_LOCK_TTL);
        if (!Boolean.TRUE.equals(locked)) {
            throw new CommonException("请勿重复提交！");
        }
        return token;
    }

    private void unlockAlipayPayout(Long cashId, String token) {
        if (token == null) {
            return;
        }
        StringRedisTemplate redis = alipayRedis();
        if (redis == null) {
            return;
        }
        redis.execute(ALIPAY_UNLOCK, List.of(alipayLockKey(cashId)), token);
    }

    private StringRedisTemplate alipayRedis() {
        return stringRedisTemplateProvider == null ? null : stringRedisTemplateProvider.getIfAvailable();
    }

    private static String alipayLockKey(Long cashId) {
        return "ali_pay_user_cash:" + cashId;
    }

    private String ensureAlipayOutBizNo(FinanceUserCash cash) {
        if (StrUtil.isNotBlank(cash.getAlipayOutBizNo())) {
            return cash.getAlipayOutBizNo();
        }
        int attempt = ObjectUtil.defaultIfNull(cash.getPayAttempt(), 1);
        String outBizNo = CashAlipayOutBizNo.of(cash.getId(), attempt);
        // 审核事务已经更新了同一行。再开新事务写商户单号会互相等待，直到数据库读超时。
        // 单号由提现单和尝试次数决定，回滚后重试仍是同一个号。
        bindOutBizNo(cash.getId(), outBizNo);
        cash.setAlipayOutBizNo(outBizNo);
        return outBizNo;
    }

    private void bindOutBizNo(Long cashId, String outBizNo) {
        if (baseMapper.bindAlipayOutBizNo(cashId, outBizNo) != 1) {
            throw new CommonException("支付宝转账单号保存失败");
        }
    }

    private void markAlipaySuccess(Long cashId, PayAliTransferResult result, String outBizNo) {
        String channelNo = outBizNo;
        if (result != null) {
            channelNo = StrUtil.blankToDefault(result.getPayFundOrderId(),
                    StrUtil.blankToDefault(result.getOrderId(), channelNo));
        }
        FinanceUserCashPayParam success = new FinanceUserCashPayParam();
        success.setId(cashId);
        success.setPayChannel("ALIPAY");
        success.setPayChannelNo(channelNo);
        markPaySuccess(success);
    }

    private BigDecimal transferAmount(FinanceUserCash cash) {
        BigDecimal amount = cash.getActualMoney();
        if (amount == null) {
            BigDecimal fee = ObjectUtil.defaultIfNull(cash.getServiceFee(), BigDecimal.ZERO);
            amount = ObjectUtil.defaultIfNull(cash.getMoney(), BigDecimal.ZERO).subtract(fee);
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("支付宝打款金额必须大于0");
        }
        return amount;
    }

    private boolean isAlipayPayee(FinanceUserCash cash) {
        return cash != null && "alipay".equalsIgnoreCase(StrUtil.trim(cash.getPayeeType()));
    }

    /** aliCashType：1 手动打款，2 审核通过自动转账。缺省按自动。 */
    private boolean isAlipayAuto(FinanceUserCash cash) {
        if (!isAlipayPayee(cash)) {
            return false;
        }
        FinancePlatformWithdrawRulesResult rules = financeRuleConfigService.getPlatformWithdrawRules();
        Integer type = rules == null ? 2 : ObjectUtil.defaultIfNull(rules.getAliCashType(), 2);
        return Integer.valueOf(2).equals(type);
    }

    /** 打款失败后退过钱，重试时按资产类型再扣一次。 */
    private void reDebitForRetry(FinanceUserCash cash) {
        BigDecimal money = withdrawDebitAmount(cash);
        if (frozenHold(cash)) {
            MemberWalletChangeParam hold = withdrawWalletChange(cash, money, payAttemptBusinessId(cash),
                    isRefundCreditAsset(cash.getAssetType())
                            ? MemberRefundFundSceneEnum.WITHDRAW.getValue()
                            : MemberBalanceSceneEnum.WITHDRAW.getValue(),
                    "打款失败后重试冻结");
            if (isRefundCreditAsset(cash.getAssetType())) {
                memberWalletApi.freezeRefundCredit(hold);
            } else {
                memberWalletApi.freezeBalance(hold);
            }
        } else if (isRechargeCreditAsset(cash.getAssetType())) {
            MemberWalletChangeParam debit = new MemberWalletChangeParam();
            debit.setUserId(cash.getUserId());
            debit.setAmount(money);
            debit.setScene(MemberRechargeFundSceneEnum.WITHDRAW.getValue());
            debit.setOrderId(cash.getId());
            debit.setOrderNo(cash.getCashNo());
            debit.setBizId(payAttemptBusinessId(cash));
            debit.setRemark("打款失败后重试扣款");
            memberWalletApi.debitRechargeCredit(debit);
        } else if (isRefundCreditAsset(cash.getAssetType())) {
            MemberWalletChangeParam debit = new MemberWalletChangeParam();
            debit.setUserId(cash.getUserId());
            debit.setAmount(money);
            debit.setScene(MemberRefundFundSceneEnum.WITHDRAW.getValue());
            debit.setOrderId(cash.getId());
            debit.setOrderNo(cash.getCashNo());
            debit.setBizId(payAttemptBusinessId(cash));
            debit.setRemark("打款失败后重试扣款");
            memberWalletApi.debitRefundCredit(debit);
        } else if (isCashEarningsAsset(cash.getAssetType())) {
            // CASH_DEBIT:{id} 是固定单号，debit 对同一笔只扣一次；此处仅为保证重试路径不会
            // 误扣会员余额——现金收益提现重试打款前的再次扣减不在本任务范围内。
            advertiseCashFeign.debit(currentAdvertiseTenant(), cash.getUserId(), cash.getId(), money);
        } else if (cash.getRoleId() == null) {
            debitMemberBalance(cash, money, "打款失败后重试扣款",
                    "用户余额不足，无法重新发起打款，当前余额为：{}");
        } else {
            financeRoleAccountService.debit(cash.getRoleId(), money, FinanceRoleFlowSceneEnum.WITHDRAW.getValue(),
                    "WITHDRAW_PAY_RETRY", payAttemptBusinessId(cash), "打款失败后重试扣款");
        }
    }

    /**
     * 标记打款成功：WAIT/PROCESSING 才能完成，已完成幂等返回。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void markPaySuccess(FinanceUserCashPayParam payParam) {
        FinanceUserCash cash = requireCashEntity(payParam.getId());
        if (!FinanceCashApplyStatusEnum.APPROVED.getValue().equals(cash.getApplyStatus())) {
            throw new CommonException("仅已审核通过的提现可标记打款成功");
        }
        if (FinanceCashPayStatusEnum.COMPLETED.getValue().equals(cash.getPayStatus())) {
            return;
        }
        if (!FinanceCashPayStatusEnum.PROCESSING.getValue().equals(cash.getPayStatus())
                && !FinanceCashPayStatusEnum.WAIT.getValue().equals(cash.getPayStatus())) {
            throw new CommonException("当前打款状态不可标记成功");
        }
        int transitioned = baseMapper.completePay(cash.getId(), payParam.getPayChannel(),
                payParam.getPayChannelNo(), payParam.getServiceFeeFlowNo());
        if (transitioned != 1) {
            // 并发下别人先完成了，当成功处理
            FinanceUserCash current = requireCashEntity(cash.getId());
            if (FinanceCashPayStatusEnum.COMPLETED.getValue().equals(current.getPayStatus())) {
                return;
            }
            throw new CommonException("当前打款状态不可标记成功");
        }
        if (frozenHold(cash)) {
            Integer payAttempt = cash.getPayAttempt();
            String bizId = (payAttempt != null && payAttempt > 1)
                    ? payAttemptBusinessId(cash) : String.valueOf(cash.getId());
            MemberWalletChangeParam confirm = withdrawWalletChange(cash, withdrawDebitAmount(cash),
                    bizId,
                    "WITHDRAW_CONFIRM",
                    "提现打款成功确认冻结");
            if (isRefundCreditAsset(cash.getAssetType())) {
                memberWalletApi.confirmFrozenRefundCredit(confirm);
            } else {
                memberWalletApi.confirmFrozenBalance(confirm);
            }
        }
        financeTodoService.resolveBySource(FinanceTodoSourceTypeEnum.CASH_PAY_FAIL.getValue(), cash.getId());
        String[] operator = currentOperator();
        logCash(cash, ActionLogTypeEnum.WITHDRAW_PAY_SUCCESS.getValue(),
                ActionLogResultEnum.SUCCESS.getValue(), "提现打款成功，单号 " + cash.getCashNo(),
                operator[0], operator[1]);
        syncWithdrawSuccess(cash, payParam.getPayChannelNo());
    }

    /**
     * 标记打款失败：切 FAILED 后退回已扣资产，并推打款失败待办。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void markPayFail(FinanceUserCashPayFailParam failParam) {
        FinanceUserCash cash = requireCashEntity(failParam.getId());
        if (!FinanceCashApplyStatusEnum.APPROVED.getValue().equals(cash.getApplyStatus())) {
            throw new CommonException("仅已审核通过的提现可标记打款失败");
        }
        if (FinanceCashPayStatusEnum.FAILED.getValue().equals(cash.getPayStatus())) {
            return;
        }
        if (!FinanceCashPayStatusEnum.PROCESSING.getValue().equals(cash.getPayStatus())
                && !FinanceCashPayStatusEnum.WAIT.getValue().equals(cash.getPayStatus())) {
            throw new CommonException("当前打款状态不可标记失败");
        }
        String failReason = StrUtil.maxLength(StrUtil.blankToDefault(failParam.getPayFailReason(), "打款失败"), 256);
        int transitioned = baseMapper.failPay(cash.getId(), failReason);
        if (transitioned != 1) {
            FinanceUserCash current = requireCashEntity(cash.getId());
            if (FinanceCashPayStatusEnum.FAILED.getValue().equals(current.getPayStatus())) {
                return;
            }
            throw new CommonException("当前打款状态不可标记失败");
        }
        // 失败后退实际扣款，重试打款时再按 payAttempt 扣
        BigDecimal money = withdrawDebitAmount(cash);
        if (frozenHold(cash)) {
            Integer payAttempt = cash.getPayAttempt();
            String bizId = (payAttempt != null && payAttempt > 1)
                    ? payAttemptBusinessId(cash) : String.valueOf(cash.getId());
            unfreezeWithdrawAsset(cash, failReason, bizId);
        } else if (isRechargeCreditAsset(cash.getAssetType())) {
            Integer payAttempt = cash.getPayAttempt();
            String bizId = (payAttempt != null && payAttempt > 1)
                    ? payAttemptBusinessId(cash) : String.valueOf(cash.getId());
            creditRechargeCreditWithdraw(cash, failReason, bizId);
        } else if (isRefundCreditAsset(cash.getAssetType())) {
            Integer payAttempt = cash.getPayAttempt();
            String bizId = (payAttempt != null && payAttempt > 1)
                    ? payAttemptBusinessId(cash) : String.valueOf(cash.getId());
            creditRefundCreditWithdraw(cash, failReason, bizId);
        } else if (isCashEarningsAsset(cash.getAssetType())) {
            // 打款失败且尚未回退时也走 refund，与驳回共用同一条 CASH_REFUND:{id} 流水
            advertiseCashFeign.refund(currentAdvertiseTenant(), cash.getId());
        } else if (cash.getRoleId() == null) {
            refundMemberBalance(cash, money, failReason);
        } else {
            financeRoleAccountService.refundBalance(cash.getRoleId(), money, FinanceRoleFlowSceneEnum.WITHDRAW.getValue(),
                    "WITHDRAW_PAY_FAIL", payAttemptBusinessId(cash), failReason);
        }
        financeTodoService.pushTodo(FinanceTodoSourceTypeEnum.CASH_PAY_FAIL.getValue(), cash.getId(),
                "提现打款失败：" + failReason);
        String[] operator = currentOperator();
        logCash(cash, ActionLogTypeEnum.WITHDRAW_PAY_FAIL.getValue(),
                ActionLogResultEnum.SUCCESS.getValue(), "提现打款失败，单号 " + cash.getCashNo(),
                operator[0], operator[1]);
        syncWithdrawFail(cash, 1, failReason);
    }

    @Override
    public FinanceUserCashSummaryResult summary() {
        Date now = new Date();
        String todayStart = DateUtil.formatDateTime(DateUtil.beginOfDay(now));
        String todayEnd = DateUtil.formatDateTime(DateUtil.endOfDay(now));
        String monthStart = DateUtil.formatDateTime(DateUtil.beginOfMonth(now));
        String monthEnd = DateUtil.formatDateTime(DateUtil.endOfMonth(now));
        FinanceUserCashSummaryResult result = baseMapper.selectSummary(todayStart, todayEnd, monthStart, monthEnd);
        return ObjectUtil.defaultIfNull(result, new FinanceUserCashSummaryResult());
    }

    @Override
    public List<FinanceWithdrawRuleSaveParam.RuleItem> listWithdrawRules() {
        JSONObject storeConfig = shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.STORE.getValue());
        JSONArray rules = storeConfig.getJSONArray(WITHDRAW_RULES_KEY);
        if (ObjectUtil.isNotEmpty(rules)) {
            List<FinanceWithdrawRuleSaveParam.RuleItem> saved = JSONUtil.toList(rules, FinanceWithdrawRuleSaveParam.RuleItem.class);
            List<FinanceWithdrawRuleSaveParam.RuleItem> result = defaultWithdrawRules();
            for (FinanceWithdrawRuleSaveParam.RuleItem source : saved) {
                FinanceWithdrawRuleSaveParam.RuleItem target = result.stream()
                        .filter(item -> item.getRoleCode().equals(source.getRoleCode())).findFirst().orElse(null);
                fillWithdrawRuleDefaults(source);
                if (target == null) {
                    result.add(source);
                } else {
                    source.setRoleName(target.getRoleName());
                    copyWithdrawRule(source, target);
                }
            }
            return result;
        }
        return defaultWithdrawRules();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveWithdrawRules(FinanceWithdrawRuleSaveParam saveParam) {
        JSONObject storeConfig = shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.STORE.getValue());
        storeConfig.set(WITHDRAW_RULES_KEY, saveParam.getRules());
        shopConfigSettingService.setJson(ShopConfigSettingKeyEnum.STORE.getValue(), storeConfig);
    }

    @Override
    public FinanceUserCash queryEntity(Serializable id) {
        FinanceUserCash entity = requireCashEntity(id);
        fillUserInfo(List.of(entity));
        return entity;
    }

    private FinanceUserCash requireCashEntity(Serializable id) {
        FinanceUserCash entity = this.getById(id);
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("提现申请不存在，id值为：{}", id);
        }
        return entity;
    }

    private void logCash(FinanceUserCash cash, String type, String result, String summary,
                         String operatorId, String operatorName) {
        ActionLogRecordParam param = new ActionLogRecordParam();
        try {
            if (cash != null) {
                param.setUserId(cash.getUserId());
                param.setBizId(cash.getId());
                param.setBizNo(cash.getCashNo());
                param.setOpIp(cash.getClientIp());
                param.setOpDevice(cash.getDeviceId());
                param.setTenantId(cash.getTenantId());
            }
            param.setActionType(type);
            param.setActionResult(result);
            param.setSummary(summary);
            param.setOperatorId(operatorId);
            param.setOperatorName(operatorName);
            if (isWithdrawFailure(type, result)) {
                param.setFailureCode(type);
            }
            actionLogService.record(param);
        } catch (Exception e) {
            log.error("action log record failed, userId={}, action={}", param.getUserId(), type, e);
        }
    }

    /** 提现失败没有单独原因码时，失败码用动作码本身。 */
    private boolean isWithdrawFailure(String type, String result) {
        return ActionLogResultEnum.FAIL.getValue().equals(result)
                || ActionLogTypeEnum.WITHDRAW_PAY_FAIL.getValue().equals(type)
                || ActionLogTypeEnum.WITHDRAW_REJECT.getValue().equals(type);
    }

    private String currentOperatorName() {
        try {
            return StpLoginUserUtil.getLoginUser().getName();
        } catch (Exception ignored) {
            return null;
        }
    }

    private String[] currentOperator() {
        try {
            var loginUser = StpLoginUserUtil.getLoginUser();
            return new String[] {
                    loginUser.getId(),
                    loginUser.getName()
            };
        } catch (Exception ignored) {
            return new String[] { null, null };
        }
    }

    /** 会员余额扣款：SQL 条件更新抢不到行视为余额不足。 */
    private void debitMemberBalance(FinanceUserCash cash, BigDecimal money, String remark,
                                    String insufficientMessage) {
        if (baseMapper.decreaseMemberBalance(cash.getUserId(), money) != 1) {
            BigDecimal currentBalance = ObjectUtil.defaultIfNull(
                    baseMapper.selectMemberBalanceForUpdate(cash.getUserId()), BigDecimal.ZERO);
            throw new CommonException(insufficientMessage, currentBalance);
        }
        BigDecimal after = baseMapper.selectMemberBalanceForUpdate(cash.getUserId());
        if (after == null) {
            throw new CommonException("用户余额账户不存在，无法完成扣款");
        }
        appendBalanceLog(cash.getUserId(), "-1",
                MemberBalanceSceneEnum.WITHDRAW.getValue(), money.negate(), after,
                MemberBalanceSceneEnum.WITHDRAW.getLabel(), remark, cash.getId(), cash.getCashNo());
    }

    /** 会员余额退回：账户行不存在就当无法退款。 */
    private void refundMemberBalance(FinanceUserCash cash, BigDecimal money, String failReason) {
        if (baseMapper.increaseMemberBalance(cash.getUserId(), money) != 1) {
            throw new CommonException("用户余额账户不存在，无法退回提现金额");
        }
        BigDecimal after = baseMapper.selectMemberBalanceForUpdate(cash.getUserId());
        if (after == null) {
            throw new CommonException("用户余额账户不存在，无法退回提现金额");
        }
        appendBalanceLog(cash.getUserId(), "-1",
                MemberBalanceSceneEnum.REFUND.getValue(), money, after,
                "提现打款失败退回", failReason, cash.getId(), cash.getCashNo());
    }

    private boolean isRefundCreditAsset(String assetType) {
        return ASSET_REFUND_CREDIT.equalsIgnoreCase(assetType);
    }

    private boolean isRechargeCreditAsset(String assetType) {
        return ASSET_RECHARGE_CREDIT.equalsIgnoreCase(assetType);
    }

    private boolean isCashEarningsAsset(String assetType) {
        return ASSET_CASH_EARNINGS.equalsIgnoreCase(assetType);
    }

    /** 透传给 AdvertiseCashFeign 的 X-Ad-Tenant：同一个 TenContextHolder，advertise 侧按它建上下文。 */
    private String currentAdvertiseTenant() {
        return TenContextHolder.get();
    }

    @Override
    public void assertBalanceWithdrawEnabled() {
        FinanceTransferFeeRulesResult rules = financeRuleConfigService.getTransferFeeRules();
        if (rules != null && Boolean.FALSE.equals(rules.getBalanceWithdrawEnabled())) {
            throw new CommonException("余额提现未开启");
        }
    }

    @Override
    public void assertRoleWithdrawAllowed(BigDecimal money) {
        FinancePlatformWithdrawRulesResult rules = financeRuleConfigService.getPlatformWithdrawRules();
        assertWithdrawEnabled(rules);
        FinanceCommissionWithdrawRules.assertEnabled(rules);
        assertWithdrawSchedule(rules, ZonedDateTime.now(clock.withZone(withdrawZone(rules))));
        assertAmountMultiple(money, rules);
    }

    @Override
    public BigDecimal commissionServiceRate() {
        FinancePlatformWithdrawRulesResult rules = financeRuleConfigService.getPlatformWithdrawRules();
        return rules == null ? null : rules.getCommissionServiceRate();
    }

    @Override
    public BigDecimal commissionMaxAmount() {
        FinancePlatformWithdrawRulesResult rules = financeRuleConfigService.getPlatformWithdrawRules();
        if (rules == null || rules.getCommissionMaxAmount() == null) {
            return BigDecimal.ZERO;
        }
        return rules.getCommissionMaxAmount();
    }

    @Override
    public BigDecimal commissionUserDailyMax() {
        FinancePlatformWithdrawRulesResult rules = financeRuleConfigService.getPlatformWithdrawRules();
        if (rules == null || rules.getCommissionUserDailyMax() == null) {
            return BigDecimal.ZERO;
        }
        return rules.getCommissionUserDailyMax();
    }

    @Override
    public void assertCommissionWithdrawLimits(Long userId, BigDecimal money) {
        FinancePlatformWithdrawRulesResult rules = financeRuleConfigService.getPlatformWithdrawRules();
        FinanceCommissionWithdrawRules.assertSingleMax(money, rules);
        if (rules == null || userId == null || money == null) {
            return;
        }
        Integer countLimit = rules.getCommissionUserDailyCount();
        BigDecimal dailyMax = ObjectUtil.defaultIfNull(rules.getCommissionUserDailyMax(), BigDecimal.ZERO);
        boolean countOn = countLimit != null && countLimit > 0;
        boolean amountOn = dailyMax.compareTo(BigDecimal.ZERO) > 0;
        if (!countOn && !amountOn) {
            return;
        }
        ZonedDateTime now = ZonedDateTime.now(clock.withZone(withdrawZone(rules)));
        List<FinanceUserCash> records = todayAssetRecords(userId, FinanceCashAssetType.COMMISSION, now);
        if (countOn && records.size() + 1 > countLimit) {
            throw new CommonException(FinanceWithdrawMessages.DAILY_QUOTA);
        }
        if (amountOn) {
            BigDecimal used = records.stream()
                    .map(record -> ObjectUtil.defaultIfNull(record.getMoney(), BigDecimal.ZERO))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (used.add(money).compareTo(dailyMax) > 0) {
                throw new CommonException(FinanceWithdrawMessages.DAILY_QUOTA);
            }
        }
    }

    /** 成功打款后 3 天内，同一用户或同一收款账户再申请直接拒绝。不看后台开关。 */
    @Override
    public void assertSuccessWithdrawCooldown(Long userId, String payeeType, String payeeAccountNo) {
        if (userId == null) {
            return;
        }
        FinancePlatformWithdrawRulesResult rules = financeRuleConfigService.getPlatformWithdrawRules();
        ZoneId zone = withdrawZone(rules);
        ZonedDateTime now = ZonedDateTime.now(clock.withZone(zone));
        ZonedDateTime since = now.minusDays(3);
        Date sinceDate = Date.from(since.toInstant());
        String accountKey = StrUtil.isBlank(payeeAccountNo) ? null : normalizePayeeAccount(payeeType, payeeAccountNo);
        LambdaQueryWrapper<FinanceUserCash> wrapper = new LambdaQueryWrapper<FinanceUserCash>()
                .eq(FinanceUserCash::getPayStatus, FinanceCashPayStatusEnum.COMPLETED.getValue())
                .and(time -> time.ge(FinanceUserCash::getPayFinishTime, sinceDate)
                        .or(missing -> missing.isNull(FinanceUserCash::getPayFinishTime)
                                .ge(FinanceUserCash::getCreateTime, sinceDate)))
                .and(who -> {
                    who.eq(FinanceUserCash::getUserId, userId);
                    if (StrUtil.isNotBlank(payeeType) && accountKey != null) {
                        who.or().eq(FinanceUserCash::getPayeeType, payeeType);
                    }
                });
        boolean blocked = this.list(wrapper).stream()
                .anyMatch(record -> matchesSuccessCooldown(record, userId, payeeType, accountKey, since, zone));
        if (blocked) {
            throw new CommonException(FinanceWithdrawMessages.DAILY_QUOTA);
        }
    }

    private boolean matchesSuccessCooldown(FinanceUserCash record, Long userId, String payeeType, String accountKey,
                                           ZonedDateTime since, ZoneId zone) {
        if (!isRecentCompleted(record, since, zone)) {
            return false;
        }
        if (userId.equals(record.getUserId())) {
            return true;
        }
        return accountKey != null
                && StrUtil.equalsIgnoreCase(payeeType, record.getPayeeType())
                && accountKey.equals(normalizePayeeAccount(record.getPayeeType(), record.getPayeeAccountNo()));
    }

    private boolean isRecentCompleted(FinanceUserCash record, ZonedDateTime since, ZoneId zone) {
        if (record == null || !FinanceCashPayStatusEnum.COMPLETED.getValue().equals(record.getPayStatus())) {
            return false;
        }
        Date finish = record.getPayFinishTime() != null ? record.getPayFinishTime() : record.getCreateTime();
        if (finish == null) {
            return false;
        }
        return !finish.toInstant().atZone(zone).isBefore(since);
    }

    @Override
    public BigDecimal roleWithdrawMinAmount(String identityTag) {
        FinancePlatformWithdrawRulesResult rules = financeRuleConfigService.getPlatformWithdrawRules();
        BigDecimal globalMin = rules == null ? BigDecimal.ZERO
                : ObjectUtil.defaultIfNull(rules.getMinAmount(), BigDecimal.ZERO);
        BigDecimal commissionMin = rules == null ? BigDecimal.ZERO
                : ObjectUtil.defaultIfNull(rules.getCommissionMinAmount(), BigDecimal.ZERO);
        BigDecimal floor = globalMin.max(commissionMin);
        boolean levelOn = rules == null || !Boolean.FALSE.equals(rules.getLevelLimitEnabled());
        if (!levelOn || StrUtil.isBlank(identityTag)) {
            return floor;
        }
        BigDecimal roleMin = listWithdrawRules().stream()
                .filter(item -> identityTag.equals(item.getRoleCode()))
                .map(FinanceWithdrawRuleSaveParam.RuleItem::getMinAmount)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(BigDecimal.ZERO);
        return roleMin.max(floor);
    }

    /** 充值金提现开关默认关，读现有转账手续费规则，不另建配置。 */
    private void assertRechargeCreditWithdrawEnabled() {
        FinanceTransferFeeRulesResult rules = financeRuleConfigService.getTransferFeeRules();
        if (rules == null || !Boolean.TRUE.equals(rules.getRechargeCreditWithdrawEnabled())) {
            throw new CommonException("充值金暂不可提现");
        }
    }

    private void creditRefundCreditWithdraw(FinanceUserCash cash, String remark) {
        creditRefundCreditWithdraw(cash, remark, String.valueOf(cash.getId()));
    }

    private void creditRefundCreditWithdraw(FinanceUserCash cash, String remark, Object bizId) {
        BigDecimal money = withdrawDebitAmount(cash);
        MemberWalletChangeParam credit = new MemberWalletChangeParam();
        credit.setUserId(cash.getUserId());
        credit.setAmount(money);
        credit.setScene(MemberRefundFundSceneEnum.WITHDRAW_REJECT.getValue());
        credit.setOrderId(cash.getId());
        credit.setOrderNo(cash.getCashNo());
        credit.setBizId(bizId == null ? null : String.valueOf(bizId));
        credit.setRemark(remark);
        memberWalletApi.creditRefundCredit(credit);
    }

    private void creditRechargeCreditWithdraw(FinanceUserCash cash, String remark) {
        creditRechargeCreditWithdraw(cash, remark, String.valueOf(cash.getId()));
    }

    private void creditRechargeCreditWithdraw(FinanceUserCash cash, String remark, Object bizId) {
        BigDecimal money = ObjectUtil.defaultIfNull(cash.getMoney(), BigDecimal.ZERO);
        MemberWalletChangeParam credit = new MemberWalletChangeParam();
        credit.setUserId(cash.getUserId());
        credit.setAmount(money);
        credit.setScene(MemberRechargeFundSceneEnum.WITHDRAW_REJECT.getValue());
        credit.setOrderId(cash.getId());
        credit.setOrderNo(cash.getCashNo());
        credit.setBizId(bizId == null ? null : String.valueOf(bizId));
        credit.setRemark(remark);
        memberWalletApi.creditRechargeCredit(credit);
    }

    /** 按资产类型退钱：充值金 / 退款金 / 角色账户 / 会员余额（仅确认过扣款流水才退）。 */
    private void refundWithdrawAsset(FinanceUserCash cash, String remark, String roleScene) {
        if (frozenHold(cash)) {
            unfreezeWithdrawAsset(cash, remark, String.valueOf(cash.getId()));
            return;
        }
        if (isRechargeCreditAsset(cash.getAssetType())) {
            creditRechargeCreditWithdraw(cash, remark);
            return;
        }
        if (isCashEarningsAsset(cash.getAssetType())) {
            // refund() 内部按 CASH_REFUND:{id} 幂等，驳回/取消/打款失败共用，不会二次退
            advertiseCashFeign.refund(currentAdvertiseTenant(), cash.getId());
            return;
        }
        if (isRefundCreditAsset(cash.getAssetType())) {
            creditRefundCreditWithdraw(cash, remark);
            return;
        }
        if (cash.getRoleId() != null) {
            BigDecimal money = withdrawDebitAmount(cash);
            financeRoleAccountService.refundBalance(cash.getRoleId(), money, FinanceRoleFlowSceneEnum.WITHDRAW.getValue(),
                    roleScene, String.valueOf(cash.getId()), remark);
            return;
        }
        // 没有扣款流水说明申请时没扣成功，不能凭空加余额
        if (hasMemberWithdrawDebit(cash)) {
            refundMemberBalance(cash, withdrawDebitAmount(cash), remark);
        }
    }

    private boolean frozenHold(FinanceUserCash cash) {
        return cash != null && "FROZEN".equals(cash.getFundHold());
    }

    private void unfreezeWithdrawAsset(FinanceUserCash cash, String remark, String bizId) {
        boolean refundCredit = isRefundCreditAsset(cash.getAssetType());
        MemberWalletChangeParam release = withdrawWalletChange(cash, withdrawDebitAmount(cash), bizId,
                MemberRefundFundSceneEnum.WITHDRAW_REJECT.getValue(),
                remark);
        if (refundCredit) {
            memberWalletApi.unfreezeRefundCredit(release);
        } else {
            memberWalletApi.unfreezeBalance(release);
        }
    }

    private MemberWalletChangeParam withdrawWalletChange(FinanceUserCash cash, BigDecimal amount, String bizId,
                                                          String scene, String remark) {
        MemberWalletChangeParam change = new MemberWalletChangeParam();
        change.setUserId(cash.getUserId());
        change.setAmount(amount);
        change.setScene(scene);
        change.setOrderId(cash.getId());
        change.setOrderNo(cash.getCashNo());
        change.setBizId(bizId);
        change.setRemark(remark);
        return change;
    }

    private boolean hasMemberWithdrawDebit(FinanceUserCash cash) {
        if (cash == null || cash.getUserId() == null || cash.getId() == null) {
            return false;
        }
        return memberWalletApi.hasBalanceLog(cash.getUserId(), cash.getId(), MemberBalanceSceneEnum.WITHDRAW.getValue());
    }

    private String payAttemptBusinessId(FinanceUserCash cash) {
        return cash.getId() + ":" + ObjectUtil.defaultIfNull(cash.getPayAttempt(), 1);
    }

    /**
     * 审核通过落库：PENDING CAS 成 APPROVED，再按规则补大额风控。
     */
    private void doAuditPass(String auditUserId, Long id, String auditRemark) {
        FinanceUserCash cash = requireCashEntity(id);
        if (FUND_HOLDING.equals(cash.getFundHold())) {
            throw new CommonException("提现资金尚未冻结，不能审核");
        }
        if (!FinanceCashApplyStatusEnum.PENDING.getValue().equals(cash.getApplyStatus())) {
            throw new CommonException("该提现申请已审核，无法重复操作");
        }
        int transitioned = baseMapper.approvePending(cash.getId(), auditUserId, auditRemark);
        if (transitioned != 1) {
            throw new CommonException("该提现申请已被其他操作处理，请刷新后重试");
        }
        maybeTriggerWithdrawRisk(cash,
                ObjectUtil.defaultIfNull(findRule(cash.getIdentityTag()), defaultMemberWithdrawRule()),
                "审核通过", false);
        FinanceUserCash approved = requireCashEntity(id);
        if (isAlipayAuto(approved)) {
            payoutAlipayIfNeeded(approved);
        }
    }

    /**
     * 按风控规则触发大额提现预警。
     * @param onApply true=申请阶段，false=审核通过阶段
     */
    private void maybeTriggerWithdrawRisk(FinanceUserCash cash, FinanceWithdrawRuleSaveParam.RuleItem rule,
                                          String stage, boolean onApply) {
        vip.ql.finance.modular.rule.result.FinanceRiskRulesResult riskRules =
                financeRuleConfigService.getRiskRules();
        if (riskRules == null || !Boolean.TRUE.equals(riskRules.getEnabled())) {
            return;
        }
        if (onApply && !Boolean.TRUE.equals(riskRules.getTriggerOnApply())) {
            return;
        }
        if (!onApply && !Boolean.TRUE.equals(riskRules.getTriggerOnAuditPass())) {
            return;
        }
        BigDecimal money = ObjectUtil.defaultIfNull(cash.getMoney(), BigDecimal.ZERO);
        vip.ql.finance.modular.rule.result.FinanceRiskRulesResult.RuleItem largeRule = findRiskRule(riskRules, "LARGE_WITHDRAW");
        BigDecimal threshold;
        if ("FIXED".equals(riskRules.getThresholdMode())) {
            threshold = ObjectUtil.defaultIfNull(riskRules.getFixedThreshold(), DEFAULT_RISK_THRESHOLD);
        } else {
            // 跟角色自动审核限额走，没有就用 5000 兜底
            threshold = rule != null && rule.getAutoAuditLimit() != null
                    ? rule.getAutoAuditLimit() : DEFAULT_RISK_THRESHOLD;
        }
        BigDecimal highMultiple = ObjectUtil.defaultIfNull(riskRules.getHighMultiple(), BigDecimal.valueOf(2));
        if (threshold.compareTo(BigDecimal.ZERO) > 0 && largeRule != null
                && Boolean.TRUE.equals(largeRule.getEnabled()) && money.compareTo(threshold) >= 0) {
            // 超过阈值倍数记高风险，否则用规则默认等级
            String level = money.compareTo(threshold.multiply(highMultiple)) >= 0
                    ? "high" : StrUtil.blankToDefault(largeRule.getRiskLevel(), "medium");
            financeRiskAlertService.triggerAlert(
                    FinanceRiskSourceTypeEnum.WITHDRAW.getValue(), cash.getId(), cash.getUserId(), level,
                    "大额提现" + stage + "，金额：" + money + "（阈值：" + threshold + "）", "LARGE_WITHDRAW");
        }
        if (onApply) {
            triggerAbnormalWithdrawRisk(cash, riskRules);
            triggerNewAccountRisk(cash, riskRules);
            triggerSameIpRisk(cash, riskRules);
        }
    }

    /** 同 IP 多账户：窗口内账号数超限就打风险标，必要时冻结账号。 */
    private void triggerSameIpRisk(FinanceUserCash cash,
            vip.ql.finance.modular.rule.result.FinanceRiskRulesResult rules) {
        vip.ql.finance.modular.rule.result.FinanceRiskRulesResult.RuleItem item = findRiskRule(rules, "SAME_IP_MULTI_ACCOUNT");
        if (item == null || !Boolean.TRUE.equals(item.getEnabled()) || StrUtil.isBlank(cash.getClientIp())) {
            return;
        }
        int hours = ObjectUtil.defaultIfNull(item.getPrimaryValue(), new BigDecimal("24")).intValue();
        int accountLimit = ObjectUtil.defaultIfNull(item.getSecondaryValue(), new BigDecimal("3")).intValue();
        Date since = DateUtil.offsetHour(new Date(), -hours);
        java.util.Set<String> accountIds = new java.util.HashSet<>();
        this.lambdaQuery().eq(FinanceUserCash::getClientIp, cash.getClientIp())
                .ge(FinanceUserCash::getCreateTime, since).list()
                .forEach(record -> {
                    if (record.getUserId() != null) {
                        accountIds.add(String.valueOf(record.getUserId()));
                    }
                });
        memberBalanceTransferMapper.selectList(new LambdaQueryWrapper<vip.ql.member.modular.balance.entity.MemberBalanceTransfer>()
                        .eq(vip.ql.member.modular.balance.entity.MemberBalanceTransfer::getClientIp, cash.getClientIp())
                        .ge(vip.ql.member.modular.balance.entity.MemberBalanceTransfer::getCreateTime, since))
                .forEach(record -> {
                    if (record.getFromUserId() != null) {
                        accountIds.add(String.valueOf(record.getFromUserId()));
                    }
                });
        if (accountIds.size() < accountLimit) {
            return;
        }
        cash.setRiskFlag("Y");
        cash.setRiskReason(item.getRuleName());
        this.updateById(cash);
        financeRiskAlertService.triggerAlert(FinanceRiskSourceTypeEnum.WITHDRAW.getValue(), cash.getId(), cash.getUserId(),
                StrUtil.blankToDefault(item.getRiskLevel(), "high"), item.getRuleName(), item.getRuleCode());
        if ("FREEZE_ACCOUNT".equalsIgnoreCase(item.getAutoAction())) {
            memberProfileApi.freezeClientUser(cash.getUserId());
        }
    }

    private vip.ql.finance.modular.rule.result.FinanceRiskRulesResult.RuleItem findRiskRule(
            vip.ql.finance.modular.rule.result.FinanceRiskRulesResult rules, String code) {
        if (rules == null || ObjectUtil.isEmpty(rules.getRules())) {
            return null;
        }
        return rules.getRules().stream().filter(item -> code.equals(item.getRuleCode())).findFirst().orElse(null);
    }

    /** 单日提现超过近30日历史日均值指定倍数时预警。 */
    private void triggerAbnormalWithdrawRisk(FinanceUserCash cash,
            vip.ql.finance.modular.rule.result.FinanceRiskRulesResult rules) {
        vip.ql.finance.modular.rule.result.FinanceRiskRulesResult.RuleItem item = findRiskRule(rules, "ABNORMAL_AMOUNT");
        if (item == null || !Boolean.TRUE.equals(item.getEnabled())) {
            return;
        }
        Date now = new Date();
        Date todayStart = DateUtil.beginOfDay(now);
        Date historyStart = DateUtil.offsetDay(todayStart, -30);
        BigDecimal historyTotal = this.list(new LambdaQueryWrapper<FinanceUserCash>()
                        .eq(FinanceUserCash::getUserId, cash.getUserId())
                        .ge(FinanceUserCash::getCreateTime, historyStart)
                        .lt(FinanceUserCash::getCreateTime, todayStart)
                        .ne(FinanceUserCash::getApplyStatus, FinanceCashApplyStatusEnum.REJECTED.getValue()))
                .stream().map(FinanceUserCash::getMoney).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (historyTotal.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        BigDecimal todayTotal = this.list(new LambdaQueryWrapper<FinanceUserCash>()
                        .eq(FinanceUserCash::getUserId, cash.getUserId())
                        .ge(FinanceUserCash::getCreateTime, todayStart)
                        .ne(FinanceUserCash::getApplyStatus, FinanceCashApplyStatusEnum.REJECTED.getValue()))
                .stream().map(FinanceUserCash::getMoney).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal multiple = ObjectUtil.defaultIfNull(item.getPrimaryValue(), new BigDecimal("3"));
        BigDecimal historyDailyAverage = historyTotal.divide(new BigDecimal("30"), 2, RoundingMode.HALF_UP);
        if (todayTotal.compareTo(historyDailyAverage.multiply(multiple)) >= 0) {
            financeRiskAlertService.triggerAlert(FinanceRiskSourceTypeEnum.WITHDRAW.getValue(), cash.getId(), cash.getUserId(),
                    StrUtil.blankToDefault(item.getRiskLevel(), "high"), "单日提现超过历史均值" + multiple + "倍", "ABNORMAL_AMOUNT");
        }
    }

    /** 新账户大额：注册天数和金额同时命中才预警。 */
    private void triggerNewAccountRisk(FinanceUserCash cash,
            vip.ql.finance.modular.rule.result.FinanceRiskRulesResult rules) {
        vip.ql.finance.modular.rule.result.FinanceRiskRulesResult.RuleItem item = findRiskRule(rules, "NEW_ACCOUNT_LARGE_OPERATION");
        if (item == null || !Boolean.TRUE.equals(item.getEnabled())) {
            return;
        }
        MemberClientUser user = memberClientUserMapper.selectById(cash.getUserId());
        if (user == null || user.getCreateTime() == null) {
            return;
        }
        int days = ObjectUtil.defaultIfNull(item.getPrimaryValue(), new BigDecimal("7")).intValue();
        BigDecimal amount = ObjectUtil.defaultIfNull(item.getSecondaryValue(), new BigDecimal("20000"));
        if (!user.getCreateTime().before(DateUtil.offsetDay(new Date(), -days))
                && ObjectUtil.defaultIfNull(cash.getMoney(), BigDecimal.ZERO).compareTo(amount) >= 0) {
            financeRiskAlertService.triggerAlert(FinanceRiskSourceTypeEnum.WITHDRAW.getValue(), cash.getId(), cash.getUserId(),
                    StrUtil.blankToDefault(item.getRiskLevel(), "medium"), "新账户大额操作，金额：" + cash.getMoney(),
                    "NEW_ACCOUNT_LARGE_OPERATION");
        }
    }

    private void assertWithdrawSchedule(FinancePlatformWithdrawRulesResult rules, ZonedDateTime now) {
        if (rules != null && Boolean.FALSE.equals(rules.getTimeLimitEnabled())) {
            return;
        }
        assertNotBlackout(rules, now);
        assertWeekday(rules, now);
        assertPlatformTimeWindow(rules, now);
    }

    private void assertNotBlackout(FinancePlatformWithdrawRulesResult rules, ZonedDateTime now) {
        if (rules == null || ObjectUtil.isEmpty(rules.getBlackoutRanges())) {
            return;
        }
        LocalDate today = now.toLocalDate();
        boolean blocked = rules.getBlackoutRanges().stream().anyMatch(range -> {
            if (range == null || ObjectUtil.isEmpty(range.getStart()) || ObjectUtil.isEmpty(range.getEnd())) {
                return false;
            }
            LocalDate start = LocalDate.parse(range.getStart());
            LocalDate end = LocalDate.parse(range.getEnd());
            return !today.isBefore(start) && !today.isAfter(end);
        });
        if (blocked) {
            throw new CommonException("当前日期不可提现");
        }
    }

    private void assertWeekday(FinancePlatformWithdrawRulesResult rules, ZonedDateTime now) {
        if (rules == null || ObjectUtil.isEmpty(rules.getWeekdays())) {
            return;
        }
        int day = now.getDayOfWeek().getValue();
        if (!rules.getWeekdays().contains(day)) {
            throw new CommonException("当前不在允许提现的星期");
        }
    }

    private void assertAmountMultiple(BigDecimal money, FinancePlatformWithdrawRulesResult rules) {
        if (rules == null || rules.getAmountMultiple() == null || rules.getAmountMultiple() <= 1 || money == null) {
            return;
        }
        BigDecimal multiple = BigDecimal.valueOf(rules.getAmountMultiple());
        if (money.remainder(multiple).compareTo(BigDecimal.ZERO) != 0) {
            throw new CommonException("提现金额须为{}的整数倍", rules.getAmountMultiple());
        }
    }

    private void assertGlobalMinAmount(BigDecimal money, FinancePlatformWithdrawRulesResult rules) {
        if (rules == null || rules.getMinAmount() == null || rules.getMinAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        if (money.compareTo(rules.getMinAmount()) < 0) {
            throw new CommonException("提现金额不能低于最低限额：{}", rules.getMinAmount());
        }
    }

    private void assertAlipayLimits(BigDecimal money, ResolvedPayee payee, FinancePlatformWithdrawRulesResult rules,
                                    ZonedDateTime now) {
        if (payee == null || rules == null || !"alipay".equalsIgnoreCase(payee.type())) {
            return;
        }
        if (rules.getAlipaySingleMax() != null && rules.getAlipaySingleMax().compareTo(BigDecimal.ZERO) > 0
                && money.compareTo(rules.getAlipaySingleMax()) > 0) {
            throw new CommonException("超过单笔支付宝最高提现金额：{}", rules.getAlipaySingleMax());
        }
        if (rules.getAlipayUserDailyMax() != null && rules.getAlipayUserDailyMax().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal used = sumAlipayInFlight(now, payeeUserId(payee));
            if (used.add(money).compareTo(rules.getAlipayUserDailyMax()) > 0) {
                throw new CommonException(FinanceWithdrawMessages.DAILY_QUOTA);
            }
        }
        if (rules.getAlipayPlatformDailyMax() != null && rules.getAlipayPlatformDailyMax().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal used = sumAlipayInFlight(now, null);
            if (used.add(money).compareTo(rules.getAlipayPlatformDailyMax()) > 0) {
                throw new CommonException(FinanceWithdrawMessages.DAILY_QUOTA);
            }
        }
    }

    private Long payeeUserId(ResolvedPayee payee) {
        return payee == null ? null : payee.userId();
    }

    private BigDecimal sumAlipayInFlight(ZonedDateTime now, Long userId) {
        Date todayStart = Date.from(now.toLocalDate().atStartOfDay(now.getZone()).toInstant());
        LambdaQueryWrapper<FinanceUserCash> wrapper = new LambdaQueryWrapper<FinanceUserCash>()
                .eq(FinanceUserCash::getPayeeType, "alipay")
                .in(FinanceUserCash::getApplyStatus, List.of(
                        FinanceCashApplyStatusEnum.PENDING.getValue(),
                        FinanceCashApplyStatusEnum.APPROVED.getValue()))
                .ge(FinanceUserCash::getCreateTime, todayStart);
        if (userId != null) {
            wrapper.eq(FinanceUserCash::getUserId, userId);
        }
        return this.list(wrapper).stream()
                .filter(record -> isSameLocalDay(record, now))
                .filter(this::isPlatformDailyCapInFlight)
                .map(record -> ObjectUtil.defaultIfNull(record.getMoney(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void assertIpLimit(String clientIp, FinancePlatformWithdrawRulesResult rules, ZonedDateTime now) {
        if (rules == null || !Boolean.TRUE.equals(rules.getIpLimitEnabled()) || StrUtil.isBlank(clientIp)) {
            return;
        }
        int days = ObjectUtil.defaultIfNull(rules.getIpLimitDays(), 3);
        if (days <= 0) {
            return;
        }
        Date since = Date.from(now.minusDays(days).toInstant());
        long count = this.list(new LambdaQueryWrapper<FinanceUserCash>()
                        .eq(FinanceUserCash::getClientIp, clientIp)
                        .ge(FinanceUserCash::getCreateTime, since)
                        .notIn(FinanceUserCash::getApplyStatus, List.of(
                                FinanceCashApplyStatusEnum.REJECTED.getValue(),
                                FinanceCashApplyStatusEnum.CANCELED.getValue())))
                .size();
        if (count > 0) {
            throw new CommonException("同一IP{}天内只允许提交一笔提现", days);
        }
    }

    private void assertPayeeSuccessLimit(ResolvedPayee payee, FinancePlatformWithdrawRulesResult rules,
                                         ZonedDateTime now, boolean quoteOnly) {
        if (payee == null || rules == null || !Boolean.TRUE.equals(rules.getPayeeSuccessLimitEnabled())) {
            return;
        }
        String accountKey = normalizePayeeAccount(payee.type(), payee.accountNo());
        List<FinanceUserCash> records = this.list(new LambdaQueryWrapper<FinanceUserCash>()
                .eq(FinanceUserCash::getPayeeType, payee.type()));
        boolean inFlight = records.stream()
                .filter(record -> accountKey.equals(normalizePayeeAccount(record.getPayeeType(), record.getPayeeAccountNo())))
                .anyMatch(this::isPayeeInFlight);
        if (inFlight) {
            throw new CommonException("同一收款账户已有未完结的提现申请");
        }
        if (quoteOnly) {
            return;
        }
        int days = ObjectUtil.defaultIfNull(rules.getPayeeSuccessDays(), 3);
        if (days <= 0) {
            return;
        }
        ZonedDateTime since = now.minusDays(days);
        boolean recentSuccess = records.stream()
                .filter(record -> accountKey.equals(normalizePayeeAccount(record.getPayeeType(), record.getPayeeAccountNo())))
                .filter(record -> FinanceCashPayStatusEnum.COMPLETED.getValue().equals(record.getPayStatus()))
                .anyMatch(record -> {
                    Date finish = ObjectUtil.defaultIfNull(record.getPayFinishTime(), record.getCreateTime());
                    return finish != null && !finish.toInstant().atZone(now.getZone()).isBefore(since);
                });
        if (recentSuccess) {
            throw new CommonException(FinanceWithdrawMessages.DAILY_QUOTA);
        }
    }

    private boolean isPayeeInFlight(FinanceUserCash record) {
        if (record == null) {
            return false;
        }
        if (FinanceCashApplyStatusEnum.PENDING.getValue().equals(record.getApplyStatus())) {
            return true;
        }
        return FinanceCashApplyStatusEnum.APPROVED.getValue().equals(record.getApplyStatus())
                && (FinanceCashPayStatusEnum.WAIT.getValue().equals(record.getPayStatus())
                || FinanceCashPayStatusEnum.PROCESSING.getValue().equals(record.getPayStatus()));
    }

    private String normalizePayeeAccount(String type, String accountNo) {
        String raw = StrUtil.blankToDefault(accountNo, "").replace(" ", "");
        if ("bank".equalsIgnoreCase(type)) {
            return raw.replaceAll("\\D", "");
        }
        return raw.toLowerCase();
    }

    private ResolvedPayee resolvePayee(Long userId, String payeeId, FinancePlatformWithdrawRulesResult rules) {
        boolean methodsConfigured = rules != null && ObjectUtil.isNotEmpty(rules.getWithdrawMethods());
        if (StrUtil.isBlank(payeeId)) {
            if (methodsConfigured) {
                throw new CommonException("请先选择提现账户");
            }
            return null;
        }
        String payeeJson = loadPayeeAccountsJson(userId);
        if (StrUtil.isBlank(payeeJson)) {
            throw new CommonException("提现账户不存在");
        }
        JSONArray accounts = JSONUtil.parseArray(payeeJson);
        for (Object item : accounts) {
            JSONObject account = JSONUtil.parseObj(item);
            if (!payeeId.equals(account.getStr("id"))) {
                continue;
            }
            String type = StrUtil.blankToDefault(account.getStr("type"), "").toLowerCase();
            assertWithdrawMethod(type, rules);
            if ("bank".equals(type)) {
                assertBankCardUsable(userId, payeeId, account.getStr("accountNo"));
            }
            return new ResolvedPayee(userId, type, account.getStr("accountNo"),
                    account.getStr("accountName"), account.getStr("bankName"));
        }
        throw new CommonException("提现账户不存在");
    }

    @Override
    public void assertBankCardUsable(Long userId, String payeeId, String accountNo) {
        if (financeUserBankCardMapper == null || StrUtil.isBlank(payeeId)) {
            throw new CommonException("银行卡校验不可用");
        }
        String cardNo = FinanceUserBankCardRules.normalizeCardNo(accountNo);
        FinanceUserBankCard card = financeUserBankCardMapper.selectOne(new LambdaQueryWrapper<FinanceUserBankCard>()
                .eq(FinanceUserBankCard::getUserId, userId)
                .eq(FinanceUserBankCard::getPayeeId, payeeId)
                .last("LIMIT 1"));
        if (card != null) {
            if (!FinanceUserBankCardRules.USABLE.contains(card.getStatus())
                    || !cardNo.equals(card.getCardNo())) {
                throw new CommonException("银行卡未审核通过，不能用于提现");
            }
            // 变更审核中与绑定待审同样不可提现：审核通过前仍在走变更流程的卡一律拦截。
            if (financePayeeChangeService != null
                    && financePayeeChangeService.findPending(userId, payeeId) != null) {
                throw new CommonException("该银行卡变更审核中，审核通过后可用于提现");
            }
            return;
        }
        FinanceUserBankCard locked = financeUserBankCardMapper.selectOne(new LambdaQueryWrapper<FinanceUserBankCard>()
                .eq(FinanceUserBankCard::getCardNo, cardNo)
                .in(FinanceUserBankCard::getStatus, FinanceUserBankCardRules.LOCKED)
                .last("LIMIT 1"));
        if (locked != null && !userId.equals(locked.getUserId())) {
            throw new CommonException("该银行卡已绑定其他用户，不能用于提现");
        }
        throw new CommonException("银行卡未审核通过，不能用于提现");
    }

    /** 门户写入走会员服务。本进程会员表可能不是同一库，本地 Mapper 只作单测回退。 */
    private String loadPayeeAccountsJson(Long userId) {
        if (memberProfileApi != null) {
            MemberClientUserExtParam ext = memberProfileApi.getOrCreateClientUserExt(userId);
            if (ext != null && StrUtil.isNotBlank(ext.getPayeeAccountsJson())) {
                return ext.getPayeeAccountsJson();
            }
        }
        if (memberClientUserExtMapper == null) {
            return null;
        }
        MemberClientUserExt ext = memberClientUserExtMapper.selectOne(new LambdaQueryWrapper<MemberClientUserExt>()
                .eq(MemberClientUserExt::getUserId, userId)
                .last("LIMIT 1"));
        return ext == null ? null : ext.getPayeeAccountsJson();
    }

    private void assertWithdrawMethod(String type, FinancePlatformWithdrawRulesResult rules) {
        List<String> blocked = List.of("saomafu_bank", "kuaiqian", "zjzf", "qrcode");
        if (blocked.contains(type)) {
            throw new CommonException("该提现方式暂未开通");
        }
        if (rules != null && ObjectUtil.isNotEmpty(rules.getWithdrawMethods())
                && !rules.getWithdrawMethods().contains(type)) {
            throw new CommonException("当前提现方式未开放");
        }
    }

    private BigDecimal balanceServiceRate(FinanceWithdrawRuleSaveParam.RuleItem rule, ResolvedPayee payee,
                                          FinancePlatformWithdrawRulesResult platformRules) {
        if (payee != null && "alipay".equalsIgnoreCase(payee.type())
                && platformRules != null && platformRules.getAlipayRate() != null) {
            return platformRules.getAlipayRate();
        }
        if (rule != null && rule.getServiceRate() != null) {
            return rule.getServiceRate();
        }
        return FinanceWithdrawRuleSaveParam.DEFAULT_SERVICE_RATE;
    }

    private String resolveApplyStatus(BigDecimal money, FinanceWithdrawRuleSaveParam.RuleItem rule,
                                      FinancePlatformWithdrawRulesResult platformRules) {
        if (platformRules != null && Boolean.FALSE.equals(platformRules.getMemberAuditEnabled())) {
            BigDecimal limit = rule == null ? null : rule.getAutoAuditLimit();
            if (limit != null && money.compareTo(limit) <= 0) {
                return FinanceCashApplyStatusEnum.APPROVED.getValue();
            }
        }
        return FinanceCashApplyStatusEnum.PENDING.getValue();
    }

    private BigDecimal withdrawDebitAmount(FinanceUserCash cash) {
        if (cash.getDebitAmount() != null) {
            return cash.getDebitAmount();
        }
        return ObjectUtil.defaultIfNull(cash.getMoney(), BigDecimal.ZERO);
    }

    private record ResolvedPayee(Long userId, String type, String accountNo, String accountName, String bankName) {
    }

    /** 平台提现时间窗：未配置窗口则不限制。 */
    private void assertPlatformTimeWindow(FinancePlatformWithdrawRulesResult rules, ZonedDateTime now) {
        if (rules == null || ObjectUtil.isEmpty(rules.getTimeWindows())) {
            return;
        }
        LocalTime current = now.toLocalTime();
        boolean inWindow = rules.getTimeWindows().stream().anyMatch(window -> {
            if (window == null || ObjectUtil.isEmpty(window.getStart()) || ObjectUtil.isEmpty(window.getEnd())) {
                return false;
            }
            LocalTime start = LocalTime.parse(window.getStart(), WITHDRAW_TIME_FORMATTER);
            LocalTime end = LocalTime.parse(window.getEnd(), WITHDRAW_TIME_FORMATTER);
            return !current.isBefore(start) && !current.isAfter(end);
        });
        if (!inWindow) {
            throw new CommonException("当前不在平台允许提现时间内");
        }
    }

    /** 同一用户当天某一资产的提现合计。已完成的也占额度，拒绝和取消不占。0 或空表示不限制。 */
    private void assertUserDailyAmount(Long userId, BigDecimal money, BigDecimal cap, String assetType, ZonedDateTime now) {
        if (userId == null || money == null || cap == null || cap.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        BigDecimal used = todayAssetRecords(userId, assetType, now).stream()
                .map(record -> ObjectUtil.defaultIfNull(record.getMoney(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (used.add(money).compareTo(cap) > 0) {
            throw new CommonException(FinanceWithdrawMessages.DAILY_QUOTA);
        }
    }

    private List<FinanceUserCash> todayAssetRecords(Long userId, String assetType, ZonedDateTime now) {
        Date todayStart = Date.from(now.toLocalDate().atStartOfDay(now.getZone()).toInstant());
        List<FinanceUserCash> records = this.list(new LambdaQueryWrapper<FinanceUserCash>()
                .eq(FinanceUserCash::getUserId, userId)
                .ge(FinanceUserCash::getCreateTime, todayStart));
        if (records == null) {
            return List.of();
        }
        return records.stream()
                .filter(record -> isSameLocalDay(record, now))
                .filter(this::isAppliedOrProcessing)
                .filter(record -> assetType.equals(FinanceCashAssetType.resolve(record.getAssetType(), record.getRoleId())))
                .collect(Collectors.toList());
    }

    /** 平台当日在途提现总额上限，含待审和待打款。 */
    private void assertPlatformDailyTotalCap(BigDecimal money, FinancePlatformWithdrawRulesResult rules, ZonedDateTime now) {
        if (rules == null || rules.getDailyTotalCap() == null || rules.getDailyTotalCap().compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        Date todayStart = Date.from(now.toLocalDate().atStartOfDay(now.getZone()).toInstant());
        List<FinanceUserCash> records = this.list(new LambdaQueryWrapper<FinanceUserCash>()
                .in(FinanceUserCash::getApplyStatus, List.of(
                        FinanceCashApplyStatusEnum.PENDING.getValue(),
                        FinanceCashApplyStatusEnum.APPROVED.getValue()))
                .ge(FinanceUserCash::getCreateTime, todayStart));
        BigDecimal appliedAmount = records.stream()
                .filter(record -> isSameLocalDay(record, now))
                .filter(this::isPlatformDailyCapInFlight)
                .map(record -> ObjectUtil.defaultIfNull(record.getMoney(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (appliedAmount.add(money).compareTo(rules.getDailyTotalCap()) > 0) {
            throw new CommonException(FinanceWithdrawMessages.DAILY_QUOTA);
        }
    }

    private List<FinanceUserCash> selectEffectiveWithdrawRecords(Long userId, FinanceWithdrawRuleSaveParam.RuleItem rule,
                                                                 ZonedDateTime now) {
        ZonedDateTime monthStart = now.toLocalDate().withDayOfMonth(1).atStartOfDay(now.getZone());
        ZonedDateTime since = monthStart;
        if (rule != null && rule.getFrequencyDays() != null && rule.getFrequencyDays() > 0) {
            ZonedDateTime frequencyStart = now.minusDays(rule.getFrequencyDays());
            if (frequencyStart.isBefore(since)) {
                since = frequencyStart;
            }
        }
        return this.list(new LambdaQueryWrapper<FinanceUserCash>()
                .eq(FinanceUserCash::getUserId, userId)
                .ne(FinanceUserCash::getApplyStatus, FinanceCashApplyStatusEnum.REJECTED.getValue())
                .ge(FinanceUserCash::getCreateTime, Date.from(since.toInstant())));
    }

    /** 角色日/周/月金额和次数上限，0 表示不限制。 */
    private void assertWithdrawMatrixLimits(BigDecimal money, FinanceWithdrawRuleSaveParam.RuleItem rule,
                                            List<FinanceUserCash> records, ZonedDateTime now) {
        if (rule == null) {
            return;
        }
        ZonedDateTime dayStart = now.toLocalDate().atStartOfDay(now.getZone());
        LocalDate weekStartDate = now.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        ZonedDateTime weekStart = weekStartDate.atStartOfDay(now.getZone());
        ZonedDateTime monthStart = now.toLocalDate().withDayOfMonth(1).atStartOfDay(now.getZone());

        assertPeriodLimit("每日", money, rule.getDayMaxAmount(), rule.getDayMaxCount(), records, dayStart);
        assertPeriodLimit("每周", money, rule.getWeekMaxAmount(), rule.getWeekMaxCount(), records, weekStart);
        assertPeriodLimit("每月", money, rule.getMonthMaxAmount(), rule.getMonthMaxCount(), records, monthStart);
    }

    /** 单周期限额：金额或次数任一超限都拒绝。 */
    private void assertPeriodLimit(String label, BigDecimal money, BigDecimal amountLimit, Integer countLimit,
                                   List<FinanceUserCash> records, ZonedDateTime since) {
        List<FinanceUserCash> periodRecords = records.stream()
                .filter(record -> !recordCreateTime(record, since.getZone()).isBefore(since))
                .filter(this::isAppliedOrProcessing)
                .collect(Collectors.toList());
        BigDecimal amount = periodRecords.stream()
                .map(record -> ObjectUtil.defaultIfNull(record.getMoney(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (amountLimit != null && amountLimit.compareTo(BigDecimal.ZERO) > 0
                && amount.add(money).compareTo(amountLimit) > 0) {
            if ("每日".equals(label)) {
                throw new CommonException(FinanceWithdrawMessages.DAILY_QUOTA);
            }
            throw new CommonException("超过{}提现金额上限：{}", label, amountLimit);
        }
        if (countLimit != null && countLimit > 0 && periodRecords.size() + 1 > countLimit) {
            if ("每日".equals(label)) {
                throw new CommonException(FinanceWithdrawMessages.DAILY_QUOTA);
            }
            throw new CommonException("超过{}提现次数上限：{}", label, countLimit);
        }
    }

    /** 频次：N 天内已有在途申请则不允许再提。 */
    private void assertWithdrawFrequency(FinanceWithdrawRuleSaveParam.RuleItem rule, List<FinanceUserCash> records,
                                         ZonedDateTime now) {
        if (rule == null || rule.getFrequencyDays() == null || rule.getFrequencyDays() <= 0) {
            return;
        }
        ZonedDateTime since = now.minusDays(rule.getFrequencyDays());
        long recentCount = records.stream()
                .filter(record -> !recordCreateTime(record, now.getZone()).isBefore(since))
                .filter(this::isAppliedOrProcessing)
                .count();
        if (recentCount > 0) {
            throw new CommonException("提现频次限制：每{}天仅可申请1次，请稍后再试", rule.getFrequencyDays());
        }
    }

    private boolean isSameLocalDay(FinanceUserCash record, ZonedDateTime now) {
        return recordCreateTime(record, now.getZone()).toLocalDate().equals(now.toLocalDate());
    }

    /** 计入限额的在途单：待审、已通过、或正在打款。 */
    private boolean isAppliedOrProcessing(FinanceUserCash record) {
        if (record == null || FinanceCashApplyStatusEnum.REJECTED.getValue().equals(record.getApplyStatus())) {
            return false;
        }
        return FinanceCashApplyStatusEnum.PENDING.getValue().equals(record.getApplyStatus())
                || FinanceCashApplyStatusEnum.APPROVED.getValue().equals(record.getApplyStatus())
                || FinanceCashPayStatusEnum.PROCESSING.getValue().equals(record.getPayStatus());
    }

    /** 平台日总额只算还没打完的钱，已完成/已拒绝不占额度。 */
    private boolean isPlatformDailyCapInFlight(FinanceUserCash record) {
        if (record == null) {
            return false;
        }
        if (FinanceCashApplyStatusEnum.PENDING.getValue().equals(record.getApplyStatus())) {
            return true;
        }
        return FinanceCashApplyStatusEnum.APPROVED.getValue().equals(record.getApplyStatus())
                && (FinanceCashPayStatusEnum.WAIT.getValue().equals(record.getPayStatus())
                || FinanceCashPayStatusEnum.PROCESSING.getValue().equals(record.getPayStatus()));
    }

    private ZonedDateTime recordCreateTime(FinanceUserCash record, ZoneId zone) {
        Date createTime = record == null ? null : record.getCreateTime();
        return ObjectUtil.defaultIfNull(createTime, new Date(0)).toInstant().atZone(zone);
    }

    private ZoneId withdrawZone(FinancePlatformWithdrawRulesResult rules) {
        if (rules == null || ObjectUtil.isEmpty(rules.getTimezone())) {
            return DEFAULT_WITHDRAW_ZONE;
        }
        return ZoneId.of(rules.getTimezone());
    }

    /** 平台规则优先，没有总开关时再读店铺配置。 */
    private void assertWithdrawEnabled(FinancePlatformWithdrawRulesResult rules) {
        if (rules != null && rules.getWithdrawEnabled() != null) {
            if (!Boolean.TRUE.equals(rules.getWithdrawEnabled())) {
                throw new CommonException("提现功能已关闭");
            }
            return;
        }
        JSONObject storeConfig = shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.STORE.getValue());
        Object withdrawEnable = storeConfig.get("withdrawEnable");
        if (ObjectUtil.isEmpty(withdrawEnable)) {
            return;
        }
        String enabled = String.valueOf(withdrawEnable);
        if ("0".equals(enabled) || "N".equalsIgnoreCase(enabled) || "false".equalsIgnoreCase(enabled)) {
            throw new CommonException("提现功能已关闭");
        }
    }

    private Page<FinanceUserCash> queryPage(FinanceUserCashPageParam pageParam, Long fixedUserId) {
        QueryWrapper<FinanceUserCash> queryWrapper = buildWrapper(pageParam, fixedUserId);
        Page<FinanceUserCash> page = this.page(CommonPageRequest.defaultPage(), queryWrapper);
        fillUserInfo(page.getRecords());
        return page;
    }

    @Override
    public void export(FinanceUserCashPageParam pageParam, HttpServletResponse response) throws IOException {
        QueryWrapper<FinanceUserCash> queryWrapper = buildWrapper(pageParam, null);
        queryWrapper.last("LIMIT 5000");
        List<FinanceUserCash> list = this.list(queryWrapper);
        if (ObjectUtil.isEmpty(list)) {
            throw new CommonException("没有可导出的数据");
        }
        fillUserInfo(list);
        List<FinanceUserCashExportRow> rows = list.stream().map(cash -> {
            FinanceUserCashExportRow row = new FinanceUserCashExportRow();
            row.setId(cash.getId());
            row.setCashNo(cash.getCashNo());
            row.setAccount(cash.getAccount());
            row.setCid(cash.getCid());
            row.setUserName(cash.getUserName());
            row.setIdentityTagName(cash.getIdentityTagName());
            row.setAssetTypeLabel(cash.getAssetTypeLabel());
            row.setMoney(cash.getMoney());
            row.setServiceFee(cash.getServiceFee());
            row.setActualMoney(cash.getActualMoney());
            row.setDebitAmount(cash.getDebitAmount());
            row.setPayeeTypeLabel(payeeTypeLabel(cash.getPayeeType()));
            row.setPayeeBankName(cash.getPayeeBankName());
            row.setPayeeAccountNo(cash.getPayeeAccountNo());
            row.setPayeeAccountName(cash.getPayeeAccountName());
            row.setApplyStatusLabel(applyStatusLabel(cash.getApplyStatus()));
            row.setPayStatusLabel(payStatusLabel(cash.getPayStatus()));
            row.setPayChannel(cash.getPayChannel());
            row.setPayChannelNo(cash.getPayChannelNo());
            row.setPayFailReason(cash.getPayFailReason());
            row.setPayFinishTime(cash.getPayFinishTime());
            row.setAuditUser(cash.getAuditUser());
            row.setAuditRemark(cash.getAuditRemark());
            row.setRegionProvince(cash.getRegionProvince());
            row.setRegionCity(cash.getRegionCity());
            row.setCreateTime(cash.getCreateTime());
            return row;
        }).collect(Collectors.toList());

        File tempFile = null;
        try {
            String fileName = "提现记录_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), FinanceUserCashExportRow.class).sheet("提现记录").doWrite(rows);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 提现记录导出失败：", e);
            CommonResponseUtil.renderError(response, "提现记录导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    private QueryWrapper<FinanceUserCash> buildWrapper(FinanceUserCashPageParam pageParam, Long fixedUserId) {
        QueryWrapper<FinanceUserCash> queryWrapper = new QueryWrapper<FinanceUserCash>().checkSqlInjection();
        Long userId = ObjectUtil.isNotEmpty(fixedUserId)
                ? fixedUserId
                : (pageParam.getUserId() != null
                ? memberProfileApi.resolveForFilterLong(pageParam.getUserId())
                : null);
        if (userId != null) {
            queryWrapper.lambda().eq(FinanceUserCash::getUserId, userId);
        }
        if (StrUtil.isNotBlank(pageParam.getAccount())) {
            List<Long> matchingUserIds = memberClientUserMapper.selectIdsByAccount(pageParam.getAccount().trim());
            if (matchingUserIds.isEmpty()) {
                queryWrapper.apply("1 = 0");
            } else {
                queryWrapper.lambda().in(FinanceUserCash::getUserId, matchingUserIds);
            }
        }
        if (StrUtil.isNotBlank(pageParam.getAssetType())) {
            // 与 FinanceCashAssetType.resolve 保持一致，不改动历史资金记录。
            queryWrapper.apply("CASE WHEN role_id IS NOT NULL "
                            + "AND COALESCE(NULLIF(UPPER(TRIM(asset_type)), ''), 'BALANCE') = 'BALANCE' "
                            + "THEN 'COMMISSION' ELSE COALESCE(NULLIF(UPPER(TRIM(asset_type)), ''), 'BALANCE') END = {0}",
                    pageParam.getAssetType().trim().toUpperCase(java.util.Locale.ROOT));
        }
        if (StrUtil.isNotBlank(pageParam.getPayeeAccountNo())) {
            queryWrapper.lambda().like(FinanceUserCash::getPayeeAccountNo, pageParam.getPayeeAccountNo().trim());
        }
        if (StrUtil.isNotBlank(pageParam.getPayeeAccountName())) {
            queryWrapper.lambda().like(FinanceUserCash::getPayeeAccountName, pageParam.getPayeeAccountName().trim());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getApplyStatus())) {
            queryWrapper.lambda().eq(FinanceUserCash::getApplyStatus, pageParam.getApplyStatus());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getPayStatus())) {
            queryWrapper.lambda().eq(FinanceUserCash::getPayStatus, pageParam.getPayStatus());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getIdentityTag())) {
            queryWrapper.lambda().eq(FinanceUserCash::getIdentityTag, pageParam.getIdentityTag());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getPayeeType())) {
            queryWrapper.lambda().eq(FinanceUserCash::getPayeeType, pageParam.getPayeeType());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getRegionProvince())) {
            queryWrapper.lambda().eq(FinanceUserCash::getRegionProvince, pageParam.getRegionProvince());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getRegionCity())) {
            queryWrapper.lambda().eq(FinanceUserCash::getRegionCity, pageParam.getRegionCity());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getCreateTimeStart())) {
            queryWrapper.lambda().ge(FinanceUserCash::getCreateTime, pageParam.getCreateTimeStart());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getCreateTimeEnd())) {
            queryWrapper.lambda().le(FinanceUserCash::getCreateTime, pageParam.getCreateTimeEnd());
        }
        queryWrapper.lambda().orderByDesc(FinanceUserCash::getCreateTime);
        return queryWrapper;
    }

    private String applyStatusLabel(String value) {
        for (FinanceCashApplyStatusEnum item : FinanceCashApplyStatusEnum.values()) {
            if (item.getValue().equals(value)) {
                return item.getLabel();
            }
        }
        return value;
    }

    private String payStatusLabel(String value) {
        for (FinanceCashPayStatusEnum item : FinanceCashPayStatusEnum.values()) {
            if (item.getValue().equals(value)) {
                return item.getLabel();
            }
        }
        return value;
    }

    private String payeeTypeLabel(String value) {
        if ("bank".equals(value)) {
            return "银行卡";
        }
        if ("alipay".equals(value)) {
            return "支付宝";
        }
        if ("wechat".equals(value)) {
            return "微信";
        }
        return value;
    }

    private void fillUserInfo(List<FinanceUserCash> records) {
        if (ObjectUtil.isEmpty(records)) {
            return;
        }
        List<Long> userIds = records.stream().map(FinanceUserCash::getUserId).distinct().collect(Collectors.toList());
        Map<Long, MemberClientUser> userMap = memberClientUserMapper.selectBriefByIds(userIds).stream()
                .collect(Collectors.toMap(MemberClientUser::getId, u -> u, (a, b) -> a));
        Map<Long, Integer> cidMap = memberProfileApi.mapCidByLongIds(userIds);
        records.forEach(record -> {
            MemberClientUser user = userMap.get(record.getUserId());
            if (ObjectUtil.isNotEmpty(user)) {
                record.setAccount(user.getAccount());
                record.setUserName(user.getName());
                record.setCid(user.getCid());
            } else {
                record.setCid(cidMap.get(record.getUserId()));
            }
            String tag = ObjectUtil.defaultIfBlank(record.getIdentityTag(), "");
            record.setIdentityTagName(MemberIdentityTagEnum.getLabel(tag));
            record.setRoleCode(tag);
        });
    }

    /**
     * 没有身份时按普通会员。盟主的 ALLIANCE_LEADER / PROMOTER 互相认。
     * 对不上任何角色时返回 null，调用方手续费用 {@link FinanceWithdrawRuleSaveParam#DEFAULT_SERVICE_RATE}。
     */
    private FinanceWithdrawRuleSaveParam.RuleItem findRule(String identityTag) {
        String code = StrUtil.blankToDefault(identityTag, "MEMBER");
        FinanceWithdrawRuleSaveParam.RuleItem exact = matchWithdrawRule(code);
        if (exact != null) {
            return exact;
        }
        if ("ALLIANCE_LEADER".equals(code)) {
            return matchWithdrawRule("PROMOTER");
        }
        if ("PROMOTER".equals(code)) {
            return matchWithdrawRule("ALLIANCE_LEADER");
        }
        return null;
    }

    private FinanceWithdrawRuleSaveParam.RuleItem matchWithdrawRule(String code) {
        if (StrUtil.isBlank(code)) {
            return null;
        }
        return listWithdrawRules().stream()
                .filter(r -> code.equals(r.getRoleCode()))
                .findFirst()
                .orElse(null);
    }

    /** 身份对不上任何角色时的兜底：满¥100可提，频次 0 表示不限制，手续费 6% */
    private FinanceWithdrawRuleSaveParam.RuleItem defaultMemberWithdrawRule() {
        FinanceWithdrawRuleSaveParam.RuleItem item = new FinanceWithdrawRuleSaveParam.RuleItem();
        item.setRoleCode("MEMBER");
        item.setRoleName("普通用户");
        item.setMinAmount(BigDecimal.valueOf(100));
        item.setFrequencyDays(0);
        item.setAutoAuditLimit(DEFAULT_RISK_THRESHOLD);
        item.setDayMaxAmount(BigDecimal.ZERO);
        item.setWeekMaxAmount(BigDecimal.ZERO);
        item.setMonthMaxAmount(BigDecimal.ZERO);
        item.setDayMaxCount(0);
        item.setWeekMaxCount(0);
        item.setMonthMaxCount(0);
        item.setServiceRate(FinanceWithdrawRuleSaveParam.DEFAULT_SERVICE_RATE);
        item.setCoolDownDays(0);
        item.setWithdrawAllowed(Boolean.TRUE);
        return item;
    }

    private List<FinanceWithdrawRuleSaveParam.RuleItem> defaultWithdrawRules() {
        String rate = FinanceWithdrawRuleSaveParam.DEFAULT_SERVICE_RATE.toPlainString();
        List<FinanceWithdrawRuleSaveParam.RuleItem> list = new ArrayList<>();
        list.add(withdrawRule("MEMBER", "普通用户", "100", 0, "5000", rate, 0));
        list.add(withdrawRule("PROVINCE_AGENT", "省分公司", "1000", 1, "10000", rate, 3));
        list.add(withdrawRule("CITY_AGENT", "市级代理", "500", 1, "5000", rate, 3));
        list.add(withdrawRule("SERVICE_PROVIDER", "服务商", "100", 0, "5000", rate, 2));
        list.add(withdrawRule("PROMOTER", "推广商", "100", 0, "3000", rate, 2));
        list.add(withdrawRule("DELIVERY_STATION", "配送站", "50", 0, "2000", rate, 1));
        list.add(withdrawRule("SHAREHOLDER", "股东", "10000", 7, "50000", rate, 5));
        list.add(withdrawRule("WAREHOUSE_CENTER", "仓储中心", "50", 0, "2000", rate, 1));
        list.add(withdrawRule("DISTRICT_AGENT", "区县代", "100", 0, "3000", rate, 1));
        list.add(withdrawRule("CO_FOUNDER", "联创", "1000", 0, "10000", rate, 3));
        list.add(withdrawRule("ALLIANCE_LEADER", "盟主", "100", 0, "3000", rate, 2));
        list.add(withdrawRule("INVESTMENT_CENTER", "招商中心", "100", 0, "3000", rate, 1));
        return list;
    }

    private FinanceWithdrawRuleSaveParam.RuleItem withdrawRule(String code, String name, String minAmount,
                                                                 int frequencyDays, String autoLimit,
                                                                 String serviceRate, int coolDownDays) {
        FinanceWithdrawRuleSaveParam.RuleItem item = new FinanceWithdrawRuleSaveParam.RuleItem();
        item.setRoleCode(code);
        item.setRoleName(name);
        item.setMinAmount(new BigDecimal(minAmount));
        item.setFrequencyDays(frequencyDays);
        item.setAutoAuditLimit(new BigDecimal(autoLimit));
        item.setServiceRate(new BigDecimal(serviceRate));
        item.setCoolDownDays(coolDownDays);
        fillWithdrawRuleDefaults(item);
        return item;
    }

    private void copyWithdrawRule(FinanceWithdrawRuleSaveParam.RuleItem source,
                                  FinanceWithdrawRuleSaveParam.RuleItem target) {
        target.setMinAmount(source.getMinAmount());
        target.setFrequencyDays(source.getFrequencyDays());
        target.setAutoAuditLimit(source.getAutoAuditLimit());
        target.setServiceRate(source.getServiceRate());
        target.setCoolDownDays(source.getCoolDownDays());
        target.setDayMaxAmount(source.getDayMaxAmount());
        target.setWeekMaxAmount(source.getWeekMaxAmount());
        target.setMonthMaxAmount(source.getMonthMaxAmount());
        target.setDayMaxCount(source.getDayMaxCount());
        target.setWeekMaxCount(source.getWeekMaxCount());
        target.setMonthMaxCount(source.getMonthMaxCount());
        target.setWithdrawAllowed(source.getWithdrawAllowed());
    }

    private void fillWithdrawRuleDefaults(FinanceWithdrawRuleSaveParam.RuleItem item) {
        if (item == null) {
            return;
        }
        item.setDayMaxAmount(ObjectUtil.defaultIfNull(item.getDayMaxAmount(), BigDecimal.ZERO));
        item.setWeekMaxAmount(ObjectUtil.defaultIfNull(item.getWeekMaxAmount(), BigDecimal.ZERO));
        item.setMonthMaxAmount(ObjectUtil.defaultIfNull(item.getMonthMaxAmount(), BigDecimal.ZERO));
        item.setDayMaxCount(ObjectUtil.defaultIfNull(item.getDayMaxCount(), 0));
        item.setWeekMaxCount(ObjectUtil.defaultIfNull(item.getWeekMaxCount(), 0));
        item.setMonthMaxCount(ObjectUtil.defaultIfNull(item.getMonthMaxCount(), 0));
        if (item.getServiceRate() == null) {
            item.setServiceRate(FinanceWithdrawRuleSaveParam.DEFAULT_SERVICE_RATE);
        }
        if (item.getWithdrawAllowed() == null) {
            item.setWithdrawAllowed(Boolean.TRUE);
        }
    }

    private void appendBalanceLog(Long userId, String tenantId, String scene, BigDecimal amount, BigDecimal afterBalance,
                                  String description, String remark, Long orderId, String orderNo) {
        MemberBalanceLogView log = new MemberBalanceLogView();
        log.setUserId(userId);
        log.setTenantId(tenantId);
        log.setScene(scene);
        log.setAmount(amount);
        log.setAfterBalance(afterBalance);
        log.setDescription(description);
        log.setRemark(remark);
        log.setOrderId(orderId);
        log.setOrderNo(orderNo);
        memberWalletApi.appendBalanceLog(log);
    }

    private void syncWithdrawApply(FinanceUserCash cash, BigDecimal balanceBefore, ResolvedPayee payee) {
        LegacyFundExitHook hook = legacyHook();
        if (hook == null || cash == null) {
            return;
        }
        if (!syncableWithdraw(cash)) {
            hook.pause(cash.getUserId(), "WITHDRAW", cash.getCashNo());
            return;
        }
        if (payTypeOf(payee) != 20) {
            return;
        }
        hook.enqueue(LegacyFundPayloads.withdrawApply(cash.getUserId(), cash.getCashNo(), withdrawCurrency(cash),
                cash.getMoney(), cash.getServiceFee(), balanceBefore,
                payee == null ? "" : payee.accountNo(),
                payee == null ? "" : payee.accountName()));
    }

    private void syncWithdrawSuccess(FinanceUserCash cash, String outBillNo) {
        LegacyFundExitHook hook = legacyHook();
        if (hook == null || cash == null) {
            return;
        }
        if (!syncableWithdraw(cash)) {
            hook.pause(cash.getUserId(), "WITHDRAW_CONFIRM", cash.getCashNo());
            return;
        }
        hook.enqueue(LegacyFundPayloads.withdrawSuccess(cash.getUserId(), cash.getCashNo(), withdrawCurrency(cash),
                StrUtil.blankToDefault(outBillNo, cash.getCashNo())));
    }

    private void syncWithdrawFail(FinanceUserCash cash, int failureType, String reason) {
        LegacyFundExitHook hook = legacyHook();
        if (hook == null || cash == null) {
            return;
        }
        if (!syncableWithdraw(cash)) {
            hook.pause(cash.getUserId(), "WITHDRAW_REJECT", cash.getCashNo());
            return;
        }
        hook.enqueue(LegacyFundPayloads.withdrawFail(cash.getUserId(), cash.getCashNo(), withdrawCurrency(cash),
                failureType, StrUtil.blankToDefault(reason, "提现失败")));
    }

    private LegacyFundExitHook legacyHook() {
        return legacyFundExit == null ? null : legacyFundExit.getIfAvailable();
    }

    private boolean syncableWithdraw(FinanceUserCash cash) {
        return cash.getRoleId() == null
                && !isRechargeCreditAsset(cash.getAssetType())
                && !isCashEarningsAsset(cash.getAssetType());
    }

    private String withdrawCurrency(FinanceUserCash cash) {
        return isRefundCreditAsset(cash.getAssetType()) ? "TKJ" : "BALANCE";
    }

    private static int payTypeOf(ResolvedPayee payee) {
        if (payee == null || payee.type() == null) {
            return 20;
        }
        String type = payee.type().toLowerCase();
        if (type.contains("bank")) {
            return 30;
        }
        if (type.contains("wx") || type.contains("wechat")) {
            return 10;
        }
        return 20;
    }
}
