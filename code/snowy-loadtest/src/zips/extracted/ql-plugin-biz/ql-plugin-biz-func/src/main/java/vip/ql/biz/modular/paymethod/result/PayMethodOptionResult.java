/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.paymethod.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 支付方式下拉选项
 */
@Getter
@Setter
public class PayMethodOptionResult {

    @Schema(description = "支付方式 code")
    private String value;

    @Schema(description = "显示名称")
    private String label;

    @Schema(description = "分组 channel/asset/offline")
    private String group;

    @Schema(description = "财务汇总键")
    private String rollup;

    @Schema(description = "是否计入外部收款")
    private Boolean financeCountable;

    @Schema(description = "订单/历史表可能落库的 pay_type 别名集合")
    private java.util.List<String> storageCodes;
}
