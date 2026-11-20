/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 创建支付订单参数
 *
 * @author yubaoshan
 **/
@Getter
@Setter
public class PayCreateParam {

    @Schema(description = "商户订单号；可选，不传则由 pay 插件自动生成。业务方传入时用于关联自有业务单")
    private String outTradeNo;

    @Schema(description = "订单标题，如：xxx商品支付")
    @NotBlank(message = "subject不能为空")
    private String subject;

    @Schema(description = "订单描述")
    private String body;

    @Schema(description = "订单金额，单位元，字符串类型，如 0.01")
    @NotBlank(message = "orderAmount不能为空")
    private String orderAmount;

    @Schema(description = "支付平台，见 PayPlatformEnum")
    @NotBlank(message = "payPlatform不能为空")
    private String payPlatform;

    @Schema(description = "支付来源：wx/mp/h5/android/ios/zfb")
    private String paySource;

    @Schema(description = "买家 openId / buyerId")
    private String openId;

    @Schema(description = "支付用户ID（余额支付等站内通道必填；第三方可用 openId）")
    private String payUserId;

    @Schema(description = "业务订单ID（余额支付记账用：商城为 shop_order.id，订金等为业务单 id）")
    private String bizOrderId;

    @Schema(description = "客户端 IP")
    private String clientIp;

    @Schema(description = "通道提示编码，可选，用于路由指定商户/插件")
    private String channelHint;

    @Schema(description = "路由规则ID；可选，由支付平台解析结果回传")
    private Long routeRuleId;

    @Schema(description = "支付商户ID；可选，由支付平台解析结果回传")
    private Long payMerchantId;
}
