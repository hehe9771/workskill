/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单实体
 *
 * @author xuyuxiang
 **/
@Getter
@Setter
@TableName("PAY_ORDER")
public class PayOrder extends CommonEntity {

    /** id */
    @Schema(description = "主键")
    private Long id;

    /** 租户id */
    @Schema(description = "租户id")
    private String tenantId;

    /** 商户订单号 */
    @Schema(description = "商户订单号")
    private String outTradeNo;

    /** 支付平台订单号 */
    @Schema(description = "支付平台订单号")
    private String tradeNo;

    /** 订单标题 */
    @Schema(description = "订单标题")
    private String subject;

    /** 订单描述 */
    @Schema(description = "订单描述")
    private String body;

    /** 订单金额 */
    @Schema(description = "订单金额")
    private String orderAmount;

    /** 买家id */
    @Schema(description = "买家id")
    private String payUserId;

    /** 买家账号 */
    @Schema(description = "买家账号")
    private String payAccount;

    /** 支付金额 */
    @Schema(description = "支付金额")
    private String payAmount;

    /** 余额支付实际扣减数量 */
    @Schema(description = "余额支付实际扣减数量")
    private BigDecimal balanceQty;

    /** 支付平台 */
    @Schema(description = "支付平台")
    private String payPlatform;

    /** 支付状态 */
    @Schema(description = "支付状态")
    private String payStatus;

    /** 支付时间 */
    @Schema(description = "支付时间")
    private Date payTime;

    /** 是否有退款 */
    @Schema(description = "是否有退款")
    private String hasRefund;

    /** 通道编码（聚合通道如 LESHUA/ZJZF） */
    @Schema(description = "通道编码")
    private String channelCode;

    /** 路由匹配时快照的手续费率（百分数） */
    @Schema(description = "手续费率快照(百分数)")
    private BigDecimal feeRate;

    /** 支付来源：wx/mp/h5/android/ios/zfb */
    @Schema(description = "支付来源")
    private String paySource;

    /** 通道侧跟踪号 */
    @Schema(description = "通道跟踪号")
    private String thirdTradeNo;

    /** 发给通道的请求报文 */
    @Schema(description = "发给通道的请求报文")
    private String requestRaw;

    /** 调起支付原始报文 */
    @Schema(description = "调起支付返回报文")
    private String payBody;

    /** 回调原始报文 */
    @Schema(description = "回调原始报文")
    private String notifyRaw;

    /** 商户号 */
    @Schema(description = "商户号")
    private String merchantId;

    /** 客户端 IP */
    @Schema(description = "客户端IP")
    private String clientIp;

    /** 路由规则ID快照 */
    @Schema(description = "路由规则ID快照")
    private Long routeRuleId;

    /** 支付商户ID快照 */
    @Schema(description = "支付商户ID快照")
    private Long payMerchantId;
}
