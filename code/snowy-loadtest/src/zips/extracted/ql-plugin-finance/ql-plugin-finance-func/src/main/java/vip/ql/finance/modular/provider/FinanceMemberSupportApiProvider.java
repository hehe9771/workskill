/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.provider;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.finance.api.FinanceMemberSupportApi;
import vip.ql.finance.modular.cash.entity.FinanceUserCash;
import vip.ql.finance.modular.cash.enums.FinanceCashPayStatusEnum;
import vip.ql.finance.modular.cash.mapper.FinanceUserCashMapper;
import vip.ql.finance.modular.cash.param.FinanceUserCashPageParam;
import vip.ql.finance.modular.cash.result.FinanceUserCashUserPageResult;
import vip.ql.finance.modular.cash.service.FinanceUserCashService;
import vip.ql.finance.modular.debt.service.FinanceDebtService;
import vip.ql.finance.modular.revenue.service.FinanceAllocSettleService;
import vip.ql.finance.modular.risk.service.FinanceRiskAlertService;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleAccount;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleAccountService;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleResolveService;
import vip.ql.finance.modular.rule.result.FinanceRiskRulesResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.finance.modular.rule.result.FinanceTransferLimitRulesResult;
import vip.ql.finance.modular.rule.service.FinanceRuleConfigService;
import vip.ql.finance.modular.dividendpool.service.DividendPerfCollectService;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 会员转账财务支撑：biz-app 本地实现。
 */
@Primary
@Component("financeMemberSupportApiProvider")
public class FinanceMemberSupportApiProvider implements FinanceMemberSupportApi {

    @Resource
    private FinanceRuleConfigService financeRuleConfigService;
    @Resource
    private FinanceRoleResolveService financeRoleResolveService;
    @Resource
    private FinanceRoleAccountService financeRoleAccountService;
    @Resource
    private FinanceRiskAlertService financeRiskAlertService;
    @Resource
    private FinanceDebtService financeDebtService;
    @Resource
    private FinanceAllocSettleService financeAllocSettleService;
    @Resource
    private FinanceUserCashMapper financeUserCashMapper;
    @Resource
    private FinanceUserCashService financeUserCashService;
    @Resource
    private DividendPerfCollectService dividendPerfCollectService;

    @Override
    public FinanceTransferFeeRulesResult getTransferFeeRules() {
        return financeRuleConfigService.getTransferFeeRules();
    }

    @Override
    public FinanceTransferLimitRulesResult getTransferLimitRules() {
        return financeRuleConfigService.getTransferLimitRules();
    }

    @Override
    public FinanceRiskRulesResult getRiskRules() {
        return financeRuleConfigService.getRiskRules();
    }

    @Override
    public BizRole requireOwnedActiveRole(Long loginUserId, Long fromRoleId) {
        return financeRoleResolveService.requireOwnedActiveRole(loginUserId, fromRoleId);
    }

    @Override
    public FinanceRoleAccount getByRoleId(Long roleId) {
        return financeRoleAccountService.getByRoleId(roleId);
    }

    @Override
    public FinanceRoleAccount ensureAccount(BizRole role) {
        return financeRoleAccountService.ensureAccount(role);
    }

    @Override
    public FinanceRoleAccount lockByRoleId(Long roleId) {
        return financeRoleAccountService.getOne(new QueryWrapper<FinanceRoleAccount>()
                .lambda().eq(FinanceRoleAccount::getRoleId, roleId).last("LIMIT 1 FOR UPDATE"));
    }

    @Override
    public void debit(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark) {
        financeRoleAccountService.debit(roleId, amount, scene, bizType, bizId, remark);
    }

    @Override
    public void credit(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark) {
        financeRoleAccountService.credit(roleId, amount, scene, bizType, bizId, remark);
    }

    @Override
    public boolean creditIfAbsent(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark) {
        return financeRoleAccountService.creditIfAbsent(roleId, amount, scene, bizType, bizId, remark);
    }

    @Override
    public void collectBizRole(BizRole role) {
        dividendPerfCollectService.collectBizRole(role);
    }

    @Override
    public void triggerAlert(String sourceType, Long sourceId, Long userId, String level, String title, String ruleCode) {
        financeRiskAlertService.triggerAlert(sourceType, sourceId, userId, level, title, ruleCode);
    }

    @Override
    public Map<Long, BigDecimal> sumUnpaidByUser(List<Long> userIds) {
        return financeDebtService.sumUnpaidByUser(userIds);
    }

    @Override
    public List<FinanceRoleAccount> listAccountsByUserIds(List<Long> userIds) {
        if (ObjectUtil.isEmpty(userIds)) {
            return Collections.emptyList();
        }
        return financeRoleAccountService.list(new LambdaQueryWrapper<FinanceRoleAccount>()
                .in(FinanceRoleAccount::getUserId, userIds));
    }

    @Override
    public void settleDetail(Long detailId, String remark, boolean fromRetry) {
        financeAllocSettleService.settleDetail(detailId, remark, fromRetry);
    }

    @Override
    public List<FinanceUserCash> listUserCashByClientIpSince(String clientIp, Date since) {
        return financeUserCashMapper.selectList(new LambdaQueryWrapper<FinanceUserCash>()
                .eq(FinanceUserCash::getClientIp, clientIp)
                .ge(FinanceUserCash::getCreateTime, since));
    }

    @Override
    public vip.ql.finance.modular.rule.result.FinanceRefundFundRulesResult getRefundFundRules() {
        return financeRuleConfigService.getRefundFundRules();
    }

    @Override
    public BigDecimal sumCompletedWithdraw(Long userId) {
        if (userId == null) {
            return BigDecimal.ZERO;
        }
        QueryWrapper<FinanceUserCash> wrapper = new QueryWrapper<>();
        wrapper.select("COALESCE(SUM(money),0) AS money")
                .lambda()
                .eq(FinanceUserCash::getUserId, userId)
                .eq(FinanceUserCash::getPayStatus, FinanceCashPayStatusEnum.COMPLETED.getValue());
        FinanceUserCash row = financeUserCashMapper.selectOne(wrapper);
        return row == null || row.getMoney() == null ? BigDecimal.ZERO : row.getMoney();
    }

    @Override
    public FinanceUserCashUserPageResult pageUserCash(Long userId, long current, long size,
                                                      String assetType, String applyStatus, String payStatus,
                                                      String createTimeStart, String createTimeEnd) {
        FinanceUserCashUserPageResult result = new FinanceUserCashUserPageResult();
        if (userId == null) {
            return result;
        }
        FinanceUserCashPageParam param = new FinanceUserCashPageParam();
        param.setAssetType(assetType);
        param.setApplyStatus(applyStatus);
        param.setPayStatus(payStatus);
        param.setCreateTimeStart(createTimeStart);
        param.setCreateTimeEnd(createTimeEnd);
        Page<FinanceUserCash> page = financeUserCashService.pageForMember(userId, current, size, param);
        result.setTotal(page.getTotal());
        result.setRecords(page.getRecords());
        return result;
    }
}
