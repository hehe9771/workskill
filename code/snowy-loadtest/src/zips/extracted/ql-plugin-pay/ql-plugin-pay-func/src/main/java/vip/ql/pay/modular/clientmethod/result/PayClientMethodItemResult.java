/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.clientmethod.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * C端可选支付方式。
 */
@Getter
@Setter
public class PayClientMethodItemResult {

    @Schema(description = "支付方式编码")
    private String value;

    @Schema(description = "支付方式名称")
    private String label;

    @Schema(description = "支付方式分组")
    private String group;

    @Schema(description = "是否可参与余额组合")
    private Boolean combinable;
}
