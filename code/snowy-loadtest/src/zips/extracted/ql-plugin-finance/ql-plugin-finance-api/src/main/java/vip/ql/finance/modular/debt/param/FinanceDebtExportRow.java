/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.debt.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 财务欠款ExportRow
 */
@Getter
@Setter
public class FinanceDebtExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("账号")
    private String account;

    @ExcelProperty("用户名称")
    private String userName;

    @ExcelProperty("欠款金额")
    private BigDecimal debtAmount;

    @ExcelProperty("来源类型")
    private String sourceType;

    @ExcelProperty("来源业务ID")
    private Long sourceId;

    @ExcelProperty("状态")
    private String statusLabel;

    @ExcelProperty("创建时间")
    private Date createTime;
}
