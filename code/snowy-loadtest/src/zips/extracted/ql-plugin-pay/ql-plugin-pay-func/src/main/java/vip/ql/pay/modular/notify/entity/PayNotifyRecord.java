/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.notify.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 支付回调审计记录（对齐线上 PaymentCallbackRecords）
 */
@Getter
@Setter
@TableName("PAY_NOTIFY_RECORD")
public class PayNotifyRecord extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "通道平台")
    private String platform;

    @Schema(description = "回调类型 PAY/REFUND")
    private String notifyType;

    @Schema(description = "商户订单号")
    private String outTradeNo;

    @Schema(description = "通道交易号")
    private String tradeNo;

    @Schema(description = "事件幂等键")
    private String notifyEventId;

    @Schema(description = "验签是否通过")
    private String verified;

    @Schema(description = "处理结果 SUCCESS/FAIL/REJECT")
    private String handleStatus;

    @Schema(description = "失败或拒绝原因")
    private String message;

    @Schema(description = "原始报文（截断）")
    private String rawBody;
}
