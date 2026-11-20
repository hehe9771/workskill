/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 支付平台路由结果
 *
 * @author lyq
 */
@Getter
@Setter
public class PayResolveResult {

    @Schema(description = "选定的支付平台")
    private String payPlatform;

    @Schema(description = "支付插件编码")
    private String pluginCode;

    @Schema(description = "命中的路由规则ID")
    private Long routeRuleId;

    @Schema(description = "选定的支付商户ID")
    private Long payMerchantId;

    @Schema(description = "通道商户号")
    private String mchId;

    @Schema(description = "手续费率（百分数）")
    private BigDecimal feeRate;
}
