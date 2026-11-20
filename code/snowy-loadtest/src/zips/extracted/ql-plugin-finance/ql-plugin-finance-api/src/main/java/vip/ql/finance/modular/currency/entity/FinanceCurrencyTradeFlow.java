/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 财务CurrencyTrade流水
 */
@Getter
@Setter
@TableName("finance_currency_trade_flow")
public class FinanceCurrencyTradeFlow extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "货币编码")
    private String currencyCode;

    @Schema(description = "变动金额")
    private BigDecimal changeAmount;

    @Schema(description = "变动后余额")
    private BigDecimal balanceAfter;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "业务ID")
    private String bizId;

    @Schema(description = "交易状态 SUCCESS/FAILED")
    private String tradeStatus;

    @Schema(description = "备注")
    private String remark;
}
