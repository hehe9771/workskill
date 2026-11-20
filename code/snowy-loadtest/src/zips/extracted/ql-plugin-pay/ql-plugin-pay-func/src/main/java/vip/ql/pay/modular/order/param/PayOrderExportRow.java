/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 支付订单ExportRow
 */
@Getter
@Setter
public class PayOrderExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("商户订单号")
    private String outTradeNo;

    @ExcelProperty("支付订单号")
    private String tradeNo;

    @ExcelProperty("通道跟踪号")
    private String thirdTradeNo;

    @ExcelProperty("订单标题")
    private String subject;

    @ExcelProperty("订单描述")
    private String body;

    @ExcelProperty("订单金额")
    private String orderAmount;

    @ExcelProperty("支付金额")
    private String payAmount;

    @ExcelProperty("支付平台")
    private String payPlatformLabel;

    @ExcelProperty("支付状态")
    private String payStatusLabel;

    @ExcelProperty("是否有退款")
    private String hasRefundLabel;

    @ExcelProperty("买家ID")
    private String payUserId;

    @ExcelProperty("买家账号")
    private String payAccount;

    @ExcelProperty("余额支付扣减")
    private BigDecimal balanceQty;

    @ExcelProperty("支付来源")
    private String paySource;

    @ExcelProperty("通道编码")
    private String channelCode;

    @ExcelProperty("手续费率(百分数)")
    private BigDecimal feeRate;

    @ExcelProperty("商户号")
    private String merchantId;

    @ExcelProperty("支付时间")
    private Date payTime;

    @ExcelProperty("创建时间")
    private Date createTime;
}
