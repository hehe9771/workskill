/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * C端礼品卡领取结果
 **/
@Getter
@Setter
public class MarketingGiftcardClientReceiveResult {

    @Schema(description = "领取类型 BALANCE/EXCHANGE")
    private String receiveType;

    @Schema(description = "提示信息")
    private String message;

    @Schema(description = "兑换订单ID")
    private Long orderId;

    @Schema(description = "兑换订单号")
    private String orderNo;

    @Schema(description = "待支付金额（含运费）")
    private BigDecimal payAmount;
}
