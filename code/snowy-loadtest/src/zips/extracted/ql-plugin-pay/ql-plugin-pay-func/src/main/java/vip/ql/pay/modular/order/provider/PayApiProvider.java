/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.provider;

import cn.hutool.core.util.ObjectUtil;
import com.ijpay.alipay.AliPayApiConfigKit;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import vip.ql.common.degrade.CommonExternalCallGuard;
import vip.ql.common.degrade.QlDegradeProperties;
import vip.ql.common.exception.CommonException;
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
import vip.ql.pay.api.support.WxTransactionIds;
import vip.ql.pay.core.config.PayConfigure;
import vip.ql.pay.modular.ali.service.PayAliService;
import vip.ql.pay.modular.channel.dto.PayRouteResult;
import vip.ql.pay.modular.channel.entity.PayMerchant;
import vip.ql.pay.modular.channel.service.PayChannelRoutingService;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.entity.PayOrderRefund;
import vip.ql.pay.modular.order.enums.PayOrderRefundStatusEnum;
import vip.ql.pay.modular.order.param.PayOrderRefundParam;
import vip.ql.pay.modular.order.service.PayOrderRefundService;
import vip.ql.pay.modular.order.service.PayOrderService;

import java.util.List;

/**
 * 支付Api接口实现类
 */
/**
 * 本进程 PayApi 实现。须 @Primary：PayFeign 也 extends PayApi，避免 Provider/业务注入到 Feign 代理导致自调用死循环。
 *
 * @author lyq
 */
@Service
@Primary
public class PayApiProvider implements PayApi {

    @Override
    public String wechatWebAuthorizeUrl(String redirectUrl, String state) {
        String appId = PayConfigure.getWxAppId();
        if (cn.hutool.core.util.StrUtil.isBlank(appId)) throw new CommonException("微信公众号 AppID 未配置");
        return "https://open.weixin.qq.com/connect/oauth2/authorize?appid=" + encode(appId)
                + "&redirect_uri=" + encode(redirectUrl) + "&response_type=code&scope=snsapi_base&state=" + encode(state) + "#wechat_redirect";
    }

    @Override
    public String exchangeWechatWebCode(String code) {
        if (cn.hutool.core.util.StrUtil.isBlank(code)) throw new CommonException("微信授权 code 不能为空");
        String appId = PayConfigure.getWxAppId();
        String secret = cn.hutool.extra.spring.SpringUtil.getBean(vip.ql.dev.api.DevConfigApi.class).getValueByKey("QL_PAY_WX_APP_SECRET");
        if (cn.hutool.core.util.StrUtil.hasBlank(appId, secret)) throw new CommonException("微信公众号授权配置不完整");
        String response = cn.hutool.http.HttpUtil.get("https://api.weixin.qq.com/sns/oauth2/access_token?appid=" + encode(appId)
                + "&secret=" + encode(secret) + "&code=" + encode(code) + "&grant_type=authorization_code", 10000);
        cn.hutool.json.JSONObject result = cn.hutool.json.JSONUtil.parseObj(response);
        String openId = result.getStr("openid");
        if (cn.hutool.core.util.StrUtil.isBlank(openId) || result.getInt("errcode", 0) != 0)
            throw new CommonException("微信网页授权失效，请重新授权");
        return openId;
    }

    private static String encode(String value) {
        return java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8);
    }

    @Resource
    private PayOrderService payOrderService;

    @Resource
    private PayOrderRefundService payOrderRefundService;

    @Resource
    private CommonExternalCallGuard externalCallGuard;

    @Resource
    private QlDegradeProperties degradeProperties;

    @Resource
    private PayChannelRoutingService routingService;

    @Resource
    private PayAliService payAliService;

    @Override
    public PayResolveResult resolvePayPlatform(PayResolveParam param) {
        PayRouteResult route = routingService.routeForMethod(
                param.getPayMethod(),
                param.getPayScene(),
                new java.math.BigDecimal(param.getOrderAmount()),
                param.getPayPlatform(),
                param.getUserCohort(),
                param.getOrderKind());
        PayMerchant merchant = route.getMerchant();
        PayResolveResult result = new PayResolveResult();
        result.setPayPlatform(route.getPayPlatform());
        result.setPluginCode(route.getPluginCode());
        result.setRouteRuleId(route.getRuleId());
        result.setPayMerchantId(merchant.getId());
        result.setMchId(merchant.getMchId());
        result.setFeeRate(route.getFeeRate());
        return result;
    }

    @Override
    public PayCreateResult createOrder(PayCreateParam param) {
        PayOrder payOrder = payOrderService.createOrderByApi(param);
        PayCreateResult result = new PayCreateResult();
        result.setId(payOrder.getId());
        result.setOutTradeNo(payOrder.getOutTradeNo());
        return result;
    }

    @Override
    public PayStatusEnum queryStatus(String outTradeNo) {
        PayOrder payOrder = payOrderService.queryByOutTradeNo(outTradeNo);
        return payOrderService.mapToApiStatus(payOrder);
    }

    @Override
    public java.util.List<String> listOutTradeNosByPayAccount(String payAccount) {
        return payOrderService.listOutTradeNosByPayAccount(payAccount);
    }

    @Override
    public PayOrderInfo getOrderInfo(String outTradeNo) {
        PayOrder payOrder = payOrderService.queryByOutTradeNo(outTradeNo);
        if (ObjectUtil.isEmpty(payOrder)) {
            return null;
        }
        PayOrderInfo info = new PayOrderInfo();
        info.setOutTradeNo(payOrder.getOutTradeNo());
        info.setTradeNo(payOrder.getTradeNo());
        info.setSubject(payOrder.getSubject());
        info.setOrderAmount(payOrder.getOrderAmount());
        info.setPayAmount(payOrder.getPayAmount());
        info.setPayUserId(payOrder.getPayUserId());
        info.setPayPlatform(payOrder.getPayPlatform());
        info.setPayMerchantId(payOrder.getPayMerchantId());
        info.setPayStatus(payOrderService.mapToApiStatus(payOrder));
        info.setPayTime(payOrder.getPayTime());
        info.setHasRefund(payOrder.getHasRefund());
        info.setRefundedAmount(payOrderRefundService.sumActiveRefund(payOrder.getId()));
        info.setFeeRate(payOrder.getFeeRate());
        info.setChannelCode(payOrder.getChannelCode());
        info.setPaySource(payOrder.getPaySource());
        info.setWxTransactionId(WxTransactionIds.resolve(
                payOrder.getPayPlatform(), payOrder.getTradeNo(), payOrder.getNotifyRaw()));
        info.setThirdTradeNo(payOrder.getThirdTradeNo());
        return info;
    }

    @Override
    public java.util.Map<String, String> mapPaidMerchantIds(java.util.List<String> outTradeNos) {
        return payOrderService.mapPaidMerchantIds(outTradeNos);
    }

    @Override
    public void refund(PayRefundParam param) {
        PayOrder payOrder = payOrderService.queryByOutTradeNo(param.getOutTradeNo());
        if (ObjectUtil.isEmpty(payOrder)) {
            throw new CommonException("订单不存在，outTradeNo值为：{}", param.getOutTradeNo());
        }
        PayOrderRefundParam refundParam = new PayOrderRefundParam();
        refundParam.setId(payOrder.getId());
        refundParam.setRefundAmount(param.getRefundAmount());
        refundParam.setOutRefundNo(param.getOutRefundNo());
        payOrderService.doRefund(refundParam);
    }

    @Override
    public List<PayRefundOrderInfo> listRefundOrders(String outTradeNo) {
        List<PayOrderRefund> refunds = payOrderService.syncAndListRefundsByOutTradeNo(outTradeNo);
        if (refunds == null) {
            return null;
        }
        return refunds.stream().map(item -> {
            PayRefundOrderInfo info = new PayRefundOrderInfo();
            info.setRefundNo(item.getRefundNo());
            info.setOutTradeNo(item.getOutTradeNo());
            info.setRefundAmount(item.getRefundAmount());
            info.setRefundStatus(item.getRefundStatus());
            info.setRefundTime(item.getRefundTime());
            info.setCreateTime(item.getCreateTime());
            return info;
        }).toList();
    }

    @Override
    public PayPrepareResult preparePay(String outTradeNo, PayPrepareParam param) {
        return payOrderService.preparePay(outTradeNo, param);
    }

    @Override
    public PayStatusEnum syncPayStatus(String outTradeNo) {
        final PayOrder order = requirePayOrder(outTradeNo);
        if (PayStatusEnum.PAID.equals(payOrderService.mapToApiStatus(order))) {
            return PayStatusEnum.PAID;
        }
        try {
            externalCallGuard.assertRateLimit("pay:sync:" + outTradeNo, degradeProperties.getPaySyncMaxQpsPerOrder());
            externalCallGuard.execute(
                    "pay:sync:" + order.getPayPlatform(),
                    20,
                    5,
                    java.time.Duration.ofSeconds(30),
                    () -> payOrderService.syncPayStatus(outTradeNo),
                    () -> payOrderService.mapToApiStatus(order)
            );
        } catch (CommonException ex) {
            return payOrderService.mapToApiStatus(order);
        }
        return payOrderService.mapToApiStatus(requirePayOrder(outTradeNo));
    }

    @Override
    public void close(String outTradeNo) {
        payOrderService.closeByOutTradeNo(outTradeNo);
    }

    @Override
    @Deprecated
    public PayWxJsPayResult prepareWxJsPay(String outTradeNo, String code) {
        PayPrepareParam param = new PayPrepareParam();
        param.setCode(code);
        param.setPaySource("wx");
        param.setTradeType("JSAPI");
        PayPrepareResult prepared = preparePay(outTradeNo, param);
        PayWxJsPayResult result = new PayWxJsPayResult();
        result.setPaid(Boolean.TRUE.equals(prepared.getPaid()));
        result.setAppId(prepared.getAppId());
        result.setTimeStamp(prepared.getTimeStamp());
        result.setNonceStr(prepared.getNonceStr());
        result.setPackageValue(prepared.getPackageValue());
        result.setSignType(prepared.getSignType());
        result.setPaySign(prepared.getPaySign());
        return result;
    }

    @Override
    @Deprecated
    public PayStatusEnum syncWxPayStatus(String outTradeNo) {
        return syncPayStatus(outTradeNo);
    }

    @Override
    public PayAliTransferResult alipayTransfer(PayAliTransferParam param) {
        AliPayApiConfigKit.setThreadLocalAliPayApiConfig(PayConfigure.getAliPayApiConfig());
        return payAliService.transferToAccount(param);
    }

    @Override
    public PayAliTransferResult alipayTransferQuery(String outBizNo) {
        AliPayApiConfigKit.setThreadLocalAliPayApiConfig(PayConfigure.getAliPayApiConfig());
        return payAliService.queryTransfer(outBizNo);
    }

    private PayOrder requirePayOrder(String outTradeNo) {
        PayOrder payOrder = payOrderService.queryByOutTradeNo(outTradeNo);
        if (ObjectUtil.isEmpty(payOrder)) {
            throw new CommonException("支付订单不存在");
        }
        return payOrder;
    }
}
