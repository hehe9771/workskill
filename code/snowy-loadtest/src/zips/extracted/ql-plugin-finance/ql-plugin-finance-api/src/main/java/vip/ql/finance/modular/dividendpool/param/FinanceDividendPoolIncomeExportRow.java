/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 订单入账月度汇总导出行
 * @author lyq
 */
@Getter
@Setter
public class FinanceDividendPoolIncomeExportRow {

    @ExcelProperty("统计月")
    private String periodMonth;

    @ExcelProperty("订单数")
    private Long orderCount;

    @ExcelProperty("入账合计")
    private BigDecimal totalAmount;

    @ExcelProperty("余额支付")
    private BigDecimal balanceAmount;

    @ExcelProperty("微信支付")
    private BigDecimal wechatAmount;

    @ExcelProperty("支付宝支付")
    private BigDecimal alipayAmount;

    @ExcelProperty("三方支付")
    private BigDecimal thirdPartyAmount;

    @ExcelProperty("积分抵扣")
    private BigDecimal pointsAmount;
}
