/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 分红池入账流水导出行
 * @author lyq
 */
@Getter
@Setter
public class FinanceDividendPoolIncomeLedgerExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("池类型")
    private String poolTypeName;

    @ExcelProperty("订单号")
    private String orderNo;

    @ExcelProperty("商品")
    private String productName;

    @ExcelProperty("数量")
    private Integer quantity;

    @ExcelProperty("每件计提")
    private BigDecimal perUnitAmount;

    @ExcelProperty("入池金额")
    private BigDecimal incomeAmount;

    @ExcelProperty("参与人数")
    private Integer beneficiaryCount;

    @ExcelProperty("状态")
    private String statusName;

    @ExcelProperty("备注")
    private String remark;

    @ExcelProperty("入账时间")
    private Date createTime;
}
