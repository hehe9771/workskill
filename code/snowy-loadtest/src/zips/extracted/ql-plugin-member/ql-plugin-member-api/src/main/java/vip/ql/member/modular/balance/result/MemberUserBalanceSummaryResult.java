/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 会员用户余额Summary出参
 */
@Getter
@Setter
public class MemberUserBalanceSummaryResult {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "转出角色ID")
    private Long roleId;

    @Schema(description = "当前角色可用余额（转出额度）")
    private BigDecimal balance;
}
