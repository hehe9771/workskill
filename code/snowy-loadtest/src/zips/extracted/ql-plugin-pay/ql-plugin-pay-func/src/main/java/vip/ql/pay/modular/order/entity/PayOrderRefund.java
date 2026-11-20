/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.util.Date;

/**
 * 订单退款实体
 *
 * @author xuyuxiang
 **/
@Getter
@Setter
@TableName("PAY_ORDER_REFUND")
public class PayOrderRefund extends CommonEntity {

    /** id */
    @Schema(description = "主键")
    private Long id;

    /** 租户id */
    @Schema(description = "租户id")
    private String tenantId;

    /** 订单id */
    @Schema(description = "订单id")
    private Long orderId;

    /** 商户订单号 */
    @Schema(description = "商户订单号")
    private String outTradeNo;

    /** 支付平台退款单号 */
    @Schema(description = "支付平台退款单号")
    private String tradeNo;

    /** 商户退款单号 */
    @Schema(description = "商户退款单号")
    private String refundNo;

    /** 退款到买家id */
    @Schema(description = "退款到买家id")
    private String refundUserId;

    /** 退款到买家账号 */
    @Schema(description = "退款到买家账号")
    private String refundAccount;

    /** 退款金额 */
    @Schema(description = "退款金额")
    private String refundAmount;

    /** 退款状态 */
    @Schema(description = "退款状态")
    private String refundStatus;

    /** 退款时间 */
    @Schema(description = "退款时间")
    private Date refundTime;

    /** 退款请求原文 */
    @Schema(description = "退款请求原文")
    private String refundReqRaw;

    /** 退款响应原文 */
    @Schema(description = "退款响应原文")
    private String refundRespRaw;

    /** 退款回调原文 */
    @Schema(description = "退款回调原文")
    private String refundNotifyRaw;
}
