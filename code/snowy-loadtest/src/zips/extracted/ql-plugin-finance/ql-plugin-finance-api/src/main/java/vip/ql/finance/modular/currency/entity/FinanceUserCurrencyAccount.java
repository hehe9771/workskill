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
import java.util.Date;

/**
 * 财务用户CurrencyAccount
 */
@Getter
@Setter
@TableName("finance_user_currency_account")
public class FinanceUserCurrencyAccount extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "货币编码")
    private String currencyCode;

    @Schema(description = "可用余额")
    private BigDecimal balance;

    @Schema(description = "冻结余额")
    private BigDecimal frozenBalance;

    @Schema(description = "状态 NORMAL/FROZEN")
    private String status;

    @Schema(description = "最后交易时间")
    private Date lastTradeTime;
}
