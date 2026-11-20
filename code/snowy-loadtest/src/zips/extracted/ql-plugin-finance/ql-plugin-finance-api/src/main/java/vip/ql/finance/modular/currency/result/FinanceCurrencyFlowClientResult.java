/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.finance.modular.currency.entity.FinanceCurrencyTradeFlow;

import java.math.BigDecimal;
import java.util.Date;

/**
 * C端货币流水结果。
 */
@Getter
@Setter
public class FinanceCurrencyFlowClientResult {

    @Schema(description = "主键")
    private Long id;
    @Schema(description = "创建时间")
    private Date createTime;
    @Schema(description = "货币编码")
    private String currencyCode;
    @Schema(description = "变动金额")
    private BigDecimal changeAmount;
    @Schema(description = "变动后余额")
    private BigDecimal balanceAfter;
    @Schema(description = "业务类型")
    private String bizType;
    @Schema(description = "备注")
    private String remark;

    public static FinanceCurrencyFlowClientResult from(FinanceCurrencyTradeFlow source) {
        FinanceCurrencyFlowClientResult result = new FinanceCurrencyFlowClientResult();
        result.setId(source.getId());
        result.setCreateTime(source.getCreateTime());
        result.setCurrencyCode(source.getCurrencyCode());
        result.setChangeAmount(source.getChangeAmount());
        result.setBalanceAfter(source.getBalanceAfter());
        result.setBizType(source.getBizType());
        result.setRemark(source.getRemark());
        return result;
    }
}
