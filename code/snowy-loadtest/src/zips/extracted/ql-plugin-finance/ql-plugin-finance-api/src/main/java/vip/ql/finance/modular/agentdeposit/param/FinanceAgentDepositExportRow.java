/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.agentdeposit.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 区域代理订金导出行
 * @author lyq
 */
@Getter
@Setter
public class FinanceAgentDepositExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("业务单号")
    private String orderNo;

    @ExcelProperty("用户ID")
    private Long userId;

    @ExcelProperty("用户编号")
    private Integer cid;

    @ExcelProperty("用户")
    private String userName;

    @ExcelProperty("级别")
    private String beneficiaryCode;

    @ExcelProperty("区域")
    private String region;

    @ExcelProperty("订金")
    private BigDecimal depositAmount;

    @ExcelProperty("应收金额")
    private BigDecimal receivableAmount;

    @ExcelProperty("实收金额")
    private BigDecimal receivedAmount;

    @ExcelProperty("支付方式")
    private String paymentMethod;

    @ExcelProperty("状态")
    private String status;

    @ExcelProperty("财务确认")
    private String financeConfirmStatus;

    @ExcelProperty("退款")
    private String refundStatus;

    @ExcelProperty("财务确认时间")
    private Date financeConfirmTime;

    @ExcelProperty("退款时间")
    private Date refundTime;

    @ExcelProperty("创建时间")
    private Date createTime;
}
