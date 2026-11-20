/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 商城订单入账月度汇总
 */
@Getter
@Setter
public class FinanceDividendPoolIncomeView {

    @Schema(description = "统计月 YYYY-MM（作行主键）")
    private String id;

    @Schema(description = "统计月 YYYY-MM")
    private String periodMonth;

    @Schema(description = "订单数")
    private Long orderCount;

    @Schema(description = "入账合计")
    private BigDecimal totalAmount;

    @Schema(description = "余额支付")
    private BigDecimal balanceAmount;

    @Schema(description = "微信支付")
    private BigDecimal wechatAmount;

    @Schema(description = "支付宝支付")
    private BigDecimal alipayAmount;

    @Schema(description = "三方支付")
    private BigDecimal thirdPartyAmount;

    @Schema(description = "积分抵扣")
    private BigDecimal pointsAmount;
}
