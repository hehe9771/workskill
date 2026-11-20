/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 财务DividendMonthlyRun出参
 */
@Getter
@Setter
public class FinanceDividendMonthlyRunResult {

    private String periodMonth;

    private String poolType;

    private String batchNo;

    private String status;

    private BigDecimal poolAmount;

    private BigDecimal totalWeightScore;

    private Integer roleCount;

    private String message;

    @Schema(description = "预览明细")
    private List<FinanceDividendMonthlyRunItem> items = new ArrayList<>();

    @Getter
    @Setter
    public static class FinanceDividendMonthlyRunItem {
        private Long roleId;
        private String userName;
        private BigDecimal teamGross;
        private BigDecimal directGross;
        private BigDecimal totalWeightScore;
        private BigDecimal weightRatio;
        private BigDecimal dividendAmount;
    }
}
