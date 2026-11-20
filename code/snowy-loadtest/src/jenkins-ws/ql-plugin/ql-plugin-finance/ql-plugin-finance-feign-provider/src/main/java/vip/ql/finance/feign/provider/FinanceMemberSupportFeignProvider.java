/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.feign.provider;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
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

/**
 * 会员转账财务 Feign 服务端（部署于 ql-biz-app）。
 * 按名称注入本地 financeMemberSupportApiProvider，避免拿到 Feign 代理形成自调用。
 */
@RestController
public class FinanceMemberSupportFeignProvider implements FinanceMemberSupportFeign {

    @Resource(name = "financeMemberSupportApiProvider")
    private FinanceMemberSupportApi financeMemberSupportApi;

    @Override
    public FinanceTransferFeeRulesResult getTransferFeeRules() {
        return financeMemberSupportApi.getTransferFeeRules();
    }

    @Override
    public FinanceTransferLimitRulesResult getTransferLimitRules() {
        return financeMemberSupportApi.getTransferLimitRules();
    }

    @Override
    public FinanceRiskRulesResult getRiskRules() {
        return financeMemberSupportApi.getRiskRules();
    }

    @Override
    public BizRole requireOwnedActiveRole(Long loginUserId, Long fromRoleId) {
        return financeMemberSupportApi.requireOwnedActiveRole(loginUserId, fromRoleId);
    }

    @Override
    public FinanceRoleAccount getByRoleId(Long roleId) {
        return financeMemberSupportApi.getByRoleId(roleId);
    }

    @Override
    public FinanceRoleAccount ensureAccount(BizRole role) {
        return financeMemberSupportApi.ensureAccount(role);
    }

    @Override
    public FinanceRoleAccount lockByRoleId(Long roleId) {
        return financeMemberSupportApi.lockByRoleId(roleId);
    }

    @Override
    public void debit(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark) {
        financeMemberSupportApi.debit(roleId, amount, scene, bizType, bizId, remark);
    }

    @Override
    public void credit(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark) {
        financeMemberSupportApi.credit(roleId, amount, scene, bizType, bizId, remark);
    }

    @Override
    public boolean creditIfAbsent(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark) {
        return financeMemberSupportApi.creditIfAbsent(roleId, amount, scene, bizType, bizId, remark);
    }

    @Override
    public void collectBizRole(BizRole role) {
        financeMemberSupportApi.collectBizRole(role);
    }

    @Override
    public void triggerAlert(String sourceType, Long sourceId, Long userId, String level, String title, String ruleCode) {
        financeMemberSupportApi.triggerAlert(sourceType, sourceId, userId, level, title, ruleCode);
    }

    @Override
    public Map<Long, BigDecimal> sumUnpaidByUser(List<Long> userIds) {
        return financeMemberSupportApi.sumUnpaidByUser(userIds);
    }

    @Override
    public List<FinanceRoleAccount> listAccountsByUserIds(List<Long> userIds) {
        return financeMemberSupportApi.listAccountsByUserIds(userIds);
    }

    @Override
    public void settleDetail(Long detailId, String remark, boolean fromRetry) {
        financeMemberSupportApi.settleDetail(detailId, remark, fromRetry);
    }

    @Override
    public List<FinanceUserCash> listUserCashByClientIpSince(String clientIp, Date since) {
        return financeMemberSupportApi.listUserCashByClientIpSince(clientIp, since);
    }

    @Override
    public vip.ql.finance.modular.rule.result.FinanceRefundFundRulesResult getRefundFundRules() {
        return financeMemberSupportApi.getRefundFundRules();
    }

    @Override
    public BigDecimal sumCompletedWithdraw(Long userId) {
        return financeMemberSupportApi.sumCompletedWithdraw(userId);
    }

    @Override
    public FinanceUserCashUserPageResult pageUserCash(Long userId, long current, long size,
                                                      String assetType, String applyStatus, String payStatus,
                                                      String createTimeStart, String createTimeEnd) {
        return financeMemberSupportApi.pageUserCash(userId, current, size, assetType, applyStatus, payStatus,
                createTimeStart, createTimeEnd);
    }
}
