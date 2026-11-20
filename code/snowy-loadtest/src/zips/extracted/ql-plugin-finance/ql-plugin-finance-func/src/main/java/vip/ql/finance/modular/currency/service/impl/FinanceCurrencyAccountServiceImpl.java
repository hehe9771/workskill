/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import vip.ql.legacy.sync.fund.LegacyFundPayloads;
import vip.ql.legacy.sync.fund.persist.LegacyFundExitHook;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.biz.modular.investment.mapper.BizRoleMapper;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleAccount;
import vip.ql.finance.modular.currency.entity.FinanceCurrencyConfig;
import vip.ql.finance.modular.currency.entity.FinanceCurrencyTradeFlow;
import vip.ql.finance.modular.currency.entity.FinanceUserCurrencyAccount;
import vip.ql.finance.modular.currency.mapper.FinanceUserCurrencyAccountMapper;
import vip.ql.finance.modular.currency.param.FinanceCommissionConvertParam;
import vip.ql.finance.modular.currency.param.FinanceCurrencyAccountAdjustParam;
import vip.ql.finance.modular.currency.param.FinanceCurrencyClientPageParam;
import vip.ql.finance.modular.currency.result.FinanceCommissionClientRulesResult;
import vip.ql.finance.modular.currency.result.FinanceCommissionConvertResult;
import vip.ql.finance.modular.currency.result.FinanceCommissionRecipientResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.finance.modular.currency.service.FinanceCurrencyAccountService;
import vip.ql.finance.modular.currency.service.FinanceCurrencyConfigService;
import vip.ql.finance.modular.currency.service.FinanceCurrencyTradeFlowService;
import vip.ql.finance.modular.currency.result.FinanceSubsidyGoldSummaryResult;
import vip.ql.finance.modular.currency.support.CommissionConvertSupport;
import vip.ql.finance.modular.currency.support.SubsidyGoldSupport;
import vip.ql.finance.modular.currency.support.CommissionRoleButtonSupport;
import vip.ql.finance.modular.roleaccount.enums.FinanceRoleFlowSceneEnum;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleAccountService;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleResolveService;
import vip.ql.finance.modular.rule.service.FinanceRuleConfigService;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.api.result.MemberProfileSnapshot;
import vip.ql.member.api.result.MemberWalletSnapshot;
import vip.ql.member.api.param.MemberWalletChangeParam;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 财务CurrencyAccount服务实现
 *
 * @author lyq
 */
@Service
public class FinanceCurrencyAccountServiceImpl extends ServiceImpl<FinanceUserCurrencyAccountMapper, FinanceUserCurrencyAccount>
        implements FinanceCurrencyAccountService {

    private static final String BIZ_ADJUST = "ADJUST";
    private static final String BIZ_ORDER_PAY = "ORDER_PAY";
    private static final String BIZ_ORDER_RESTORE = "ORDER_RESTORE";
    private static final String BIZ_ORDER_HOLD = "ORDER_HOLD";
    private static final String BIZ_ORDER_RELEASE = "ORDER_RELEASE";

    /** 转出资金池划拨流水：池内账户划出、主账户划入，与提现的 WITHDRAW_POOL 同款范式。 */
    private static final String BIZ_CONVERT_POOL = "CONVERT_POOL";
    private static final String BIZ_CONVERT_POOL_IN = "CONVERT_POOL_IN";
    private static final List<String> PORTAL_ROLE_STATUSES = List.of("active", "pending_payment");

    /** Restore/refund paths may credit even when config is later DISABLE; pay/deduct still require ENABLE. */
    private static final Set<String> BIZ_TYPES_SKIP_ENABLE_CHECK = Set.of(BIZ_ORDER_RESTORE, BIZ_ORDER_RELEASE);

    @Resource
    private FinanceCurrencyConfigService financeCurrencyConfigService;

    @Resource
    private FinanceCurrencyTradeFlowService financeCurrencyTradeFlowService;

    @Resource
    private FinanceRuleConfigService financeRuleConfigService;

    @Resource
    private MemberWalletApi memberWalletApi;

    @Resource
    private FinanceRoleAccountService financeRoleAccountService;

    @Resource
    private FinanceRoleResolveService financeRoleResolveService;

    @Resource
    private BizRoleMapper bizRoleMapper;

    @Resource
    private ObjectProvider<LegacyFundExitHook> legacyFundExit;

    @Resource
    private MemberProfileApi memberProfileApi;

    @Resource
    private ObjectProvider<PlatformTransactionManager> transactionManagerProvider;

    @Override
    public FinanceUserCurrencyAccount ensureAccount(Long userId, String currencyCode) {
        FinanceUserCurrencyAccount account = this.getOne(new LambdaQueryWrapper<FinanceUserCurrencyAccount>()
                .eq(FinanceUserCurrencyAccount::getUserId, userId)
                .eq(FinanceUserCurrencyAccount::getCurrencyCode, currencyCode), false);
        if (ObjectUtil.isNotEmpty(account)) {
            return account;
        }
        financeCurrencyConfigService.queryByCode(currencyCode);
        account = new FinanceUserCurrencyAccount();
        account.setId(IdWorker.getId());
        account.setUserId(userId);
        account.setCurrencyCode(currencyCode);
        account.setBalance(BigDecimal.ZERO);
        account.setFrozenBalance(BigDecimal.ZERO);
        account.setStatus("NORMAL");
        try {
            this.save(account);
            return account;
        } catch (DuplicateKeyException ignored) {
            FinanceUserCurrencyAccount existing = this.getOne(new LambdaQueryWrapper<FinanceUserCurrencyAccount>()
                    .eq(FinanceUserCurrencyAccount::getUserId, userId)
                    .eq(FinanceUserCurrencyAccount::getCurrencyCode, currencyCode), false);
            if (ObjectUtil.isNotEmpty(existing)) {
                return existing;
            }
            throw new CommonException("货币账户创建冲突，请重试");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void adjust(FinanceCurrencyAccountAdjustParam adjustParam) {
        changeBalance(adjustParam.getUserId(), adjustParam.getCurrencyCode(),
                adjustParam.getAmount(), BIZ_ADJUST, null, adjustParam.getRemark());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public BigDecimal deductForOrder(Long userId, String currencyCode, BigDecimal amount, Long orderId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        changeBalance(userId, currencyCode, amount.negate(), BIZ_ORDER_PAY, orderId == null ? null : String.valueOf(orderId), remark);
        return amount;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void freezeForOrder(Long userId, String currencyCode, BigDecimal amount, Long orderId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || orderId == null) {
            return;
        }
        moveFrozen(userId, currencyCode, amount, true, BIZ_ORDER_HOLD, String.valueOf(orderId), remark);
        pauseOrder(userId, "CURRENCY_FREEZE", String.valueOf(orderId));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void captureForOrder(Long userId, String currencyCode, BigDecimal amount, Long orderId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || orderId == null) {
            return;
        }
        String bizId = String.valueOf(orderId);
        if (flowExists(userId, currencyCode, BIZ_ORDER_PAY, bizId)
                || !flowExists(userId, currencyCode, BIZ_ORDER_HOLD, bizId)
                || flowExists(userId, currencyCode, BIZ_ORDER_RELEASE, bizId)) {
            return;
        }
        FinanceUserCurrencyAccount account = lockNormalAccount(userId, currencyCode, true);
        BigDecimal frozen = ObjectUtil.defaultIfNull(account.getFrozenBalance(), BigDecimal.ZERO);
        if (frozen.compareTo(amount) < 0) {
            return;
        }
        if (getBaseMapper().confirmFrozenBalance(account.getId(), amount) != 1) {
            throw new CommonException("冻结金额不足，无法完成扣款");
        }
        financeCurrencyTradeFlowService.appendFlow(userId, currencyCode, amount.negate(),
                ObjectUtil.defaultIfNull(account.getBalance(), BigDecimal.ZERO), BIZ_ORDER_PAY, bizId, remark);
    }

    @Override
    public boolean capturedForOrder(Long userId, String currencyCode, Long orderId) {
        if (userId == null || orderId == null || StrUtil.isBlank(currencyCode)) {
            return false;
        }
        return flowExists(userId, currencyCode, BIZ_ORDER_PAY, String.valueOf(orderId));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean releaseUnpaidHold(Long userId, String currencyCode, BigDecimal amount, Long orderId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || orderId == null || StrUtil.isBlank(currencyCode)) {
            return false;
        }
        String bizId = String.valueOf(orderId);
        if (!flowExists(userId, currencyCode, BIZ_ORDER_HOLD, bizId)
                || flowExists(userId, currencyCode, BIZ_ORDER_PAY, bizId)) {
            return false;
        }
        if (!flowExists(userId, currencyCode, BIZ_ORDER_RELEASE, bizId)) {
            moveFrozen(userId, currencyCode, amount, false, BIZ_ORDER_RELEASE, bizId, remark);
        }
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean rollbackUnpaidHold(Long userId, String currencyCode, BigDecimal amount, Long orderId) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || orderId == null || StrUtil.isBlank(currencyCode)) {
            return false;
        }
        String bizId = String.valueOf(orderId);
        if (!flowExists(userId, currencyCode, BIZ_ORDER_HOLD, bizId)) {
            return false;
        }
        FinanceUserCurrencyAccount account = lockNormalAccount(userId, currencyCode, true);
        if (!flowExists(userId, currencyCode, BIZ_ORDER_HOLD, bizId)
                || flowExists(userId, currencyCode, BIZ_ORDER_PAY, bizId)
                || flowExists(userId, currencyCode, BIZ_ORDER_RELEASE, bizId)) {
            return false;
        }
        if (getBaseMapper().unfreezeBalance(account.getId(), amount) != 1) {
            throw new CommonException("冻结金额不足，无法完成操作");
        }
        financeCurrencyTradeFlowService.remove(new LambdaQueryWrapper<FinanceCurrencyTradeFlow>()
                .eq(FinanceCurrencyTradeFlow::getUserId, userId)
                .eq(FinanceCurrencyTradeFlow::getCurrencyCode, currencyCode)
                .eq(FinanceCurrencyTradeFlow::getBizType, BIZ_ORDER_HOLD)
                .eq(FinanceCurrencyTradeFlow::getBizId, bizId));
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void restoreForOrder(Long userId, String currencyCode, BigDecimal amount, Long orderId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        changeBalance(userId, currencyCode, amount, BIZ_ORDER_RESTORE, orderId == null ? null : String.valueOf(orderId), remark);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void restoreForRefund(Long userId, String currencyCode, BigDecimal amount, Long refundId, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || refundId == null) {
            return;
        }
        changeBalance(userId, currencyCode, amount, BIZ_ORDER_RESTORE, "refund:" + refundId, remark);
    }

    @Override
    public List<FinanceUserCurrencyAccount> listByUser(Long userId) {
        return this.list(new LambdaQueryWrapper<FinanceUserCurrencyAccount>()
                .eq(FinanceUserCurrencyAccount::getUserId, userId));
    }

    @Override
    public Page<FinanceCurrencyTradeFlow> flowPage(Long userId, FinanceCurrencyClientPageParam pageParam) {
        LambdaQueryWrapper<FinanceCurrencyTradeFlow> wrapper = new LambdaQueryWrapper<FinanceCurrencyTradeFlow>()
                .eq(FinanceCurrencyTradeFlow::getUserId, userId);
        if (ObjectUtil.isNotEmpty(pageParam.getCurrencyCode())) {
            wrapper.eq(FinanceCurrencyTradeFlow::getCurrencyCode, pageParam.getCurrencyCode());
        }
        wrapper.notIn(FinanceCurrencyTradeFlow::getBizType, BIZ_ORDER_HOLD, BIZ_ORDER_RELEASE);
        wrapper.orderByDesc(FinanceCurrencyTradeFlow::getCreateTime);
        return financeCurrencyTradeFlowService.page(CommonPageRequest.defaultPage(), wrapper);
    }

    @Override
    public FinanceCommissionConvertResult convertCommission(Long userId, FinanceCommissionConvertParam param) {
        String clientRequestId = StrUtil.trim(param.getClientRequestId());
        if (StrUtil.isBlank(clientRequestId)) {
            throw new CommonException("clientRequestId不能为空");
        }
        var feeRules = financeRuleConfigService.getTransferFeeRules();
        CommissionConvertSupport.Quote quote = CommissionConvertSupport.quote(
                param.getTarget(),
                param.getAmount(),
                feeRules == null ? null : feeRules.getCommissionToBalance(),
                feeRules == null ? null : feeRules.getCommissionToSubsidy());
        String roleCode = CommissionRoleButtonSupport.normalize(param.getRoleCode());
        assertCommissionConvertAllowed(feeRules, quote.target(), roleCode);
        Long targetUserId = resolveCommissionRecipient(userId, param.getToUserCode(), feeRules);
        String bizType = CommissionConvertSupport.bizType(quote.target());
        boolean[] applied = {false};
        if (CommissionRoleButtonSupport.convertsFullCommission(roleCode)) {
            applied[0] = debitRoleCommission(userId, roleCode, quote.amount(), bizType, clientRequestId,
                    walletRemark(quote.target()));
        } else {
            applied[0] = debitSubsidyGoldAccounts(userId, quote.amount(), bizType, clientRequestId, walletRemark(quote.target()));
        }
        MemberWalletSnapshot wallet = memberWalletApi.getSnapshot(targetUserId);
        BigDecimal targetBefore = CommissionConvertSupport.BALANCE.equals(quote.target())
                ? (wallet == null ? BigDecimal.ZERO : ObjectUtil.defaultIfNull(wallet.getBalance(), BigDecimal.ZERO))
                : (wallet == null ? BigDecimal.ZERO : ObjectUtil.defaultIfNull(wallet.getSubsidyBalance(), BigDecimal.ZERO));
        FinanceUserCurrencyAccount source = getBaseMapper().selectForUpdate(userId, CommissionConvertSupport.COMMISSION);
        BigDecimal sourceBefore = source == null ? quote.amount()
                : ObjectUtil.defaultIfNull(source.getBalance(), BigDecimal.ZERO).add(quote.amount());
        MemberWalletChangeParam walletChange = new MemberWalletChangeParam();
        walletChange.setUserId(targetUserId);
        walletChange.setAmount(quote.arriveAmount());
        walletChange.setScene(CommissionConvertSupport.WALLET_SCENE);
        walletChange.setBizId(clientRequestId);
        walletChange.setRemark(walletRemark(quote.target()));
        if (CommissionConvertSupport.BALANCE.equals(quote.target())) {
            memberWalletApi.creditBalancePlain(walletChange);
        } else {
            memberWalletApi.creditSubsidy(walletChange);
        }
        if (applied[0]) {
            enqueueCommissionConvert(userId, targetUserId, quote, sourceBefore, targetBefore, clientRequestId);
        }
        return FinanceCommissionConvertResult.from(quote);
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

    @Override
    public FinanceCommissionClientRulesResult commissionClientRules(String roleCode) {
        return FinanceCommissionClientRulesResult.from(financeRuleConfigService.getTransferFeeRules(), roleCode);
    }

    @Override
    public void creditSubsidyGold(Long userId, BigDecimal amount, String bizType, String bizId, String remark) {
        changeBalance(userId, SubsidyGoldSupport.CURRENCY, amount, bizType, bizId, remark);
    }

    @Override
    public void debitSubsidyGold(Long userId, BigDecimal amount, String bizType, String bizId, String remark) {
        changeBalance(userId, SubsidyGoldSupport.CURRENCY, amount.negate(), bizType, bizId, remark);
    }

    @Override
    public BigDecimal subsidyGoldBalance(Long userId) {
        FinanceUserCurrencyAccount account = findCurrency(userId, SubsidyGoldSupport.CURRENCY);
        return account == null ? BigDecimal.ZERO : ObjectUtil.defaultIfNull(account.getBalance(), BigDecimal.ZERO);
    }

    @Override
    public FinanceSubsidyGoldSummaryResult subsidyGoldSummary(Long userId) {
        FinanceSubsidyGoldSummaryResult result = new FinanceSubsidyGoldSummaryResult();
        BigDecimal available = BigDecimal.ZERO;
        BigDecimal frozen = BigDecimal.ZERO;
        BigDecimal converted = BigDecimal.ZERO;
        for (FinanceRoleAccount account : financeRoleAccountService.list(new LambdaQueryWrapper<FinanceRoleAccount>()
                .eq(FinanceRoleAccount::getUserId, userId))) {
            available = available.add(ObjectUtil.defaultIfNull(account.getSubsidyGold(), BigDecimal.ZERO));
            frozen = frozen.add(ObjectUtil.defaultIfNull(account.getSubsidyGoldFrozen(), BigDecimal.ZERO));
            converted = converted.add(ObjectUtil.defaultIfNull(account.getSubsidyGoldConverted(), BigDecimal.ZERO));
        }
        FinanceUserCurrencyAccount currency = findCurrency(userId, SubsidyGoldSupport.CURRENCY);
        if (currency != null) {
            available = available.add(ObjectUtil.defaultIfNull(currency.getBalance(), BigDecimal.ZERO));
            frozen = frozen.add(ObjectUtil.defaultIfNull(currency.getFrozenBalance(), BigDecimal.ZERO));
        }
        converted = converted.add(convertedSubsidyGold(userId));
        result.setAvailable(available);
        result.setFrozen(frozen);
        result.setConverted(converted);
        return result;
    }

    private FinanceUserCurrencyAccount findCurrency(Long userId, String currencyCode) {
        return this.getOne(new LambdaQueryWrapper<FinanceUserCurrencyAccount>()
                .eq(FinanceUserCurrencyAccount::getUserId, userId)
                .eq(FinanceUserCurrencyAccount::getCurrencyCode, currencyCode), false);
    }

    private BigDecimal convertedSubsidyGold(Long userId) {
        BigDecimal converted = BigDecimal.ZERO;
        for (FinanceCurrencyTradeFlow flow : financeCurrencyTradeFlowService.lambdaQuery()
                .eq(FinanceCurrencyTradeFlow::getUserId, userId)
                .eq(FinanceCurrencyTradeFlow::getCurrencyCode, SubsidyGoldSupport.CURRENCY)
                .in(FinanceCurrencyTradeFlow::getBizType,
                        CommissionConvertSupport.BIZ_TO_BALANCE, CommissionConvertSupport.BIZ_TO_SUBSIDY)
                .list()) {
            BigDecimal change = ObjectUtil.defaultIfNull(flow.getChangeAmount(), BigDecimal.ZERO);
            if (change.signum() < 0) {
                converted = converted.add(change.abs());
            }
        }
        return converted;
    }

    /**
     * 普通用户只扣签到进入佣金的补贴金。角色账户里其他场景的佣金留着提现，不归集进来。
     */
    private boolean debitSubsidyGoldAccounts(Long userId, BigDecimal amount, String bizType, String bizId, String remark) {
        if (financeRoleAccountService.existsFlow(bizType, bizId)
                || flowExists(userId, SubsidyGoldSupport.CURRENCY, bizType, bizId)) {
            return false;
        }
        List<FinanceRoleAccount> accounts = financeRoleAccountService.list(new LambdaQueryWrapper<FinanceRoleAccount>()
                .eq(FinanceRoleAccount::getUserId, userId)
                .orderByAsc(FinanceRoleAccount::getRoleId));
        BigDecimal total = BigDecimal.ZERO;
        for (FinanceRoleAccount account : accounts) {
            total = total.add(ObjectUtil.defaultIfNull(account.getSubsidyGold(), BigDecimal.ZERO));
        }
        FinanceUserCurrencyAccount currency = findCurrency(userId, SubsidyGoldSupport.CURRENCY);
        BigDecimal currencyBalance = currency == null ? BigDecimal.ZERO
                : ObjectUtil.defaultIfNull(currency.getBalance(), BigDecimal.ZERO);
        total = total.add(currencyBalance.max(BigDecimal.ZERO));
        if (total.compareTo(amount) < 0) {
            throw new CommonException("补贴金余额不足，当前余额为：{}", total);
        }
        BigDecimal remain = amount;
        BigDecimal fromCurrency = currencyBalance.max(BigDecimal.ZERO).min(remain);
        boolean usedPrimaryKey = false;
        if (fromCurrency.signum() > 0) {
            changeBalance(userId, SubsidyGoldSupport.CURRENCY, fromCurrency.negate(), bizType, bizId, remark);
            remain = remain.subtract(fromCurrency);
            usedPrimaryKey = true;
        }
        boolean firstRole = !usedPrimaryKey;
        for (FinanceRoleAccount account : accounts) {
            if (remain.signum() <= 0) {
                break;
            }
            BigDecimal gold = ObjectUtil.defaultIfNull(account.getSubsidyGold(), BigDecimal.ZERO);
            BigDecimal take = gold.min(remain);
            if (take.signum() <= 0 || account.getRoleId() == null) {
                continue;
            }
            String key = firstRole ? bizId : bizId + ":" + account.getRoleId();
            firstRole = false;
            financeRoleAccountService.convertSubsidyGold(account.getRoleId(), take,
                    FinanceRoleFlowSceneEnum.TRANSFER_OUT.getValue(), bizType, key, remark);
            remain = remain.subtract(take);
        }
        return true;
    }

    /**
     * 服务商、盟主等角色扣角色佣金账户，余额不够时按提现同款资金池先从其他角色账户划入再扣。
     * 普通会员仍扣会员佣金账户。划拨与最终扣款放在同一事务里，失败整体回滚。
     */
    private boolean debitRoleCommission(Long userId, String roleCode, BigDecimal amount, String bizType,
                                        String bizId, String remark) {
        Long roleId = financeRoleResolveService.resolveRoleId(userId, roleCode);
        if (roleId == null) {
            throw new CommonException("当前身份不可转出佣金");
        }
        if (financeRoleAccountService.existsFlow(bizType, bizId)) {
            return false;
        }
        ConvertPool pool = convertPoolAccounts(userId, roleId);
        FinanceRoleAccount primary = financeRoleAccountService.getByRoleId(roleId);
        BigDecimal ownBalance = primary == null ? BigDecimal.ZERO
                : ObjectUtil.defaultIfNull(primary.getBalance(), BigDecimal.ZERO);
        BigDecimal mergedBalance = ownBalance;
        for (FinanceRoleAccount poolAccount : pool.accounts()) {
            mergedBalance = mergedBalance.add(ObjectUtil.defaultIfNull(poolAccount.getBalance(), BigDecimal.ZERO));
        }
        if (mergedBalance.compareTo(amount) < 0) {
            throw new CommonException("角色账户余额不足，当前余额为：{}", mergedBalance);
        }
        commitNow(() -> {
            pullConvertPoolCommission(roleId, pool, ownBalance, amount, bizId);
            financeRoleAccountService.debit(roleId, amount, FinanceRoleFlowSceneEnum.TRANSFER_OUT.getValue(),
                    bizType, bizId, remark);
        });
        return true;
    }

    /**
     * 转出资金池与钱包可提现口径一致：活跃服务商并同用户其他角色账户，盟主并本人配送站账户，其余角色只扣自己。
     */
    private ConvertPool convertPoolAccounts(Long userId, Long primaryRoleId) {
        BizRole primaryRole = financeRoleResolveService.requireOwnedActiveRole(userId, primaryRoleId);
        String beneficiaryCode = StrUtil.blankToDefault(primaryRole.getBeneficiaryCode(), "");
        boolean activeServicer = "providerB".equals(beneficiaryCode)
                && "active".equalsIgnoreCase(StrUtil.blankToDefault(primaryRole.getStatus(), ""));
        boolean allianceLeader = "providerA".equals(beneficiaryCode)
                || "custom_stationmaster".equals(beneficiaryCode)
                || "custom_meng".equals(beneficiaryCode);
        if (!activeServicer && !allianceLeader) {
            return new ConvertPool(List.of(), "", "");
        }
        // 划出/划入两条流水分别写明资金方向，避免用户看到一加一减产生"重复扣款"的误解
        String pullOutRemark = activeServicer ? "佣金归集至服务商账户" : "配送站佣金归集至盟主账户";
        String pullInRemark = activeServicer ? "归集自其他角色账户的佣金" : "归集自配送站账户的佣金";
        List<FinanceRoleAccount> accounts = new ArrayList<>();
        for (BizRole other : bizRoleMapper.selectList(new LambdaQueryWrapper<BizRole>()
                .eq(BizRole::getUserId, userId)
                .in(BizRole::getStatus, PORTAL_ROLE_STATUSES)
                .orderByAsc(BizRole::getId))) {
            if (other == null || other.getId() == null || other.getId().equals(primaryRoleId)) {
                continue;
            }
            if (!activeServicer && !"deliveryStation".equals(StrUtil.blankToDefault(other.getBeneficiaryCode(), ""))) {
                continue;
            }
            FinanceRoleAccount account = financeRoleAccountService.getByRoleId(other.getId());
            if (account != null) {
                accounts.add(account);
            }
        }
        return new ConvertPool(accounts, pullOutRemark, pullInRemark);
    }

    /** 与提现同款划拨：主账户先用，不够再按账户顺序从池内账户划入，划到够本次转出为止。 */
    private void pullConvertPoolCommission(Long primaryRoleId, ConvertPool pool, BigDecimal ownBalance,
                                           BigDecimal amount, String bizId) {
        BigDecimal remain = amount.subtract(ObjectUtil.defaultIfNull(ownBalance, BigDecimal.ZERO));
        if (remain.signum() <= 0) {
            return;
        }
        for (FinanceRoleAccount poolAccount : pool.accounts()) {
            if (remain.signum() <= 0) {
                break;
            }
            BigDecimal pull = ObjectUtil.defaultIfNull(poolAccount.getBalance(), BigDecimal.ZERO).min(remain);
            if (pull.signum() <= 0) {
                continue;
            }
            String poolBizId = bizId + ":" + poolAccount.getRoleId();
            financeRoleAccountService.debit(poolAccount.getRoleId(), pull,
                    FinanceRoleFlowSceneEnum.TRANSFER_OUT.getValue(), BIZ_CONVERT_POOL, poolBizId,
                    pool.pullOutRemark());
            financeRoleAccountService.refundBalance(primaryRoleId, pull,
                    FinanceRoleFlowSceneEnum.TRANSFER_OUT.getValue(), BIZ_CONVERT_POOL_IN, poolBizId,
                    pool.pullInRemark());
            remain = remain.subtract(pull);
        }
    }

    /** 转出资金池：可划拨的池内账户与划出/划入两条流水各自的备注。 */
    private record ConvertPool(List<FinanceRoleAccount> accounts, String pullOutRemark, String pullInRemark) {
    }

    @Override
    public FinanceCommissionRecipientResult lookupCommissionRecipient(String userCode) {
        MemberProfileSnapshot snapshot = requireCommissionRecipient(userCode);
        FinanceCommissionRecipientResult result = new FinanceCommissionRecipientResult();
        result.setUserId(snapshot.getUserId());
        result.setCid(snapshot.getCid());
        result.setName(snapshot.getName());
        return result;
    }

    private void assertCommissionConvertAllowed(FinanceTransferFeeRulesResult rules, String target, String roleCode) {
        boolean toBalance = CommissionConvertSupport.BALANCE.equals(target);
        boolean enabled = toBalance
                ? FinanceCommissionClientRulesResult.balanceAllowed(rules, roleCode)
                : FinanceCommissionClientRulesResult.subsidyAllowed(rules, roleCode);
        if (!enabled) {
            throw new CommonException(toBalance ? "佣金转余额未开启" : "佣金转补贴券未开启");
        }
    }

    private Long resolveCommissionRecipient(Long loginUserId, String rawCode, FinanceTransferFeeRulesResult rules) {
        if (StrUtil.isBlank(rawCode)) {
            return loginUserId;
        }
        if (rules == null || !Boolean.TRUE.equals(rules.getCommissionTransferToOthersEnabled())) {
            throw new CommonException("当前仅可转给自己");
        }
        return requireCommissionRecipient(rawCode).getUserId();
    }

    private MemberProfileSnapshot requireCommissionRecipient(String rawCode) {
        String code = StrUtil.trim(rawCode);
        if (StrUtil.isBlank(code)) {
            throw new CommonException("请填写用户编码");
        }
        Long userId = memberProfileApi.resolveToInternalIdLong(code);
        if (userId == null) {
            throw new CommonException("用户不存在");
        }
        MemberProfileSnapshot snapshot = memberProfileApi.getSnapshot(userId);
        if (snapshot == null || snapshot.getUserId() == null) {
            throw new CommonException("用户不存在");
        }
        return snapshot;
    }

    private void enqueueCommissionConvert(Long userId, Long targetUserId, CommissionConvertSupport.Quote quote,
                                          BigDecimal sourceBefore, BigDecimal targetBefore, String bizKey) {
        LegacyFundExitHook hook = legacyFundExit == null ? null : legacyFundExit.getIfAvailable();
        if (hook == null) {
            return;
        }
        if (!userId.equals(targetUserId)) {
            hook.pause(userId, "COMMISSION_CONVERT", bizKey);
            hook.pause(targetUserId, "COMMISSION_CONVERT", bizKey);
            return;
        }
        String target = CommissionConvertSupport.BALANCE.equals(quote.target()) ? "BALANCE" : "BTQ";
        hook.enqueue(LegacyFundPayloads.exchange(userId, "COMMISSION", target, quote.amount(), quote.fee(),
                quote.arriveAmount(), sourceBefore, targetBefore, bizKey));
    }

    private void pauseOrder(Long userId, String scene, String bizKey) {
        LegacyFundExitHook hook = legacyFundExit == null ? null : legacyFundExit.getIfAvailable();
        if (hook != null) {
            hook.pause(userId, scene, bizKey);
        }
    }

    private static String walletRemark(String target) {
        return CommissionConvertSupport.BALANCE.equals(target) ? "佣金转余额" : "佣金转补贴券";
    }

    private boolean changeBalance(Long userId, String currencyCode, BigDecimal changeAmount,
                               String bizType, String bizId, String remark) {
        FinanceCurrencyConfig config = financeCurrencyConfigService.queryByCode(currencyCode);
        if (!BIZ_TYPES_SKIP_ENABLE_CHECK.contains(bizType) && !"ENABLE".equals(config.getStatus())) {
            throw new CommonException("货币未启用：{}", currencyCode);
        }
        ensureAccount(userId, currencyCode);
        FinanceUserCurrencyAccount account = getBaseMapper().selectForUpdate(userId, currencyCode);
        if (ObjectUtil.isEmpty(account)) {
            throw new CommonException("货币账户不存在");
        }
        if (!"NORMAL".equals(account.getStatus())) {
            throw new CommonException("货币账户当前不可用");
        }
        if (StrUtil.isNotBlank(bizType) && StrUtil.isNotBlank(bizId)) {
            long existingFlow = financeCurrencyTradeFlowService.lambdaQuery()
                    .eq(FinanceCurrencyTradeFlow::getUserId, userId)
                    .eq(FinanceCurrencyTradeFlow::getCurrencyCode, currencyCode)
                    .eq(FinanceCurrencyTradeFlow::getBizType, bizType)
                    .eq(FinanceCurrencyTradeFlow::getBizId, bizId)
                    .count();
            if (existingFlow > 0) {
                return false;
            }
        }
        BigDecimal before = ObjectUtil.defaultIfNull(account.getBalance(), BigDecimal.ZERO);
        BigDecimal after = before.add(changeAmount);
        if (after.compareTo(BigDecimal.ZERO) < 0 && !"Y".equalsIgnoreCase(config.getAllowOverdraft())) {
            throw new CommonException("货币余额不足，当前余额为：{}", before);
        }
        boolean allowOverdraft = "Y".equalsIgnoreCase(config.getAllowOverdraft());
        if (getBaseMapper().changeBalance(account.getId(), changeAmount, allowOverdraft) != 1) {
            throw new CommonException("货币余额变动失败");
        }
        financeCurrencyTradeFlowService.appendFlow(userId, currencyCode, changeAmount, after, bizType, bizId, remark);
        if (BIZ_ORDER_PAY.equals(bizType) || BIZ_ORDER_RESTORE.equals(bizType)) {
            pauseOrder(userId, bizType, bizId);
        }
        return true;
    }

    private void moveFrozen(Long userId, String currencyCode, BigDecimal amount, boolean freeze,
                            String bizType, String bizId, String remark) {
        if (freeze) {
            FinanceCurrencyConfig config = financeCurrencyConfigService.queryByCode(currencyCode);
            if (!"ENABLE".equals(config.getStatus())) {
                throw new CommonException("货币未启用：{}", currencyCode);
            }
        }
        FinanceUserCurrencyAccount account = lockNormalAccount(userId, currencyCode, false);
        if (flowExists(userId, currencyCode, bizType, bizId)) {
            return;
        }
        BigDecimal before = ObjectUtil.defaultIfNull(account.getBalance(), BigDecimal.ZERO);
        int updated = freeze
                ? getBaseMapper().freezeBalance(account.getId(), amount)
                : getBaseMapper().unfreezeBalance(account.getId(), amount);
        if (updated != 1) {
            if (freeze) {
                throw new CommonException("货币余额不足，当前余额为：{}", before);
            }
            throw new CommonException("冻结金额不足，无法完成操作");
        }
        BigDecimal after = freeze ? before.subtract(amount) : before.add(amount);
        financeCurrencyTradeFlowService.appendFlow(userId, currencyCode,
                freeze ? amount.negate() : amount, after, bizType, bizId, remark);
    }

    private FinanceUserCurrencyAccount lockNormalAccount(Long userId, String currencyCode, boolean skipEnable) {
        if (!skipEnable) {
            ensureAccount(userId, currencyCode);
        }
        FinanceUserCurrencyAccount account = getBaseMapper().selectForUpdate(userId, currencyCode);
        if (ObjectUtil.isEmpty(account)) {
            throw new CommonException("货币账户不存在");
        }
        if (!"NORMAL".equals(account.getStatus())) {
            throw new CommonException("货币账户当前不可用");
        }
        return account;
    }

    private boolean flowExists(Long userId, String currencyCode, String bizType, String bizId) {
        if (financeCurrencyTradeFlowService == null || StrUtil.isBlank(bizId)) {
            return false;
        }
        return financeCurrencyTradeFlowService.lambdaQuery()
                .eq(FinanceCurrencyTradeFlow::getUserId, userId)
                .eq(FinanceCurrencyTradeFlow::getCurrencyCode, currencyCode)
                .eq(FinanceCurrencyTradeFlow::getBizType, bizType)
                .eq(FinanceCurrencyTradeFlow::getBizId, bizId)
                .count() > 0;
    }
}
