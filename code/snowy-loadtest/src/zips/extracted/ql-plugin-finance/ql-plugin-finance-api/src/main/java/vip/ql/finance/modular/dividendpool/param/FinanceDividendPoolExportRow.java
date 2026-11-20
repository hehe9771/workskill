/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 分红资金池导出行
 * @author lyq
 */
@Getter
@Setter
public class FinanceDividendPoolExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("池编号")
    private String poolNo;

    @ExcelProperty("池名称")
    private String poolName;

    @ExcelProperty("池类型")
    private String poolTypeName;

    @ExcelProperty("周期")
    private String periodLabel;

    @ExcelProperty("累计入账")
    private BigDecimal totalAmount;

    @ExcelProperty("已发放")
    private BigDecimal distributedAmount;

    @ExcelProperty("可用余额")
    private BigDecimal availableAmount;

    @ExcelProperty("状态")
    private String status;

    @ExcelProperty("创建时间")
    private Date createTime;
}
