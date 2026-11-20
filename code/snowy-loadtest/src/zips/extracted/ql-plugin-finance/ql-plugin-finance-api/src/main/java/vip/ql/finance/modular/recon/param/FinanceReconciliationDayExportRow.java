/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recon.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 日对账单导出行
 * @author lyq
 */
@Getter
@Setter
public class FinanceReconciliationDayExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("对账日期")
    private String reconDate;

    @ExcelProperty("今日平台收入")
    private BigDecimal sysBalance;

    @ExcelProperty("其中现金收入")
    private BigDecimal cashIncome;

    @ExcelProperty("银行入账")
    private BigDecimal accountBalance;

    @ExcelProperty("差异")
    private BigDecimal diffAmount;

    @ExcelProperty("状态")
    private String status;

    @ExcelProperty("对账时间")
    private Date createTime;
}
