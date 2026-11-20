/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.feign.provider;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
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

import java.util.List;

/**
 * 支付 Feign 服务端（部署于 ql-pay-app）。
 * 必须按名称注入本地 payApiProvider：PayFeign 继承 PayApi，裸注入 PayApi 会拿到 Feign 代理，
 * 形成本机自调用死循环并拖垮 Tomcat 线程池（表现为 /order/client/pay 超时）。
 *
 * @author lyq
 */
@RestController
public class PayFeignProvider implements PayFeign {

    @Override public String wechatWebAuthorizeUrl(String redirectUrl, String state) { return payApi.wechatWebAuthorizeUrl(redirectUrl, state); }
    @Override public String exchangeWechatWebCode(String code) { return payApi.exchangeWechatWebCode(code); }

    @Resource(name = "payApiProvider")
    private PayApi payApi;

    @Override
    public PayResolveResult resolvePayPlatform(PayResolveParam param) {
        return payApi.resolvePayPlatform(param);
    }

    @Override
    public PayCreateResult createOrder(PayCreateParam param) {
        return payApi.createOrder(param);
    }

    @Override
    public PayStatusEnum queryStatus(String outTradeNo) {
        return payApi.queryStatus(outTradeNo);
    }

    @Override
    public java.util.List<String> listOutTradeNosByPayAccount(String payAccount) {
        return payApi.listOutTradeNosByPayAccount(payAccount);
    }

    @Override
    public PayOrderInfo getOrderInfo(String outTradeNo) {
        return payApi.getOrderInfo(outTradeNo);
    }

    @Override
    public java.util.Map<String, String> mapPaidMerchantIds(java.util.List<String> outTradeNos) {
        return payApi.mapPaidMerchantIds(outTradeNos);
    }

    @Override
    public void refund(PayRefundParam param) {
        payApi.refund(param);
    }

    @Override
    public List<PayRefundOrderInfo> listRefundOrders(String outTradeNo) {
        return payApi.listRefundOrders(outTradeNo);
    }

    @Override
    public PayPrepareResult preparePay(String outTradeNo, PayPrepareParam param) {
        return payApi.preparePay(outTradeNo, param);
    }

    @Override
    public PayStatusEnum syncPayStatus(String outTradeNo) {
        return payApi.syncPayStatus(outTradeNo);
    }

    @Override
    public void close(String outTradeNo) {
        payApi.close(outTradeNo);
    }

    @Override
    public PayWxJsPayResult prepareWxJsPay(String outTradeNo, String code) {
        return payApi.prepareWxJsPay(outTradeNo, code);
    }

    @Override
    public PayStatusEnum syncWxPayStatus(String outTradeNo) {
        return payApi.syncWxPayStatus(outTradeNo);
    }

    @Override
    public PayAliTransferResult alipayTransfer(PayAliTransferParam param) {
        return payApi.alipayTransfer(param);
    }

    @Override
    public PayAliTransferResult alipayTransferQuery(String outBizNo) {
        return payApi.alipayTransferQuery(outBizNo);
    }
}
