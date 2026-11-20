/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * C 端签到抽奖账户参数。
 */
@Getter
@Setter
public class SignInAccountParam {

    @Schema(description = "抽奖账户")
    private String account;
}
