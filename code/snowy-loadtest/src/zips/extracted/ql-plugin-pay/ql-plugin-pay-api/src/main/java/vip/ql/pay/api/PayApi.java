/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api;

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
import java.util.Map;

/**
 * 支付Api接口，提供给其他插件调用
 * 业务插件只需依赖 ql-plugin-pay-api，禁止直接依赖 ql-plugin-pay
 *
 * @author yubaoshan
 **/
public interface PayApi {

    /** 公众号静默授权地址；调用方必须校验 redirectUrl 并绑定、验证一次性 state。 */
    String wechatWebAuthorizeUrl(String redirectUrl, String state);

    /** 公众号网页授权 code 换取 openId，不接受小程序 code。 */
    String exchangeWechatWebCode(String code);

    /**
     * 按支付方式、场景与金额解析支付平台
     */
    PayResolveResult resolvePayPlatform(PayResolveParam param);

    /**
     * 创建支付订单（业务方调用入口）
     */
    PayCreateResult createOrder(PayCreateParam param);

    /**
     * 按商户单号查询支付状态（对外简化枚举）
     */
    PayStatusEnum queryStatus(String outTradeNo);

    /**
     * 按买家支付账号精确查询商户单号（同支付账户订单）。
     */
    List<String> listOutTradeNosByPayAccount(String payAccount);

    /**
     * 按商户单号获取支付订单只读视图
     */
    PayOrderInfo getOrderInfo(String outTradeNo);

    /**
     * 按商户单号批量取已支付订单的通道子商户号。未支付、已关闭或没有子商户号的单号不出现在结果里。
     */
    Map<String, String> mapPaidMerchantIds(List<String> outTradeNos);

    /**
     * 按商户单号发起退款
     */
    void refund(PayRefundParam param);

    /**
     * 按商户单号先向渠道同步在途退款状态，再返回该支付单全部退款单。
     * 支付单不存在时返回 null。
     */
    List<PayRefundOrderInfo> listRefundOrders(String outTradeNo);

    /**
     * 统一调起支付（多通道）
     */
    PayPrepareResult preparePay(String outTradeNo, PayPrepareParam param);

    /**
     * 主动向通道同步支付状态
     */
    PayStatusEnum syncPayStatus(String outTradeNo);

    /**
     * 关闭未支付订单
     */
    void close(String outTradeNo);

    /**
     * 使用小程序临时 code 准备微信 JSAPI 支付参数。
     * @deprecated 请使用 {@link #preparePay(String, PayPrepareParam)}
     */
    @Deprecated
    PayWxJsPayResult prepareWxJsPay(String outTradeNo, String code);

    /**
     * 主动向微信同步支付状态。
     * @deprecated 请使用 {@link #syncPayStatus(String)}
     */
    @Deprecated
    PayStatusEnum syncWxPayStatus(String outTradeNo);

    /**
     * 支付宝单笔无密转账到登录号。成功时 status 为 SUCCESS。
     */
    PayAliTransferResult alipayTransfer(PayAliTransferParam param);

    /**
     * 按商户转账单号查询。没有这笔转账时返回 null。
     */
    PayAliTransferResult alipayTransferQuery(String outBizNo);
}
