/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recon.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 对账差异明细导出行
 * @author lyq
 */
@Getter
@Setter
public class FinanceReconciliationDiffExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("日对账单ID")
    private Long dayId;

    @ExcelProperty("对账日期")
    private String reconDate;

    @ExcelProperty("差异类型")
    private String diffType;

    @ExcelProperty("差异金额")
    private BigDecimal amount;

    @ExcelProperty("差异原因")
    private String reason;

    @ExcelProperty("处理状态")
    private String status;

    @ExcelProperty("处理人")
    private String handler;

    @ExcelProperty("处理备注")
    private String remark;

    @ExcelProperty("创建时间")
    private Date createTime;
}
