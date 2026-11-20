/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api.context;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import vip.ql.pay.api.PayApi;
import vip.ql.pay.api.enums.PayStatusEnum;
import vip.ql.pay.api.pojo.PayAliTransferParam;
import vip.ql.pay.api.pojo.PayAliTransferResult;
import vip.ql.pay.api.pojo.PayCreateParam;
import vip.ql.pay.api.pojo.PayCreateResult;
import vip.ql.pay.api.pojo.PayOrderInfo;
import vip.ql.pay.api.pojo.PayPrepareParam;
import vip.ql.pay.api.pojo.PayPrepareResult;
import vip.ql.pay.api.pojo.PayRefundOrderInfo;
import vip.ql.pay.api.pojo.PayRefundParam;
import vip.ql.pay.api.pojo.PayResolveParam;
import vip.ql.pay.api.pojo.PayResolveResult;
import vip.ql.pay.api.pojo.PayWxJsPayResult;
import vip.ql.pay.feign.PayFeign;

/**
 * PayApi 上下文：非 pay-app 进程内通过 Feign 访问 ql-pay-app。
 * @Primary：PayFeign 亦实现 PayApi 且默认可能参与注入，须优先本 ContextBean。
 *
 * @author lyq
 */
@Component
@Primary
@RequiredArgsConstructor
@ConditionalOnMissingBean(name = "payApiProvider")
public class PayApiContextBean implements PayApi {

    @Override public String wechatWebAuthorizeUrl(String redirectUrl, String state) { return payFeign.wechatWebAuthorizeUrl(redirectUrl, state); }
    @Override public String exchangeWechatWebCode(String code) { return payFeign.exchangeWechatWebCode(code); }

    private final PayFeign payFeign;

    @Override
    public PayResolveResult resolvePayPlatform(PayResolveParam param) {
        return payFeign.resolvePayPlatform(param);
    }

    @Override
    public PayCreateResult createOrder(PayCreateParam param) {
        return payFeign.createOrder(param);
    }

    @Override
    public PayStatusEnum queryStatus(String outTradeNo) {
        return payFeign.queryStatus(outTradeNo);
    }

    @Override
    public java.util.List<String> listOutTradeNosByPayAccount(String payAccount) {
        return payFeign.listOutTradeNosByPayAccount(payAccount);
    }

    @Override
    public PayOrderInfo getOrderInfo(String outTradeNo) {
        return payFeign.getOrderInfo(outTradeNo);
    }

    @Override
    public java.util.Map<String, String> mapPaidMerchantIds(java.util.List<String> outTradeNos) {
        return payFeign.mapPaidMerchantIds(outTradeNos);
    }

    @Override
    public void refund(PayRefundParam param) {
        payFeign.refund(param);
    }

    @Override
    public java.util.List<PayRefundOrderInfo> listRefundOrders(String outTradeNo) {
        return payFeign.listRefundOrders(outTradeNo);
    }

    @Override
    public PayPrepareResult preparePay(String outTradeNo, PayPrepareParam param) {
        return payFeign.preparePay(outTradeNo, param);
    }

    @Override
    public PayStatusEnum syncPayStatus(String outTradeNo) {
        return payFeign.syncPayStatus(outTradeNo);
    }

    @Override
    public void close(String outTradeNo) {
        payFeign.close(outTradeNo);
    }

    @Override
    public PayWxJsPayResult prepareWxJsPay(String outTradeNo, String code) {
        return payFeign.prepareWxJsPay(outTradeNo, code);
    }

    @Override
    public PayStatusEnum syncWxPayStatus(String outTradeNo) {
        return payFeign.syncWxPayStatus(outTradeNo);
    }

    @Override
    public PayAliTransferResult alipayTransfer(PayAliTransferParam param) {
        return payFeign.alipayTransfer(param);
    }

    @Override
    public PayAliTransferResult alipayTransferQuery(String outBizNo) {
        return payFeign.alipayTransferQuery(outBizNo);
    }
}
