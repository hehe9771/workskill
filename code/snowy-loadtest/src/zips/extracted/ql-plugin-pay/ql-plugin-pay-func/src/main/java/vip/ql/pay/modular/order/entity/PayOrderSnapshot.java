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
 * 支付成功时冻结的支付方式与通道报文。
 */
@Getter
@Setter
@TableName("PAY_ORDER_SNAPSHOT")
public class PayOrderSnapshot extends CommonEntity {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户id")
    private String tenantId;

    @Schema(description = "支付单ID")
    private Long payOrderId;

    @Schema(description = "商户订单号")
    private String outTradeNo;

    @Schema(description = "支付平台")
    private String payPlatform;

    @Schema(description = "通道编码")
    private String channelCode;

    @Schema(description = "支付来源")
    private String paySource;

    @Schema(description = "商户号")
    private String merchantId;

    @Schema(description = "支付商户ID")
    private Long payMerchantId;

    @Schema(description = "手续费率快照")
    private BigDecimal feeRate;

    @Schema(description = "支付金额")
    private String payAmount;

    @Schema(description = "支付时间")
    private Date payTime;

    @Schema(description = "发给通道的请求报文")
    private String requestRaw;

    @Schema(description = "通道返回报文")
    private String responseRaw;

    @Schema(description = "支付成功回调报文")
    private String notifyRaw;
}
