/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.agentdeposit.service;

import vip.ql.finance.modular.agentdeposit.result.FinanceAgentDepositConfigResult;

/**
 * 区域代理订金配置服务
 * @author lyq
 */
public interface FinanceAgentDepositConfigService {

    /** 获取订金配置 */
    FinanceAgentDepositConfigResult getConfig();

    /** 保存订金配置 */
    void saveConfig(FinanceAgentDepositConfigResult config);
}
