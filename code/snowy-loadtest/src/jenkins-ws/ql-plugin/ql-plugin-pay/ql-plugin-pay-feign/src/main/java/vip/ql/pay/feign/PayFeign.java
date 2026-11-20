/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.common.consts.FeignConstant;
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

import java.util.List;

/**
 * 支付 Feign：order-app 等通过本接口访问 ql-pay-app 上的 PayApi。
 *
 * @author lyq
 */
@FeignClient(name = FeignConstant.PAY_APP, contextId = "PayFeign", primary = false)
public interface PayFeign extends PayApi {

    @Override
    @PostMapping("/feign/pay/wechatWebAuthorizeUrl")
    String wechatWebAuthorizeUrl(@RequestParam("redirectUrl") String redirectUrl, @RequestParam("state") String state);

    @Override
    @PostMapping("/feign/pay/exchangeWechatWebCode")
    String exchangeWechatWebCode(@RequestParam("code") String code);

    @Override
    @PostMapping("/feign/pay/resolvePayPlatform")
    PayResolveResult resolvePayPlatform(@RequestBody(required = false) PayResolveParam param);

    @Override
    @PostMapping("/feign/pay/createOrder")
    PayCreateResult createOrder(@RequestBody(required = false) PayCreateParam param);

    @Override
    @PostMapping("/feign/pay/queryStatus")
    PayStatusEnum queryStatus(@RequestParam(value = "outTradeNo", required = false) String outTradeNo);

    @Override
    @PostMapping("/feign/pay/listOutTradeNosByPayAccount")
    java.util.List<String> listOutTradeNosByPayAccount(
            @RequestParam(value = "payAccount", required = false) String payAccount);

    @Override
    @PostMapping("/feign/pay/getOrderInfo")
    PayOrderInfo getOrderInfo(@RequestParam(value = "outTradeNo", required = false) String outTradeNo);

    @Override
    @PostMapping("/feign/pay/mapPaidMerchantIds")
    java.util.Map<String, String> mapPaidMerchantIds(@RequestBody(required = false) java.util.List<String> outTradeNos);

    @Override
    @PostMapping("/feign/pay/refund")
    void refund(@RequestBody(required = false) PayRefundParam param);

    @Override
    @PostMapping("/feign/pay/listRefundOrders")
    List<PayRefundOrderInfo> listRefundOrders(
            @RequestParam(value = "outTradeNo", required = false) String outTradeNo);

    @Override
    @PostMapping("/feign/pay/preparePay")
    PayPrepareResult preparePay(@RequestParam(value = "outTradeNo", required = false) String outTradeNo,
                                @RequestBody(required = false) PayPrepareParam param);

    @Override
    @PostMapping("/feign/pay/syncPayStatus")
    PayStatusEnum syncPayStatus(@RequestParam(value = "outTradeNo", required = false) String outTradeNo);

    @Override
    @PostMapping("/feign/pay/close")
    void close(@RequestParam(value = "outTradeNo", required = false) String outTradeNo);

    @Override
    @PostMapping("/feign/pay/prepareWxJsPay")
    PayWxJsPayResult prepareWxJsPay(@RequestParam(value = "outTradeNo", required = false) String outTradeNo,
                                    @RequestParam(value = "code", required = false) String code);

    @Override
    @PostMapping("/feign/pay/syncWxPayStatus")
    PayStatusEnum syncWxPayStatus(@RequestParam(value = "outTradeNo", required = false) String outTradeNo);

    @Override
    @PostMapping("/feign/pay/alipayTransfer")
    PayAliTransferResult alipayTransfer(@RequestBody(required = false) PayAliTransferParam param);

    @Override
    @PostMapping("/feign/pay/alipayTransferQuery")
    PayAliTransferResult alipayTransferQuery(@RequestParam(value = "outBizNo", required = false) String outBizNo);
}
