/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.packagesign.support.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import vip.ql.common.consts.FeignConstant;
import vip.ql.finance.api.FinanceSignInSupportApi;
import vip.ql.finance.modular.rule.result.FinanceRedPacketRulesResult;

/**
 * 签到 → 财务规则 Feign（指向 ql-biz-app）。
 *
 * @author lyq
 */
@FeignClient(name = FeignConstant.BIZ_APP, contextId = "FinanceSignInSupportFeign", primary = false)
public interface FinanceSignInSupportFeign extends FinanceSignInSupportApi {

    @Override
    @PostMapping("/feign/finance/signInSupport/getRedPacketRules")
    FinanceRedPacketRulesResult getRedPacketRules();
}
