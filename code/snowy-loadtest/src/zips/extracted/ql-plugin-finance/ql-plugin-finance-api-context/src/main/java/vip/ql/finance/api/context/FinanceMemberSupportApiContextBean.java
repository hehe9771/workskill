/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.api.context;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.finance.api.FinanceMemberSupportApi;
import vip.ql.finance.feign.FinanceMemberSupportFeign;
import vip.ql.finance.modular.cash.entity.FinanceUserCash;
import vip.ql.finance.modular.cash.result.FinanceUserCashUserPageResult;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleAccount;
import vip.ql.finance.modular.rule.result.FinanceRiskRulesResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.finance.modular.rule.result.FinanceTransferLimitRulesResult;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Component
@Primary
@RequiredArgsConstructor
@ConditionalOnMissingBean(name = "financeMemberSupportApiProvider")
public class FinanceMemberSupportApiContextBean implements FinanceMemberSupportApi {

    private final FinanceMemberSupportFeign financeMemberSupportFeign;

    @Override
    public FinanceTransferFeeRulesResult getTransferFeeRules() {
        return financeMemberSupportFeign.getTransferFeeRules();
    }

    @Override
    public FinanceTransferLimitRulesResult getTransferLimitRules() {
        return financeMemberSupportFeign.getTransferLimitRules();
    }

    @Override
    public FinanceRiskRulesResult getRiskRules() {
        return financeMemberSupportFeign.getRiskRules();
    }

    @Override
    public BizRole requireOwnedActiveRole(Long loginUserId, Long fromRoleId) {
        return financeMemberSupportFeign.requireOwnedActiveRole(loginUserId, fromRoleId);
    }

    @Override
    public FinanceRoleAccount getByRoleId(Long roleId) {
        return financeMemberSupportFeign.getByRoleId(roleId);
    }

    @Override
    public FinanceRoleAccount ensureAccount(BizRole role) {
        return financeMemberSupportFeign.ensureAccount(role);
    }

    @Override
    public FinanceRoleAccount lockByRoleId(Long roleId) {
        return financeMemberSupportFeign.lockByRoleId(roleId);
    }

    @Override
    public void debit(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark) {
        financeMemberSupportFeign.debit(roleId, amount, scene, bizType, bizId, remark);
    }

    @Override
    public void credit(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark) {
        financeMemberSupportFeign.credit(roleId, amount, scene, bizType, bizId, remark);
    }

    @Override
    public boolean creditIfAbsent(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark) {
        return financeMemberSupportFeign.creditIfAbsent(roleId, amount, scene, bizType, bizId, remark);
    }

    @Override
    public void collectBizRole(BizRole role) {
        financeMemberSupportFeign.collectBizRole(role);
    }

    @Override
    public void triggerAlert(String sourceType, Long sourceId, Long userId, String level, String title, String ruleCode) {
        financeMemberSupportFeign.triggerAlert(sourceType, sourceId, userId, level, title, ruleCode);
    }

    @Override
    public Map<Long, BigDecimal> sumUnpaidByUser(List<Long> userIds) {
        return financeMemberSupportFeign.sumUnpaidByUser(userIds);
    }

    @Override
    public List<FinanceRoleAccount> listAccountsByUserIds(List<Long> userIds) {
        return financeMemberSupportFeign.listAccountsByUserIds(userIds);
    }

    @Override
    public void settleDetail(Long detailId, String remark, boolean fromRetry) {
        financeMemberSupportFeign.settleDetail(detailId, remark, fromRetry);
    }

    @Override
    public List<FinanceUserCash> listUserCashByClientIpSince(String clientIp, Date since) {
        return financeMemberSupportFeign.listUserCashByClientIpSince(clientIp, since);
    }

    @Override
    public vip.ql.finance.modular.rule.result.FinanceRefundFundRulesResult getRefundFundRules() {
        return financeMemberSupportFeign.getRefundFundRules();
    }

    @Override
    public BigDecimal sumCompletedWithdraw(Long userId) {
        return financeMemberSupportFeign.sumCompletedWithdraw(userId);
    }

    @Override
    public FinanceUserCashUserPageResult pageUserCash(Long userId, long current, long size,
                                                      String assetType, String applyStatus, String payStatus,
                                                      String createTimeStart, String createTimeEnd) {
        return financeMemberSupportFeign.pageUserCash(userId, current, size, assetType, applyStatus, payStatus,
                createTimeStart, createTimeEnd);
    }
}
