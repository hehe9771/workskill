/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * C端礼品卡领取参数
 **/
@Getter
@Setter
public class MarketingGiftcardClientReceiveParam {

    private String cardNumber;

    private String cardPassword;

    /** 任选N件时用户选择的商品，固定套餐可不传 */
    private List<MarketingGiftcardProductParam> productList;

    @Schema(description = "收货地址ID，兑换卡必填")
    private Long addressId;

    @Schema(description = "支付平台")
    private String payPlatform;

    @Schema(description = "配送方式")
    private String deliveryType;

    @Schema(description = "同城配送站")
    private Long stationId;
}
