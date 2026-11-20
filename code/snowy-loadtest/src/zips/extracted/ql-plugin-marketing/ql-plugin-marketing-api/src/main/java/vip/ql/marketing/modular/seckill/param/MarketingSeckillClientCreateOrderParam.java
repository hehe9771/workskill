/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * C端秒杀下单参数
 **/
@Getter
@Setter
public class MarketingSeckillClientCreateOrderParam {

    @NotNull(message = "addressId不能为空")
    private Long addressId;

    @NotNull(message = "seckillProductId不能为空")
    private Long seckillProductId;

    @NotNull(message = "seckillSkuId不能为空")
    private Long seckillSkuId;

    @NotNull(message = "quantity不能为空")
    @Min(value = 1, message = "quantity最小为1")
    private Integer quantity;

    @Schema(description = "当前秒杀场次ID")
    private Long timeSlotId;

    @Schema(description = "支付平台")
    private String payPlatform;

    @Schema(description = "配送方式")
    private String deliveryType;

    @Schema(description = "同城配送站")
    private Long stationId;

    private String buyerRemark;
}
