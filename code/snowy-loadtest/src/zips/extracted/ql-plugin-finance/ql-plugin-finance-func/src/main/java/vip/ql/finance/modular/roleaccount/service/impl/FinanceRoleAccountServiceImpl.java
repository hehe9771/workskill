/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.roleaccount.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.biz.modular.investment.enums.BizRoleCategoryEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.finance.modular.currency.support.SubsidyGoldSupport;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleAccount;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleFlow;
import vip.ql.finance.modular.roleaccount.mapper.FinanceRoleAccountMapper;
import vip.ql.finance.modular.roleaccount.mapper.FinanceRoleFlowMapper;
import vip.ql.finance.modular.roleaccount.param.FinanceRoleFlowPageParam;
import vip.ql.finance.modular.roleaccount.result.FinanceRoleAccountSummaryResult;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleAccountService;

import java.math.BigDecimal;

/**
 * 财务角色Account服务实现
 *
 * @author lyq
 */
@Service
public class FinanceRoleAccountServiceImpl extends ServiceImpl<FinanceRoleAccountMapper, FinanceRoleAccount>
        implements FinanceRoleAccountService {

    @Resource
    private FinanceRoleFlowMapper financeRoleFlowMapper;

    @Resource
    private FinanceRoleAccountMapper financeRoleAccountMapper;

    /**
     * 角色开户：已有账户直接返回，并发撞唯一键再锁行读一次。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public FinanceRoleAccount ensureAccount(BizRole role) {
        if (role == null || role.getId() == null || role.getUserId() == null) {
            throw new CommonException("角色信息不完整，无法开户");
        }
        FinanceRoleAccount existing = getByRoleId(role.getId() == null ? null : role.getId());
        if (existing != null) {
            return existing;
        }
        FinanceRoleAccount account = new FinanceRoleAccount();
        account.setId(IdWorker.getId());
        account.setTenantId("-1");
        account.setUserId(role.getUserId() == null ? null : role.getUserId());
        account.setRoleId(role.getId() == null ? null : role.getId());
        account.setBeneficiaryCode(ObjectUtil.defaultIfBlank(role.getBeneficiaryCode(),
                BizRoleCategoryEnum.resolveBeneficiaryCode(role)));
        account.setRoleCategory(ObjectUtil.defaultIfBlank(role.getRoleCategory(),
                BizRoleCategoryEnum.inferFromRole(role)));
        account.setBalance(BigDecimal.ZERO);
        account.setFrozenBalance(BigDecimal.ZERO);
        account.setTotalEarned(BigDecimal.ZERO);
        account.setStatus("NORMAL");
        try {
            financeRoleAccountMapper.insert(account);
            return account;
        } catch (DuplicateKeyException e) {
            // 并发开户撞唯一键，锁行读已有账户
            FinanceRoleAccount concurrentAccount = financeRoleAccountMapper.selectByRoleIdForUpdate(role.getId() == null ? null : role.getId());
            if (concurrentAccount != null) {
                return concurrentAccount;
            }
            throw e;
        }
    }

    @Override
    public FinanceRoleAccountSummaryResult summary(Long roleId) {
        FinanceRoleAccount account = requireAccountEntity(roleId);
        FinanceRoleAccountSummaryResult result = new FinanceRoleAccountSummaryResult();
        BeanUtil.copyProperties(account, result);
        result.setAccountId(account.getId());
        return result;
    }

    @Override
    public FinanceRoleAccount getByRoleId(Long roleId) {
        if (roleId == null) {
            return null;
        }
        return financeRoleAccountMapper.selectOne(new LambdaQueryWrapper<FinanceRoleAccount>()
                .eq(FinanceRoleAccount::getRoleId, roleId));
    }

    /**
     * 角色账户入账。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void credit(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark) {
        changeBalance(roleId, amount, scene, bizType, bizId, remark, BalanceChange.CREDIT);
    }

    /**
     * 幂等入账：同一 bizType+bizId 已有流水则跳过。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean creditIfAbsent(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark) {
        if (StrUtil.isBlank(bizType) || StrUtil.isBlank(bizId)) {
            throw new CommonException("幂等入账必须提供业务类型和业务ID");
        }
        return changeBalance(roleId, amount, scene, bizType, bizId, remark, BalanceChange.CREDIT);
    }

    /**
     * 角色账户退回余额（提现拒绝、打款失败等）。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void refundBalance(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark) {
        changeBalance(roleId, amount, scene, bizType, bizId, remark, BalanceChange.REFUND);
    }

    /**
     * 是否已有业务键流水，入账幂等用。
     */
    @Override
    public boolean existsFlow(String bizType, String bizId) {
        if (StrUtil.isBlank(bizType) || StrUtil.isBlank(bizId)) {
            return false;
        }
        Long cnt = financeRoleFlowMapper.selectCount(new LambdaQueryWrapper<FinanceRoleFlow>()
                .eq(FinanceRoleFlow::getBizType, bizType)
                .eq(FinanceRoleFlow::getBizId, bizId));
        return cnt != null && cnt > 0;
    }

    @Override
    public java.util.List<FinanceRoleAccountSummaryResult> listSummaryByUserId(Long userId) {
        if (userId == null) {
            return java.util.List.of();
        }
        return this.list(new LambdaQueryWrapper<FinanceRoleAccount>()
                        .eq(FinanceRoleAccount::getUserId, userId)
                        .orderByDesc(FinanceRoleAccount::getCreateTime))
                .stream()
                .map(account -> {
                    FinanceRoleAccountSummaryResult result = new FinanceRoleAccountSummaryResult();
                    BeanUtil.copyProperties(account, result);
                    result.setAccountId(account.getId());
                    return result;
                })
                .toList();
    }

    /**
     * 角色账户扣款，余额不够 SQL 更新不到行。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void debit(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark) {
        changeBalance(roleId, amount, scene, bizType, bizId, remark, BalanceChange.DEBIT);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean creditSubsidyGoldIfAbsent(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark) {
        return applySubsidyGold(roleId, amount, scene, bizType, bizId, remark, SubsidyGoldChange.CREDIT);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void debitSubsidyGold(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark) {
        applySubsidyGold(roleId, amount, scene, bizType, bizId, remark, SubsidyGoldChange.DEBIT);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void convertSubsidyGold(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark) {
        applySubsidyGold(roleId, amount, scene, bizType, bizId, remark, SubsidyGoldChange.CONVERT);
    }

    /**
     * 冲正扣款：余额与累计收益同步回减。仅供已入账分佣的退款冲正使用，不得用于提现/转出。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void debitReversal(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark) {
        changeBalance(roleId, amount, scene, bizType, bizId, remark, BalanceChange.REVERSAL);
    }

    /**
     * 冲正扣补贴金：余额、补贴金、累计收益同步回减。仅供签到/抽奖佣金退款冲正使用。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void debitSubsidyGoldReversal(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark) {
        applySubsidyGold(roleId, amount, scene, bizType, bizId, remark, SubsidyGoldChange.REVERSAL);
    }

    @Override
    public Page<FinanceRoleFlow> flowPage(Long roleId, FinanceRoleFlowPageParam pageParam) {
        requireAccountEntity(roleId);
        QueryWrapper<FinanceRoleFlow> qw = new QueryWrapper<FinanceRoleFlow>().checkSqlInjection();
        qw.lambda().eq(FinanceRoleFlow::getRoleId, roleId);
        applyFlowPageFilters(qw, pageParam);
        qw.lambda().orderByDesc(FinanceRoleFlow::getCreateTime);
        return financeRoleFlowMapper.selectPage(CommonPageRequest.defaultPage(), qw);
    }

    @Override
    public Page<FinanceRoleFlow> flowPageByRoleIds(java.util.List<Long> roleIds, FinanceRoleFlowPageParam pageParam) {
        Page<FinanceRoleFlow> page = CommonPageRequest.defaultPage();
        if (roleIds == null || roleIds.isEmpty()) {
            page.setRecords(java.util.List.of());
            page.setTotal(0);
            return page;
        }
        QueryWrapper<FinanceRoleFlow> qw = new QueryWrapper<FinanceRoleFlow>().checkSqlInjection();
        qw.lambda().in(FinanceRoleFlow::getRoleId, roleIds);
        applyFlowPageFilters(qw, pageParam);
        qw.lambda().orderByDesc(FinanceRoleFlow::getCreateTime);
        return financeRoleFlowMapper.selectPage(page, qw);
    }

    private void applyFlowPageFilters(QueryWrapper<FinanceRoleFlow> qw, FinanceRoleFlowPageParam pageParam) {
        if (pageParam == null) {
            return;
        }
        if ("subsidy".equalsIgnoreCase(StrUtil.blankToDefault(pageParam.getScope(), ""))) {
            qw.lambda().eq(FinanceRoleFlow::getLegacyScene, SubsidyGoldSupport.LEGACY_SCENE);
        }
        if (ObjectUtil.isNotEmpty(pageParam.getScene())) {
            qw.lambda().eq(FinanceRoleFlow::getScene, pageParam.getScene());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getCreateTimeStart())) {
            qw.lambda().ge(FinanceRoleFlow::getCreateTime, pageParam.getCreateTimeStart());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getCreateTimeEnd())) {
            qw.lambda().le(FinanceRoleFlow::getCreateTime, pageParam.getCreateTimeEnd());
        }
    }

    private FinanceRoleAccount requireAccountEntity(Long roleId) {
        FinanceRoleAccount account = getByRoleId(roleId);
        if (account == null) {
            throw new CommonException("角色账户不存在，请先开通角色，roleId={}", roleId);
        }
        return account;
    }

    /**
     * 签到佣金同时改可提现余额和补贴金。流水带历史场景 6，佣金记录看得到。
     * 转出同时扣两边并累加已转出。
     */
    private boolean applySubsidyGold(Long roleId, BigDecimal amount, String scene, String bizType, String bizId,
                                     String remark, SubsidyGoldChange change) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException(change == SubsidyGoldChange.CREDIT ? "入账金额必须大于0" : "扣款金额必须大于0");
        }
        FinanceRoleAccount account = requireAccountEntity(roleId);
        BigDecimal signedAmount = change == SubsidyGoldChange.CREDIT ? amount : amount.negate();
        FinanceRoleFlow reservedFlow = null;
        if (StrUtil.isNotBlank(bizType) && StrUtil.isNotBlank(bizId)) {
            reservedFlow = reserveFlow(account, signedAmount, scene, bizType, bizId, remark);
            if (reservedFlow == null) {
                return false;
            }
            reservedFlow.setLegacyScene(SubsidyGoldSupport.LEGACY_SCENE);
            financeRoleFlowMapper.updateById(reservedFlow);
        }
        BigDecimal converted = change == SubsidyGoldChange.CONVERT ? amount : BigDecimal.ZERO;
        int affectedRows;
        if (change == SubsidyGoldChange.CREDIT) {
            affectedRows = financeRoleAccountMapper.creditSubsidyGold(roleId, amount);
        } else if (change == SubsidyGoldChange.REVERSAL) {
            // 冲正与普通扣回不同：同步回减累计收益，保持「总收入 = 可提现 + 已提现 - 已冲正」口径
            affectedRows = financeRoleAccountMapper.reversalDebitSubsidyGold(roleId, amount);
        } else {
            affectedRows = financeRoleAccountMapper.debitSubsidyGold(roleId, amount, converted);
        }
        if (affectedRows != 1) {
            FinanceRoleAccount current = getByRoleId(roleId);
            BigDecimal gold = current == null ? BigDecimal.ZERO : ObjectUtil.defaultIfNull(current.getSubsidyGold(), BigDecimal.ZERO);
            throw new CommonException("补贴金余额不足，当前余额为：{}", gold);
        }
        FinanceRoleAccount updated = getByRoleId(roleId);
        BigDecimal after = updated == null ? BigDecimal.ZERO : ObjectUtil.defaultIfNull(updated.getBalance(), BigDecimal.ZERO);
        BigDecimal before = after.subtract(signedAmount);
        if (reservedFlow == null) {
            FinanceRoleFlow flow = buildFlow(account, signedAmount, before, after, scene, bizType, bizId, remark);
            flow.setLegacyScene(SubsidyGoldSupport.LEGACY_SCENE);
            financeRoleFlowMapper.insert(flow);
        } else {
            reservedFlow.setBeforeBalance(before);
            reservedFlow.setAfterBalance(after);
            reservedFlow.setLegacyScene(SubsidyGoldSupport.LEGACY_SCENE);
            financeRoleFlowMapper.updateById(reservedFlow);
        }
        return true;
    }

    /**
     * 改余额：先占流水防重，再按入账/退回/扣款更新账户。
     */
    private boolean changeBalance(Long roleId, BigDecimal amount, String scene, String bizType, String bizId,
                                  String remark, BalanceChange change) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException(change.amountErrorMessage);
        }
        FinanceRoleAccount account = requireAccountEntity(roleId);
        BigDecimal signedAmount = change == BalanceChange.DEBIT ? amount.negate() : amount;
        boolean hasBusinessKey = StrUtil.isNotBlank(bizType) && StrUtil.isNotBlank(bizId);
        FinanceRoleFlow reservedFlow = null;
        if (hasBusinessKey) {
            reservedFlow = reserveFlow(account, signedAmount, scene, bizType, bizId, remark);
            if (reservedFlow == null) {
                // 同一业务键已入过账，幂等跳过
                return false;
            }
        }

        int affectedRows = switch (change) {
            case CREDIT -> financeRoleAccountMapper.creditBalance(roleId, amount);
            case REFUND -> financeRoleAccountMapper.refundBalance(roleId, amount);
            case DEBIT -> financeRoleAccountMapper.debitBalance(roleId, amount);
            case REVERSAL -> financeRoleAccountMapper.reversalDebitBalance(roleId, amount);
        };
        if (affectedRows == 1 && (change == BalanceChange.DEBIT || change == BalanceChange.REVERSAL)) {
            financeRoleAccountMapper.capSubsidyGoldToBalance(roleId);
        }
        if (affectedRows != 1) {
            FinanceRoleAccount current = getByRoleId(roleId);
            if ((change == BalanceChange.DEBIT || change == BalanceChange.REVERSAL) && current != null) {
                BigDecimal balance = ObjectUtil.defaultIfNull(current.getBalance(), BigDecimal.ZERO);
                throw new CommonException("角色账户余额不足，当前余额为：{}", balance);
            }
            throw new CommonException("角色账户余额变更失败，roleId={}", roleId);
        }

        FinanceRoleAccount updatedAccount = getByRoleId(roleId);
        if (updatedAccount == null) {
            throw new CommonException("角色账户不存在，请先开通角色，roleId={}", roleId);
        }
        BigDecimal after = ObjectUtil.defaultIfNull(updatedAccount.getBalance(), BigDecimal.ZERO);
        BigDecimal before = after.subtract(signedAmount);
        if (reservedFlow == null) {
            appendFlow(updatedAccount, signedAmount, before, after, scene, bizType, bizId, remark);
        } else {
            reservedFlow.setBeforeBalance(before);
            reservedFlow.setAfterBalance(after);
            if (financeRoleFlowMapper.updateById(reservedFlow) != 1) {
                throw new CommonException("角色资金流水回填失败，bizType={}，bizId={}", bizType, bizId);
            }
        }
        return true;
    }

    /**
     * 先插流水占业务键：撞唯一键则锁行判断是否同笔操作。
     */
    private FinanceRoleFlow reserveFlow(FinanceRoleAccount account, BigDecimal amount, String scene,
                                        String bizType, String bizId, String remark) {
        FinanceRoleFlow flow = buildFlow(account, amount, BigDecimal.ZERO, BigDecimal.ZERO,
                scene, bizType, bizId, remark);
        try {
            financeRoleFlowMapper.insert(flow);
            return flow;
        } catch (DuplicateKeyException e) {
            FinanceRoleFlow existing = financeRoleFlowMapper.selectByBusinessKeyForUpdate(bizType, bizId);
            if (existing == null) {
                throw e;
            }
            boolean sameOperation = java.util.Objects.equals(existing.getAccountId(), account.getId())
                    && StrUtil.equals(existing.getScene(), scene)
                    && existing.getAmount() != null
                    && existing.getAmount().compareTo(amount) == 0;
            if (!sameOperation) {
                throw new CommonException("角色资金流水业务键冲突，bizType={}，bizId={}", bizType, bizId);
            }
            // 同账户同金额再入一次，当作已处理
            return null;
        }
    }

    private void appendFlow(FinanceRoleAccount account, BigDecimal amount, BigDecimal before, BigDecimal after,
                            String scene, String bizType, String bizId, String remark) {
        financeRoleFlowMapper.insert(buildFlow(account, amount, before, after, scene, bizType, bizId, remark));
    }

    private FinanceRoleFlow buildFlow(FinanceRoleAccount account, BigDecimal amount, BigDecimal before,
                                      BigDecimal after, String scene, String bizType, String bizId, String remark) {
        FinanceRoleFlow flow = new FinanceRoleFlow();
        flow.setId(IdWorker.getId());
        flow.setTenantId(account.getTenantId());
        flow.setUserId(account.getUserId());
        flow.setRoleId(account.getRoleId());
        flow.setAccountId(account.getId());
        flow.setScene(scene);
        flow.setAmount(amount);
        flow.setBeforeBalance(before);
        flow.setAfterBalance(after);
        flow.setBizType(bizType);
        flow.setBizId(bizId);
        flow.setRemark(remark);
        return flow;
    }

    private enum SubsidyGoldChange {
        CREDIT, DEBIT, CONVERT, REVERSAL
    }

    private enum BalanceChange {
        CREDIT("入账金额必须大于0"),
        REFUND("退回金额必须大于0"),
        DEBIT("扣款金额必须大于0"),
        REVERSAL("冲正金额必须大于0");

        private final String amountErrorMessage;

        BalanceChange(String amountErrorMessage) {
            this.amountErrorMessage = amountErrorMessage;
        }
    }
}
