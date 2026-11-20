/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.channel;

import lombok.Builder;
import lombok.Getter;
import vip.ql.pay.api.pojo.PayPrepareResult;

/**
 * 通道调起支付结果
 */
@Getter
@Builder
public class PayChannelPayResult {

    private Boolean paid;
    private String invokeType;
    private String appId;
    private String partnerId;
    private String prepayId;
    private String timeStamp;
    private String nonceStr;
    private String packageValue;
    private String signType;
    private String paySign;
    private String payUrl;
    private String formHtml;
    private String rawBody;
    /** 发给通道的请求报文 */
    private String requestBody;
    private String thirdTradeNo;
    private String channelCode;
    private String merchantId;

    public PayPrepareResult toPrepareResult(String payPlatform) {
        PayPrepareResult result = new PayPrepareResult();
        result.setPaid(Boolean.TRUE.equals(paid));
        result.setPayPlatform(payPlatform);
        result.setInvokeType(invokeType);
        result.setAppId(appId);
        result.setPartnerId(partnerId);
        result.setPrepayId(prepayId);
        result.setTimeStamp(timeStamp);
        result.setNonceStr(nonceStr);
        result.setPackageValue(packageValue);
        result.setSignType(signType);
        result.setPaySign(paySign);
        result.setPayUrl(payUrl);
        result.setFormHtml(formHtml);
        result.setRawBody(rawBody);
        result.setThirdTradeNo(thirdTradeNo);
        return result;
    }
}
