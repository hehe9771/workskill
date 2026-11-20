/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.clientmethod.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * C端场景可用支付方式结果。
 */
@Getter
@Setter
public class PayClientMethodsResult {

    @Schema(description = "支付场景")
    private String scene;

    @Schema(description = "该场景是否支持余额组合")
    private Boolean balanceCombinable;

    @Schema(description = "可用支付方式")
    private List<PayClientMethodItemResult> methods;
}
