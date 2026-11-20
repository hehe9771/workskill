/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.login.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 微信小程序登录结果
 **/
@Getter
@Setter
public class AuthWxMiniLoginResult {

    /** 登录token，needPhone 为 true 时为空 */
    @Schema(description = "登录token")
    private String token;

    /** 是否需要授权手机号 */
    @Schema(description = "是否需要授权手机号")
    private Boolean needPhone;

    /** 第一次微信登录。新用户还没有授权过头像和昵称。 */
    @Schema(description = "是否第一次微信登录。为 true 时是新用户，需要授权昵称和头像")
    private Boolean firstLogin;
}
