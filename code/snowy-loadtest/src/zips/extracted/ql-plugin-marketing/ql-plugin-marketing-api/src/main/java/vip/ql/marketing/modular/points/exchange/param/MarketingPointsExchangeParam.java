/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.exchange.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * C端积分兑换预览/下单参数
 */
@Getter
@Setter
public class MarketingPointsExchangeParam {

    @Schema(description = "积分商品ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "pointsProductId不能为空")
    private Long pointsProductId;

    @Schema(description = "收货地址ID（快递发货必填）")
    private Long addressId;

    @Schema(description = "配送方式：10商城配送（运费模板计费）/50同城配送（免运费，须选配送站），默认10")
    private String deliveryType;

    @Schema(description = "同城配送时的配送站ID（deliveryType=50必填）")
    private Long stationId;

    @Schema(description = "买家留言")
    private String buyerRemark;
}
