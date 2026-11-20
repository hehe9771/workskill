/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 基金池划拨记录导出行
 * @author lyq
 */
@Getter
@Setter
public class FinanceDividendPoolTransferExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("划拨单号")
    private String transferNo;

    @ExcelProperty("所属月份")
    private String periodMonth;

    @ExcelProperty("源池")
    private String fromPoolTypeName;

    @ExcelProperty("目标池")
    private String toPoolName;

    @ExcelProperty("金额")
    private BigDecimal amount;

    @ExcelProperty("操作人")
    private String operatorName;

    @ExcelProperty("备注")
    private String remark;

    @ExcelProperty("划拨时间")
    private Date createTime;
}
