/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 统一调起支付结果
 */
@Getter
@Setter
public class PayPrepareResult {

    @Schema(description = "是否已支付")
    private Boolean paid;

    @Schema(description = "支付正在拉起，短时间内不要重复发起")
    private Boolean launching;

    @Schema(description = "支付平台")
    private String payPlatform;

    @Schema(description = "调起类型：JSAPI/H5/APP/NATIVE/FORM/REDIRECT")
    private String invokeType;

    @Schema(description = "微信/乐刷等 JSAPI appId")
    private String appId;

    /** 微信 APP 原生支付所需的商户号与预支付交易会话标识。 */
    private String partnerId;

    private String prepayId;

    private String timeStamp;

    private String nonceStr;

    private String packageValue;

    private String signType;

    private String paySign;

    @Schema(description = "H5/扫码/跳转类支付链接或二维码内容")
    private String payUrl;

    @Schema(description = "表单 HTML（如支付宝 PC）")
    private String formHtml;

    @Schema(description = "通道原始响应 JSON")
    private String rawBody;

    @Schema(description = "通道跟踪号")
    private String thirdTradeNo;
}
