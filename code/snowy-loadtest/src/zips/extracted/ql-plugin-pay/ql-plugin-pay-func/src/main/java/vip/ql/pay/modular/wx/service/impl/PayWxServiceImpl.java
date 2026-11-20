/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.wx.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.math.Money;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.asymmetric.AsymmetricAlgorithm;
import cn.hutool.extra.qrcode.QrCodeUtil;
import cn.hutool.extra.qrcode.QrConfig;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyV3Response;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyV3Result;
import com.github.binarywang.wxpay.bean.notify.WxPayRefundNotifyV3Result;
import com.github.binarywang.wxpay.bean.request.*;
import com.github.binarywang.wxpay.bean.result.WxPayOrderQueryV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayRefundV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.v3.util.PemUtils;
import com.github.binarywang.wxpay.v3.util.SignUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import vip.ql.common.exception.CommonException;
import vip.ql.common.prop.CommonProperties;
import vip.ql.common.util.CommonIpAddressUtil;
import vip.ql.common.util.CommonResponseUtil;
import vip.ql.common.util.CommonServletUtil;
import vip.ql.pay.core.channel.PayChannelNotifyResult;
import vip.ql.pay.core.consts.PayOrderConstants;
import vip.ql.pay.core.enums.PayYesNoEnum;
import vip.ql.pay.core.util.PayNotifySecurityUtils;
import vip.ql.pay.core.wx.WxPayApi;
import vip.ql.pay.core.wx.WxPayApiConfigKit;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.enums.PayOrderPayPlatformEnum;
import vip.ql.pay.modular.order.enums.PayOrderPayStatusEnum;
import vip.ql.pay.modular.order.enums.PayOrderRefundStatusEnum;
import vip.ql.pay.modular.wx.support.WxRefundStatusMapper;
import vip.ql.pay.modular.order.service.PayOrderRefundService;
import vip.ql.pay.modular.order.service.PayOrderService;
import vip.ql.pay.modular.order.support.PayRefundApplyHelper;
import vip.ql.pay.modular.wx.param.PayWxCodePayParam;
import vip.ql.pay.modular.wx.param.PayWxH5Param;
import vip.ql.pay.modular.wx.param.PayWxJsParam;
import vip.ql.pay.modular.wx.param.PayWxQrParam;
import vip.ql.pay.modular.wx.service.PayWxService;
import vip.ql.ten.api.TenApi;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 微信支付Service接口实现类
 *
 * @author xuyuxiang
 **/
@Slf4j
@Service
public class PayWxServiceImpl implements PayWxService {

    /* 微信支付logo */
    private static final String WX_PAY_LOGO_BASE64 = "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";

    @Resource
    private CommonProperties commonProperties;

    @Resource
    private TenApi tenApi;

    @Resource
    private PayOrderService payOrderService;

    @Resource
    private PayOrderRefundService payOrderRefundService;

    @Resource
    private PayRefundApplyHelper payRefundApplyHelper;

    @Resource
    private ApplicationEventPublisher eventPublisher;

    /**
     * 微信支付回调：校验请求头签名后按商户单号同步订单。
     */
    @Override
    public String notifyUrl(String notifyData) {
        try {
            if(ObjectUtil.isEmpty(notifyData)) {
                return WxPayNotifyV3Response.fail("失败");
            }
            HttpServletRequest request = CommonServletUtil.getRequest();
            String timestamp = request.getHeader("wechatpay-timestamp");
            String nonce = request.getHeader("wechatpay-nonce");
            String signature = request.getHeader("wechatpay-signature");
            String serial = request.getHeader("wechatpay-serial");
            if(ObjectUtil.hasEmpty(timestamp, nonce, signature, serial)) {
                return WxPayNotifyV3Response.fail("失败");
            }
            SignatureHeader signatureHeader = new SignatureHeader(timestamp, nonce, signature, serial);
            WxPayNotifyV3Result wxPayNotifyV3Result = WxPayApi.me().parseOrderNotifyV3Result(notifyData, signatureHeader);
            String outTradeNo = wxPayNotifyV3Result.getResult().getOutTradeNo();
            PayOrder payOrder = payOrderService.getOne(new LambdaQueryWrapper<PayOrder>()
                    .eq(PayOrder::getOutTradeNo, outTradeNo));
            if(ObjectUtil.isNotEmpty(payOrder)) {
                this.doSyncForNotify(payOrder, wxPayNotifyV3Result);
            }
            return WxPayNotifyV3Response.success("成功");
        } catch (WxPayException e) {
            log.error(">>> 微信异步通知处理异常：", e);
            return WxPayNotifyV3Response.fail("失败");
        }
    }

    /**
     * 微信退款回调：只有 SUCCESS 记成功，PROCESSING 保持待处理，关闭和异常记失败。
     */
    @Override
    public String refundNotifyUrl(String notifyData) {
        try {
            if(ObjectUtil.isEmpty(notifyData)) {
                return WxPayNotifyV3Response.fail("失败");
            }
            HttpServletRequest request = CommonServletUtil.getRequest();
            String timestamp = request.getHeader("wechatpay-timestamp");
            String nonce = request.getHeader("wechatpay-nonce");
            String signature = request.getHeader("wechatpay-signature");
            String serial = request.getHeader("wechatpay-serial");
            if(ObjectUtil.hasEmpty(timestamp, nonce, signature, serial)) {
                return WxPayNotifyV3Response.fail("失败");
            }
            SignatureHeader signatureHeader = new SignatureHeader(timestamp, nonce, signature, serial);
            WxPayRefundNotifyV3Result wxPayRefundNotifyV3Result = WxPayApi.me().parseRefundNotifyV3Result(notifyData, signatureHeader);
            WxPayRefundNotifyV3Result.DecryptNotifyResult decryptNotifyResult = wxPayRefundNotifyV3Result.getResult();
            String localStatus = WxRefundStatusMapper.map(decryptNotifyResult.getRefundStatus());
            payOrderRefundService.updateRefundInfo(decryptNotifyResult.getOutRefundNo(), localStatus,
                    PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue().equals(localStatus)
                            ? DateUtil.parse(decryptNotifyResult.getSuccessTime()) : null);
            return WxPayNotifyV3Response.success("成功");
        } catch (WxPayException e) {
            log.error(">>> 微信异步通知处理异常：", e);
            return WxPayNotifyV3Response.fail("失败");
        }
    }

    @Override
    public String authUrl() {
        String authUrl = "https://open.weixin.qq.com/connect/oauth2/authorize?appid=" + WxPayApiConfigKit.getAppId() +
                "&redirect_uri=" + commonProperties.getBackendUrl() + "/pay/wx/authNotifyUrl&response_type=code" +
                "&scope=snsapi_userinfo&connect_redirect=1#wechat_redirect";
        return QrCodeUtil.generateAsBase64(authUrl, QrConfig.create().setWidth(200).setHeight(200).setRatio(4), "png",
                ImgUtil.toImage(WX_PAY_LOGO_BASE64));
    }

    @Override
    public void authNotifyUrl(String code) throws IOException {
        if(ObjectUtil.isEmpty(code)) {
            throw new CommonException("授权回调错误，未获取到code");
        }
        String result = HttpUtil.get("https://api.weixin.qq.com/sns/oauth2/access_token?appid=" +
                WxPayApiConfigKit.getAppId() + "&secret=" + WxPayApi.WX_WP_APP_SECRET + "&code=" + code +
                "&grant_type=authorization_code");
        JSONObject jsonObject = JSONUtil.parseObj(result);
        String openid = jsonObject.getStr("openid");
        HttpServletResponse response = CommonServletUtil.getResponse();
        if(ObjectUtil.isNotEmpty(openid)) {
            response.sendRedirect(commonProperties.getFrontUrl() + "/pay/sample/doJsPay?openid="+ openid + "&tenCode=" + tenApi.getCurrentTenCode());
        } else {
            CommonResponseUtil.renderError(response, "授权回调错误，未获取到openid");
        }
    }

    @Override
    public String accountQuery() {
        throw new CommonException("暂不支持微信商家账户余额查询");
    }

    @Override
    public void codePay(PayWxCodePayParam payWxCodePayParam) {
        String outTradeNo = String.valueOf(IdWorker.getId());
        PayOrder payOrder;
        try {
            WxPayMicropayRequest wxPayMicropayRequest = new WxPayMicropayRequest();
            wxPayMicropayRequest.setBody(PayOrderConstants.ORDER_SUBJECT);
            wxPayMicropayRequest.setOutTradeNo(outTradeNo);
            wxPayMicropayRequest.setTotalFee(PayOrderConstants.ORDER_TOTAL_AMOUNT_FEN);
            wxPayMicropayRequest.setSpbillCreateIp(CommonIpAddressUtil.getIp(CommonServletUtil.getRequest()));
            wxPayMicropayRequest.setAuthCode(payWxCodePayParam.getAuthCode());
            WxPayApi.me().micropay(wxPayMicropayRequest);
            // 查询订单
            payOrder = payOrderService.getOne(new LambdaQueryWrapper<PayOrder>().eq(PayOrder::getOutTradeNo, payWxCodePayParam.getOutTradeNo()));
            // 更新支付结果
            this.doSyncForTradeQuery(payOrder);
        } catch (WxPayException e) {
            throw new CommonException("微信付款码支付异常：{}", e.getErrCodeDes());
        }
    }

    @Override
    public String qrPay(PayWxQrParam payWxQrParam) {
        WxPayUnifiedOrderV3Result wxPayUnifiedOrderV3Result;
        try {
            WxPayUnifiedOrderV3Request wxPayUnifiedOrderV3Request = new WxPayUnifiedOrderV3Request();
            wxPayUnifiedOrderV3Request.setDescription(PayOrderConstants.ORDER_SUBJECT);
            wxPayUnifiedOrderV3Request.setOutTradeNo(payWxQrParam.getOutTradeNo());
            wxPayUnifiedOrderV3Request.setAmount(new WxPayUnifiedOrderV3Request.Amount().setTotal(PayOrderConstants.ORDER_TOTAL_AMOUNT_FEN));
            wxPayUnifiedOrderV3Request.setNotifyUrl(WxPayApiConfigKit.getWxPayConfig().getNotifyUrl());
            wxPayUnifiedOrderV3Result = WxPayApi.me().unifiedOrderV3(TradeTypeEnum.NATIVE, wxPayUnifiedOrderV3Request);
        } catch (WxPayException e) {
            throw new CommonException("微信扫码支付二维码创建异常：{}", e.getCustomErrorMsg());
        }
        return QrCodeUtil.generateAsBase64(wxPayUnifiedOrderV3Result.getCodeUrl(), QrConfig.create().setWidth(200)
                .setHeight(200).setRatio(4), "png", ImgUtil.toImage(WX_PAY_LOGO_BASE64));
    }

    /**
     * JSAPI 下单：金额取支付单，返回小程序调起支付的签名包。
     */
    @Override
    public JSONObject jsPay(PayWxJsParam payWxJsParam) {
        PayOrder payOrder = requireWxPayOrder(payWxJsParam.getOutTradeNo());
        int totalAmountFen = resolveOrderAmountFen(payOrder);
        WxPayUnifiedOrderV3Result wxPayUnifiedOrderV3Result;
        try {
            WxPayUnifiedOrderV3Request wxPayUnifiedOrderV3Request = new WxPayUnifiedOrderV3Request();
            wxPayUnifiedOrderV3Request.setDescription(
                    StrUtil.blankToDefault(payOrder.getSubject(), PayOrderConstants.ORDER_SUBJECT));
            wxPayUnifiedOrderV3Request.setOutTradeNo(payWxJsParam.getOutTradeNo());
            wxPayUnifiedOrderV3Request.setAmount(new WxPayUnifiedOrderV3Request.Amount().setTotal(totalAmountFen));
            wxPayUnifiedOrderV3Request.setPayer(new WxPayUnifiedOrderV3Request.Payer().setOpenid(payWxJsParam.getOpenid()));
            wxPayUnifiedOrderV3Request.setNotifyUrl(WxPayApiConfigKit.getWxPayConfig().getNotifyUrl());
            wxPayUnifiedOrderV3Result = WxPayApi.me().unifiedOrderV3(TradeTypeEnum.JSAPI, wxPayUnifiedOrderV3Request);
        } catch (WxPayException e) {
            throw new CommonException("微信JSAPI支付异常：{}", e.getCustomErrorMsg());
        }
        String appId = WxPayApiConfigKit.getAppId();
        String timeStamp = Convert.toStr(DateUtil.currentSeconds());
        String nonceStr = IdUtil.simpleUUID();
        String packageStr = "prepay_id=" + wxPayUnifiedOrderV3Result.getPrepayId();
        String toSignStr = appId + "\n" + timeStamp + "\n" + nonceStr + "\n" + packageStr + "\n";
        String paySign =  SignUtils.sign(toSignStr, PemUtils.loadPrivateKey(FileUtil
                .getInputStream(WxPayApiConfigKit.getWxPayConfig().getPrivateKeyPath())));
        return JSONUtil.createObj().set("appId", appId)
                .set("timeStamp", timeStamp)
                .set("nonceStr", nonceStr)
                .set("package", packageStr)
                .set("signType", AsymmetricAlgorithm.RSA)
                .set("paySign", paySign);
    }

    @Override
    public String resolveMiniProgramOpenId(String code) {
        if (StrUtil.isBlank(code)) {
            throw new CommonException("微信小程序登录code不能为空");
        }
        Map<String, Object> query = new HashMap<>();
        query.put("appid", WxPayApiConfigKit.getAppId());
        query.put("secret", WxPayApi.WX_WP_APP_SECRET);
        query.put("js_code", code);
        query.put("grant_type", "authorization_code");
        JSONObject response = JSONUtil.parseObj(HttpUtil.get("https://api.weixin.qq.com/sns/jscode2session", query));
        String openid = response.getStr("openid");
        if (StrUtil.isBlank(openid)) {
            log.warn(">>> 微信小程序code换取openid失败，errcode={}，errmsg={}",
                    response.getStr("errcode"), response.getStr("errmsg"));
            throw new CommonException("微信登录凭证无效或已过期");
        }
        return openid;
    }

    private PayOrder requireWxPayOrder(String outTradeNo) {
        PayOrder payOrder = payOrderService.queryByOutTradeNo(outTradeNo);
        if (ObjectUtil.isEmpty(payOrder)) {
            throw new CommonException("支付订单不存在");
        }
        if (!PayOrderPayPlatformEnum.WXPAY.getValue().equals(payOrder.getPayPlatform())) {
            throw new CommonException("支付订单不是微信支付订单");
        }
        return payOrder;
    }

    private int resolveOrderAmountFen(PayOrder payOrder) {
        try {
            BigDecimal amount = new BigDecimal(payOrder.getOrderAmount());
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new CommonException("支付金额必须大于0");
            }
            return amount.movePointRight(2).intValueExact();
        } catch (NumberFormatException | ArithmeticException e) {
            throw new CommonException("支付订单金额无效");
        }
    }

    @Override
    public String h5Pay(PayWxH5Param payWxH5Param) {
        PayOrder payOrder = requireWxPayOrder(payWxH5Param.getOutTradeNo());
        int totalAmountFen = resolveOrderAmountFen(payOrder);
        WxPayUnifiedOrderV3Result wxPayUnifiedOrderV3Result;
        try {
            WxPayUnifiedOrderV3Request wxPayUnifiedOrderV3Request = new WxPayUnifiedOrderV3Request();
            wxPayUnifiedOrderV3Request.setDescription(StrUtil.blankToDefault(payOrder.getSubject(), PayOrderConstants.ORDER_SUBJECT));
            wxPayUnifiedOrderV3Request.setOutTradeNo(payWxH5Param.getOutTradeNo());
            wxPayUnifiedOrderV3Request.setAmount(new WxPayUnifiedOrderV3Request.Amount().setTotal(totalAmountFen));
            wxPayUnifiedOrderV3Request.setSceneInfo(new WxPayUnifiedOrderV3Request.SceneInfo()
                    .setPayerClientIp(CommonIpAddressUtil.getIp(CommonServletUtil.getRequest()))
                    .setH5Info(new WxPayUnifiedOrderV3Request.H5Info().setType("Wap")));
            wxPayUnifiedOrderV3Request.setNotifyUrl(WxPayApiConfigKit.getWxPayConfig().getNotifyUrl());
            wxPayUnifiedOrderV3Result = WxPayApi.me().unifiedOrderV3(TradeTypeEnum.H5, wxPayUnifiedOrderV3Request);
        } catch (WxPayException e) {
            throw new CommonException("微信H5支付异常：{}", e.getCustomErrorMsg());
        }
        return wxPayUnifiedOrderV3Result.getH5Url();
    }

    @Override
    public JSONObject appPay(String outTradeNo) {
        PayOrder payOrder = requireWxPayOrder(outTradeNo);
        int totalAmountFen = resolveOrderAmountFen(payOrder);
        WxPayUnifiedOrderV3Result wxPayUnifiedOrderV3Result;
        try {
            WxPayUnifiedOrderV3Request wxPayUnifiedOrderV3Request = new WxPayUnifiedOrderV3Request();
            wxPayUnifiedOrderV3Request.setDescription(StrUtil.blankToDefault(payOrder.getSubject(), PayOrderConstants.ORDER_SUBJECT));
            wxPayUnifiedOrderV3Request.setOutTradeNo(outTradeNo);
            wxPayUnifiedOrderV3Request.setAmount(new WxPayUnifiedOrderV3Request.Amount().setTotal(totalAmountFen));
            wxPayUnifiedOrderV3Request.setNotifyUrl(WxPayApiConfigKit.getWxPayConfig().getNotifyUrl());
            wxPayUnifiedOrderV3Result = WxPayApi.me().unifiedOrderV3(TradeTypeEnum.APP, wxPayUnifiedOrderV3Request);
        } catch (WxPayException e) {
            throw new CommonException("微信APP支付异常：{}", e.getCustomErrorMsg());
        }
        String appId = WxPayApiConfigKit.getAppId();
        String timeStamp = Convert.toStr(DateUtil.currentSeconds());
        String nonceStr = IdUtil.simpleUUID();
        String prepayId = wxPayUnifiedOrderV3Result.getPrepayId();
        // APP 签名串：appId\ntimestamp\nnonceStr\nprepayId\n
        String toSignStr = appId + "\n" + timeStamp + "\n" + nonceStr + "\n" + prepayId + "\n";
        String paySign = SignUtils.sign(toSignStr, PemUtils.loadPrivateKey(FileUtil
                .getInputStream(WxPayApiConfigKit.getWxPayConfig().getPrivateKeyPath())));
        return JSONUtil.createObj()
                .set("appId", appId)
                .set("partnerId", WxPayApiConfigKit.getWxPayConfig().getMchId())
                .set("prepayId", prepayId)
                .set("package", "Sign=WXPay")
                .set("nonceStr", nonceStr)
                .set("timeStamp", timeStamp)
                .set("signType", "RSA")
                .set("paySign", paySign);
    }

    @Override
    public WxPayOrderQueryV3Result tradeQuery(String outTradeNo) {
        try {
            WxPayOrderQueryV3Request wxPayOrderQueryV3Request = new WxPayOrderQueryV3Request();
            wxPayOrderQueryV3Request.setOutTradeNo(outTradeNo);
            return WxPayApi.me().queryOrderV3(wxPayOrderQueryV3Request);
        } catch (WxPayException e) {
            log.error(">>> 微信交易查询异常：", e);
            return null;
        }
    }

    @Override
    public WxPayRefundQueryV3Result refundQuery(String outTradeNo, String outRequestNo) {
        try {
            WxPayRefundQueryV3Request wxPayRefundQueryV3Request = new WxPayRefundQueryV3Request();
            wxPayRefundQueryV3Request.setOutRefundNo(outRequestNo);
            return WxPayApi.me().refundQueryV3(wxPayRefundQueryV3Request);
        } catch (WxPayException e) {
            log.error(">>> 微信退款查询异常：", e);
            return null;
        }
    }

    @Override
    public void doRefund(PayOrder payOrder, String refundAmount) {
        payRefundApplyHelper.refund(payOrder, refundAmount, (refundNo, reqSnapshot, persistReq) -> {
            WxPayRefundV3Result wxPayRefundV3Result;
            WxPayRefundV3Request wxPayRefundV3Request = new WxPayRefundV3Request();
            try {
                wxPayRefundV3Request.setOutTradeNo(payOrder.getOutTradeNo());
                wxPayRefundV3Request.setOutRefundNo(refundNo);
                wxPayRefundV3Request.setAmount(new WxPayRefundV3Request.Amount()
                        .setTotal(new Money(payOrder.getOrderAmount()).multiply(100).getAmount().intValue())
                        .setCurrency(Money.DEFAULT_CURRENCY_CODE)
                        .setRefund(new Money(refundAmount).multiply(100).getAmount().intValue()));
                wxPayRefundV3Request.setNotifyUrl(WxPayApi.REFUND_NOTIFY_URL);
                persistReq.accept(JSONUtil.toJsonStr(wxPayRefundV3Request));
                wxPayRefundV3Result = WxPayApi.me().refundV3(wxPayRefundV3Request);
            } catch (WxPayException e) {
                throw new CommonException(e.getCustomErrorMsg());
            }
            PayRefundApplyHelper.ChannelRefundResult result = new PayRefundApplyHelper.ChannelRefundResult();
            result.tradeNo = wxPayRefundV3Result.getRefundId();
            result.reqRaw = JSONUtil.toJsonStr(wxPayRefundV3Request);
            result.respRaw = JSONUtil.toJsonStr(wxPayRefundV3Result);
            String localStatus = WxRefundStatusMapper.map(wxPayRefundV3Result.getStatus());
            if (PayOrderRefundStatusEnum.REFUND_SUCCESS.getValue().equals(localStatus)) {
                result.success = true;
            } else if (PayOrderRefundStatusEnum.REFUND_PENDING.getValue().equals(localStatus)) {
                result.pending = true;
            }
            return result;
        });
    }

    @Override
    public void doClose(PayOrder payOrder) {
        try {
            WxPayOrderCloseV3Request wxPayOrderCloseV3Request = new WxPayOrderCloseV3Request();
            wxPayOrderCloseV3Request.setOutTradeNo(payOrder.getOutTradeNo());
            WxPayApi.me().closeOrderV3(wxPayOrderCloseV3Request);
        } catch (WxPayException e) {
            throw new CommonException(e.getCustomErrorMsg());
        }
    }

    @Override
    public void doSyncForNotify(PayOrder payOrder, WxPayNotifyV3Result wxPayNotifyV3Result) {
        WxPayNotifyV3Result.DecryptNotifyResult wxPayNotifyV3ResultResult = wxPayNotifyV3Result.getResult();
        String tradeStatus = wxPayNotifyV3ResultResult.getTradeState();
        String tradeNo = wxPayNotifyV3ResultResult.getTransactionId();
        String payUserId = wxPayNotifyV3ResultResult.getPayer().getOpenid();
        String payAccount = wxPayNotifyV3ResultResult.getPayer().getOpenid();
        String payAmount = Convert.toStr(new Money(0, wxPayNotifyV3ResultResult.getAmount().getPayerTotal()).getAmount());
        String gmtPayment = wxPayNotifyV3ResultResult.getSuccessTime();
        DateTime payTime = null;
        if(ObjectUtil.isNotEmpty(gmtPayment)) {
            payTime = DateUtil.parse(gmtPayment);
        }
        this.updateOrderInfo(payOrder, tradeStatus, tradeNo, payAmount, payUserId, payAccount, payTime);
    }

    @Override
    public void doSyncForTradeQuery(PayOrder payOrder) {
        WxPayOrderQueryV3Result wxPayOrderQueryV3Result = this.tradeQuery(payOrder.getOutTradeNo());
        if(ObjectUtil.isNotEmpty(wxPayOrderQueryV3Result)) {
            if(ObjectUtil.isNotEmpty(wxPayOrderQueryV3Result.getSuccessTime())) {
                this.updateOrderInfo(payOrder, wxPayOrderQueryV3Result.getTradeState(),
                        wxPayOrderQueryV3Result.getTransactionId(), Convert.toStr(new Money(0, wxPayOrderQueryV3Result.getAmount().getPayerTotal()).getAmount()),
                        wxPayOrderQueryV3Result.getPayer().getOpenid(), wxPayOrderQueryV3Result.getPayer().getOpenid(), DateUtil.parse(wxPayOrderQueryV3Result.getSuccessTime()));
            }
        }
    }

    /**
     * 更新订单信息
     *
     * @author xuyuxiang
     * @date 2026/8/25 13:21
     */
    private void updateOrderInfo(PayOrder payOrder, String tradeStatus, String tradeNo, String payAmount, String payUserId,
                                 String payAccount, Date payTime) {
        boolean success = "SUCCESS".equals(tradeStatus);
        PayChannelNotifyResult notify = PayChannelNotifyResult.builder()
                .verified(true)
                .success(success)
                .outTradeNo(payOrder.getOutTradeNo())
                .tradeNo(tradeNo)
                .payAmount(payAmount)
                .payUserId(payUserId)
                .payStatus(tradeStatus)
                .payTime(payTime)
                .payPlatform(PayOrderPayPlatformEnum.WXPAY.getValue())
                .merchantId(payOrder.getMerchantId())
                .channelCode(payOrder.getChannelCode())
                .notifyEventId(payOrder.getOutTradeNo() + ":" + StrUtil.blankToDefault(tradeNo, tradeStatus))
                .rawBody("WXPAY_LEGACY")
                .notifyTimestamp(PayNotifySecurityUtils.nowEpochSeconds())
                .build();
        if (!payOrderService.applyPayNotify(notify)) {
            throw new CommonException("微信支付结果落库失败（金额校验或并发冲突）");
        }
        // 买家账号仍写在订单上（applyPayNotify 未覆盖 payAccount）
        if (StrUtil.isNotBlank(payAccount)) {
            PayOrder latest = payOrderService.getById(payOrder.getId());
            if (latest != null) {
                latest.setPayAccount(payAccount);
                payOrderService.updateById(latest);
            }
        }
    }
}
