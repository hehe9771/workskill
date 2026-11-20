/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.provider;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.finance.api.FinanceSignInSupportApi;
import vip.ql.finance.modular.rule.result.FinanceRedPacketRulesResult;
import vip.ql.finance.modular.rule.service.FinanceRuleConfigService;

/**
 * 签到红包财务支撑（部署于 ql-biz-app，供 ql-signin-app Feign）。
 *
 * @author lyq
 */
@Service
@RestController
public class FinanceSignInSupportApiProvider implements FinanceSignInSupportApi {

    @Resource
    private FinanceRuleConfigService financeRuleConfigService;

    @Override
    @PostMapping("/feign/finance/signInSupport/getRedPacketRules")
    public FinanceRedPacketRulesResult getRedPacketRules() {
        return financeRuleConfigService.getRedPacketRules();
    }
}
