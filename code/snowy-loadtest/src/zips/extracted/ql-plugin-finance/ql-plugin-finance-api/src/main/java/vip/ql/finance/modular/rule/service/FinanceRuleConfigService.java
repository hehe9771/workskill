/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.rule.service;

import vip.ql.finance.modular.rule.result.FinanceRedPacketRulesResult;
import vip.ql.finance.modular.rule.result.FinancePlatformWithdrawRulesResult;
import vip.ql.finance.modular.rule.result.FinanceRiskRulesResult;
import vip.ql.finance.modular.rule.result.FinanceRevenueRulesResult;
import vip.ql.finance.modular.rule.result.FinanceTransferLimitRulesResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.finance.modular.rule.result.FinanceOrderPayRulesResult;
import vip.ql.finance.modular.rule.result.FinanceRefundFundRulesResult;
import vip.ql.finance.modular.rule.result.FinanceReconciliationRulesResult;
import vip.ql.finance.modular.rule.result.FinanceReportPushRulesResult;

/**
 * 财务规则配置（红包全局 / 风控）
 * @author lyq
 */
public interface FinanceRuleConfigService {

    FinanceRedPacketRulesResult getRedPacketRules();

    void saveRedPacketRules(FinanceRedPacketRulesResult rules);

    FinanceRiskRulesResult getRiskRules();

    void saveRiskRules(FinanceRiskRulesResult rules);

    FinancePlatformWithdrawRulesResult getPlatformWithdrawRules();

    void savePlatformWithdrawRules(FinancePlatformWithdrawRulesResult rules);

    FinanceRevenueRulesResult getRevenueRules();

    void saveRevenueRules(FinanceRevenueRulesResult rules);

    FinanceTransferLimitRulesResult getTransferLimitRules();

    void saveTransferLimitRules(FinanceTransferLimitRulesResult rules);

    FinanceTransferFeeRulesResult getTransferFeeRules();

    void saveTransferFeeRules(FinanceTransferFeeRulesResult rules);

    FinanceRefundFundRulesResult getRefundFundRules();

    void saveRefundFundRules(FinanceRefundFundRulesResult rules);

    FinanceOrderPayRulesResult getOrderPayRules();

    void saveOrderPayRules(FinanceOrderPayRulesResult rules);

    FinanceReconciliationRulesResult getReconciliationRules();

    void saveReconciliationRules(FinanceReconciliationRulesResult rules);

    FinanceReportPushRulesResult getReportPushRules();

    void saveReportPushRules(FinanceReportPushRulesResult rules);
}
