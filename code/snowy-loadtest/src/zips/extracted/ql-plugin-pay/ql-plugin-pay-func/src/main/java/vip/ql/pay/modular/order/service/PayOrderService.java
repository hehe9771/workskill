/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import vip.ql.pay.api.enums.PayStatusEnum;
import vip.ql.pay.api.pojo.PayCreateParam;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.entity.PayOrderRefund;
import vip.ql.pay.modular.order.param.PayOrderCreateParam;
import vip.ql.pay.modular.order.param.PayOrderIdParam;
import vip.ql.pay.modular.order.param.PayOrderPageParam;
import vip.ql.pay.modular.order.param.PayOrderRefundParam;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 订单Service接口
 *
 * @author xuyuxiang
 **/
public interface PayOrderService extends IService<PayOrder> {

    /**
     * 创建订单
     *
     * @author xuyuxiang
     * @date 2026/6/24 10:12
     **/
    PayOrder createOrder(PayOrderCreateParam payOrderCreateParam);

    /**
     * 获取订单分页
     *
     * @author xuyuxiang
     * @date 2026/8/25 12:24
     */
    Page<PayOrder> page(PayOrderPageParam payOrderPageParam);

    /**
     * 导出支付订单
     */
    void export(PayOrderPageParam payOrderPageParam, HttpServletResponse response) throws IOException;

    /**
     * 获取退款列表
     *
     * @author xuyuxiang
     * @date 2026/7/7 13:54
     */
    List<PayOrderRefund> refundList(PayOrderIdParam payOrderIdParam);

    /**
     * 按商户单号先向渠道同步在途退款状态，再返回该支付单全部退款单。
     * 支付单不存在时返回 null。
     */
    List<PayOrderRefund> syncAndListRefundsByOutTradeNo(String outTradeNo);

    /**
     * 执行退款
     *
     * @author xuyuxiang
     * @date 2026/6/18 11:42
     **/
    void doRefund(PayOrderRefundParam payOrderRefundParam);

    /**
     * 关单后仍然到账的原路退回。
     * 回调刚确认过到账，这里不再同步通道，避免同步又回到 applyPayNotify 造成递归。
     *
     * @param outTradeNo 商户订单号
     * @param payAmount  通道回调的实际到账金额，单位元
     **/
    void refundClosedOrderPayment(String outTradeNo, String payAmount);

    /**
     * 删除订单
     *
     * @author xuyuxiang
     * @date 2026/6/19 11:21
     */
    void delete(List<PayOrderIdParam> payOrderIdParamList);

    /**
     * 获取配置详情
     *
     * @author xuyuxiang
     * @date 2026/6/23 18:21
     */
    PayOrder queryEntity(Long id);

    /**
     * 同步订单
     *
     * @author xuyuxiang
     * @date 2026/8/5 13:12
     */
    void sync(List<PayOrderIdParam> payOrderIdParamList);

    /**
     * 关闭订单
     *
     * @author xuyuxiang
     * @date 2026/6/10 16:51
     **/
    void close(List<PayOrderIdParam> payOrderIdParamList);

    /**
     * 给业务插件用的创建订单入口
     * 与 createOrder 不同，金额/标题/平台等全部由入参提供，不使用测试常量
     *
     * @author yubaoshan
     * @date 2026/7/31 16:21
     **/
    PayOrder createOrderByApi(PayCreateParam param);

    /**
     * 按商户订单号查询订单
     *
     * @author yubaoshan
     * @date 2026/7/5 14:12
     **/
    PayOrder queryByOutTradeNo(String outTradeNo);

    /**
     * 按买家支付账号精确查询商户单号。
     */
    List<String> listOutTradeNosByPayAccount(String payAccount);

    /**
     * 按商户单号批量取已支付订单的通道子商户号。
     */
    Map<String, String> mapPaidMerchantIds(List<String> outTradeNos);

    /**
     * 把内部 payStatus（支付平台原生字符串）映射为对外简化枚举
     *
     * @author yubaoshan
     * @date 2026/7/14 12:21
     **/
    PayStatusEnum mapToApiStatus(PayOrder payOrder);

    /**
     * 统一调起支付
     */
    vip.ql.pay.api.pojo.PayPrepareResult preparePay(String outTradeNo, vip.ql.pay.api.pojo.PayPrepareParam param);

    /**
     * 主动同步通道支付状态
     */
    PayStatusEnum syncPayStatus(String outTradeNo);

    /**
     * 关闭未支付订单
     */
    void closeByOutTradeNo(String outTradeNo);

    /**
     * 应用支付回调结果。
     *
     * @return true 表示已安全落库（或幂等成功），可向渠道返回成功应答；false 表示应返回失败应答
     */
    boolean applyPayNotify(vip.ql.pay.core.channel.PayChannelNotifyResult result);

    /**
     * 应用退款回调结果
     */
    boolean applyRefundNotify(vip.ql.pay.core.channel.PayChannelNotifyResult result);
}
