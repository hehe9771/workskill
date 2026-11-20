/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 财务资金Drill用户出参
 */
@Getter
@Setter
public class FinanceFundDrillUserResult {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户编号（CID）")
    private Integer cid;

    @Schema(description = "用户昵称")
    private String nickName;

    @Schema(description = "身份/角色展示名")
    private String roleName;

    @Schema(description = "池内金额")
    private BigDecimal amount;

    @Schema(description = "已提现金额")
    private BigDecimal withdrawn;
}
