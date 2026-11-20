/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.login.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 微信小程序登录参数
 **/
@Getter
@Setter
public class AuthWxMiniLoginParam {

    /** wx.login 返回的 jsCode */
    @Schema(description = "微信小程序登录 jsCode", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "jsCode不能为空")
    private String jsCode;

    /** 兼容旧客户端。登录不再使用手机号授权码。 */
    @Schema(description = "已废弃，登录不再读取")
    private String phoneCode;

    /** 用户授权的微信昵称 */
    @Schema(description = "微信昵称")
    private String nickname;

    /** 用户授权的头像，data:image base64 */
    @Schema(description = "微信头像，data:image base64")
    private String avatar;
}
