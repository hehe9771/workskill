/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 调整余额参数
 */
@Getter
@Setter
public class MemberUserAdjustBalanceParam {

    @Schema(description = "用户ID")
    @NotNull(message = "userId不能为空")
    private Long userId;

    @Schema(description = "变动金额，正数增加负数减少")
    @NotNull(message = "amount不能为空")
    private BigDecimal amount;

    @Schema(description = "备注")
    private String remark;
}
