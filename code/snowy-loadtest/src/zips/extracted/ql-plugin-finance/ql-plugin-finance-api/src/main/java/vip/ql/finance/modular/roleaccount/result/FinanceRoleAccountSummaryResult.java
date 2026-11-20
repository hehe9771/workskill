/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.roleaccount.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 角色账户摘要
 */
@Getter
@Setter
public class FinanceRoleAccountSummaryResult {

    @Schema(description = "账户ID")
    private Long accountId;

    @Schema(description = "角色ID")
    private Long roleId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "角色编码")
    private String beneficiaryCode;

    @Schema(description = "层级分类")
    private String roleCategory;

    @Schema(description = "管辖省")
    private String province;

    @Schema(description = "管辖市")
    private String city;

    @Schema(description = "管辖区县")
    private String district;

    @Schema(description = "可用余额")
    private BigDecimal balance;

    @Schema(description = "冻结余额")
    private BigDecimal frozenBalance;

    @Schema(description = "累计收入")
    private BigDecimal totalEarned;

    @Schema(description = "提现服务费率（%），来自后台提现规则")
    private BigDecimal serviceRate;

    @Schema(description = "最低提现金额，来自后台提现规则")
    private BigDecimal minAmount;

    @Schema(description = "佣金单笔最高，0 表示不限制")
    private BigDecimal maxAmount;

    @Schema(description = "同一用户当天佣金提现合计上限，0 表示不限制")
    private BigDecimal dailyMaxAmount;

    @Schema(description = "当前角色能否自行提现和转出。已开通服务商时，其他角色为 false")
    private Boolean selfPayoutAllowed;
}
