/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.settled.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 供应商结算批次ExportRow
 */
@Getter
@Setter
public class FinanceSettleBatchExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("批次号")
    private String batchNo;

    @ExcelProperty("结算日期")
    private Date settleDate;

    @ExcelProperty("结算订单数")
    private Integer orderCount;

    @ExcelProperty("涉及供应商数")
    private Integer supplierCount;

    @ExcelProperty("供应商应结总额")
    private BigDecimal supplierMoney;

    @ExcelProperty("平台应结总额")
    private BigDecimal sysMoney;

    @ExcelProperty("备注")
    private String remark;

    @ExcelProperty("创建时间")
    private Date createTime;
}
