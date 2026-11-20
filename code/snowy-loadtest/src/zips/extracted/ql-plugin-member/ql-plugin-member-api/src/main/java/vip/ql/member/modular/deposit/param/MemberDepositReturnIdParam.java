/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.deposit.param;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员押金退还主键参数
 */
@Getter
@Setter
public class MemberDepositReturnIdParam {
    @NotNull(message = "id不能为空")
    private Long id;
}
