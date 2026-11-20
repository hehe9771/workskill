/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.ali.service;

import com.alipay.api.response.AlipayTradeFastpayRefundQueryResponse;
import com.alipay.api.response.AlipayTradeQueryResponse;
import jakarta.servlet.http.HttpServletRequest;
import vip.ql.pay.api.pojo.PayAliTransferParam;
import vip.ql.pay.api.pojo.PayAliTransferResult;
import vip.ql.pay.modular.ali.param.PayAliCodePayParam;
import vip.ql.pay.modular.ali.param.PayAliPcParam;
import vip.ql.pay.modular.ali.param.PayAliQrParam;
import vip.ql.pay.modular.ali.param.PayAliWapParam;
import vip.ql.pay.modular.order.entity.PayOrder;

import java.util.Map;

/**
 * 支付宝Service接口
 *
 * @author xuyuxiang
 **/
public interface PayAliService {

    /**
     * 支付回调通知
     *
     * @author xuyuxiang
     * @date 2026/6/30 12:54
     **/
    String notifyUrl(HttpServletRequest request);

    /**
     * 单笔无密转账到支付宝登录号。
     */
    PayAliTransferResult transferToAccount(PayAliTransferParam param);

    /**
     * 按商户单号查询转账。没有这笔单返回 null。
     */
    PayAliTransferResult queryTransfer(String outBizNo);

    /**
     * 商家账户余额查询
     *
     * @author xuyuxiang
     * @date 2026/8/23 10:15
     **/
    String accountQuery();

    /**
     * 支付宝付款码支付
     *
     * @author xuyuxiang
     * @date 2026/7/18 11:42
     **/
    void codePay(PayAliCodePayParam payAliCodePayParam);

    /**
     * 支付宝扫码支付
     *
     * @author xuyuxiang
     * @date 2026/8/31 15:24
     **/
    String qrPay(PayAliQrParam payAliQrParam);

    /**
     * 支付宝PC支付
     *
     * @author xuyuxiang
     * @date 2026/6/7 14:51
     **/
    String pcPay(PayAliPcParam payAliPcParam);

    /**
     * 支付宝WAP支付
     *
     * @author xuyuxiang
     * @date 2026/6/5 18:30
     **/
    String wapPay(PayAliWapParam payAliWapParam);

    /**
     * 支付宝 APP 支付 orderStr
     */
    String appPay(String outTradeNo);

    /**
     * 交易查询
     *
     * @author xuyuxiang
     * @date 2026/7/28 14:45
     **/
    AlipayTradeQueryResponse tradeQuery(String outTradeNo);

    /**
     * 退款查询
     *
     * @author xuyuxiang
     * @date 2026/8/1 9:45
     **/
    AlipayTradeFastpayRefundQueryResponse refundQuery(String outTradeNo, String outRequestNo);

    /**
     * 执行退款
     *
     * @author xuyuxiang
     * @date 2026/7/1 11:51
     */
    void doRefund(PayOrder payOrder, String refundAmount);

    /**
     * 执行关闭
     *
     * @author xuyuxiang
     * @date 2026/6/17 9:51
     */
    void doClose(PayOrder payOrder);

    /**
     * 执行同步，用于异步通知
     *
     * @author xuyuxiang
     * @date 2026/6/21 9:36
     */
    void doSyncForNotify(PayOrder payOrder, Map<String, String> params);

    /**
     * 执行同步，用于主动查询
     *
     * @author xuyuxiang
     * @date 2026/8/27 17:30
     */
    void doSyncForTradeQuery(PayOrder payOrder);
}
