/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.api;

import vip.ql.finance.modular.rule.result.FinanceRedPacketRulesResult;

/**
 * 签到红包对财务域依赖（红包规则），由 biz 侧实现，signin-app 经 Feign 调用。
 *
 * @author lyq
 */
public interface FinanceSignInSupportApi {

    FinanceRedPacketRulesResult getRedPacketRules();
}
