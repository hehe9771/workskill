/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.rule.result;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

/**
 * 财务ReportPushRules出参
 */
@Getter
@Setter
public class FinanceReportPushRulesResult {
    private List<PushItem> pushConfigs;

    @Getter
    @Setter
    public static class PushItem {
        private String name;
        private String recipients;
        private Boolean enabled;
    }
}
