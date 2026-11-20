/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.api;

import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.finance.modular.cash.entity.FinanceUserCash;
import vip.ql.finance.modular.cash.result.FinanceUserCashUserPageResult;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleAccount;
import vip.ql.finance.modular.rule.result.FinanceRiskRulesResult;
import vip.ql.finance.modular.rule.result.FinanceRefundFundRulesResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.finance.modular.rule.result.FinanceTransferLimitRulesResult;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

public interface FinanceMemberSupportApi {
    FinanceTransferFeeRulesResult getTransferFeeRules();
    FinanceTransferLimitRulesResult getTransferLimitRules();
    FinanceRiskRulesResult getRiskRules();
    BizRole requireOwnedActiveRole(Long loginUserId, Long fromRoleId);
    FinanceRoleAccount getByRoleId(Long roleId);
    FinanceRoleAccount ensureAccount(BizRole role);
    FinanceRoleAccount lockByRoleId(Long roleId);
    void debit(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark);
    void credit(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark);
    boolean creditIfAbsent(Long roleId, BigDecimal amount, String scene, String bizType, String bizId, String remark);
    void collectBizRole(BizRole role);
    void triggerAlert(String sourceType, Long sourceId, Long userId, String level, String title, String ruleCode);
    Map<Long, BigDecimal> sumUnpaidByUser(List<Long> userIds);
    List<FinanceRoleAccount> listAccountsByUserIds(List<Long> userIds);
    void settleDetail(Long detailId, String remark, boolean fromRetry);
    List<FinanceUserCash> listUserCashByClientIpSince(String clientIp, Date since);
    FinanceRefundFundRulesResult getRefundFundRules();
    BigDecimal sumCompletedWithdraw(Long userId);
    FinanceUserCashUserPageResult pageUserCash(Long userId, long current, long size,
                                               String assetType, String applyStatus, String payStatus,
                                               String createTimeStart, String createTimeEnd);
}
