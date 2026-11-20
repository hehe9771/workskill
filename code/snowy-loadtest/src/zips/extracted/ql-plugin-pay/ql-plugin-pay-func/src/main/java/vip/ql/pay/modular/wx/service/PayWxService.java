/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.wx.service;

import cn.hutool.json.JSONObject;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayOrderQueryV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryV3Result;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.wx.param.PayWxCodePayParam;
import vip.ql.pay.modular.wx.param.PayWxH5Param;
import vip.ql.pay.modular.wx.param.PayWxJsParam;
import vip.ql.pay.modular.wx.param.PayWxQrParam;

import java.io.IOException;

/**
 * 微信支付Service接口
 *
 * @author xuyuxiang
 **/
public interface PayWxService {

    /**
     * 支付回调通知
     *
     * @author xuyuxiang
     * @date 2026/7/10 9:42
     **/
    String notifyUrl(String notifyData);

    /**
     * 退款回调通知
     *
     * @author xuyuxiang
     * @date 2026/6/12 10:12
     **/
    String refundNotifyUrl(String notifyData);

    /**
     * 获取授权地址
     *
     * @author xuyuxiang
     * @date 2026/7/11 12:06
     **/
    String authUrl();

    /**
     * 授权回调通知
     *
     * @author xuyuxiang
     * @date 2026/7/23 17:06
     **/
    void authNotifyUrl(String code) throws IOException;

    /**
     * 商家账户余额查询
     *
     * @author xuyuxiang
     * @date 2026/7/14 9:51
     **/
    String accountQuery();

    /**
     * 微信付款码支付
     *
     * @author xuyuxiang
     * @date 2026/6/11 18:21
     **/
    void codePay(PayWxCodePayParam payWxCodePayParam);

    /**
     * 微信扫码支付
     *
     * @author xuyuxiang
     * @date 2026/8/13 16:18
     **/
    String qrPay(PayWxQrParam payWxQrParam);

    /**
     * 微信JSAPI支付
     *
     * @author xuyuxiang
     * @date 2026/8/23 14:54
     **/
    JSONObject jsPay(PayWxJsParam payWxJsParam);

    /**
     * 使用微信小程序登录 code 换取 openid。
     */
    String resolveMiniProgramOpenId(String code);

    /**
     * 微信H5支付
     *
     * @author xuyuxiang
     * @date 2026/8/27 15:21
     **/
    String h5Pay(PayWxH5Param payWxH5Param);

    /**
     * 微信 APP 支付调起参数
     */
    JSONObject appPay(String outTradeNo);

    /**
     * 交易查询
     *
     * @author xuyuxiang
     * @date 2026/7/15 10:21
     **/
    WxPayOrderQueryV3Result tradeQuery(String outTradeNo);

    /**
     * 退款查询
     *
     * @author xuyuxiang
     * @date 2026/6/27 17:18
     **/
    WxPayRefundQueryV3Result refundQuery(String outTradeNo, String outRequestNo);

    /**
     * 执行退款
     *
     * @author xuyuxiang
     * @date 2026/7/12 10:24
     */
    void doRefund(PayOrder payOrder, String refundAmount);

    /**
     * 执行关闭
     *
     * @author xuyuxiang
     * @date 2026/6/15 14:27
     */
    void doClose(PayOrder payOrder);

    /**
     * 执行同步，用于异步通知
     *
     * @author xuyuxiang
     * @date 2026/8/4 14:24
     */
    void doSyncForNotify(PayOrder payOrder, WxPayNotifyV3Result wxPayNotifyV3Result);

    /**
     * 执行同步，用于主动查询
     *
     * @author xuyuxiang
     * @date 2026/7/18 15:48
     */
    void doSyncForTradeQuery(PayOrder payOrder);
}
