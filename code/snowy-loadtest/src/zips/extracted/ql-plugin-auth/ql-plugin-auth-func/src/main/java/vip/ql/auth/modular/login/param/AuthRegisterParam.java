/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.login.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 注册参数
 *
 * @author xuyuxiang
 **/
@Getter
@Setter
public class AuthRegisterParam {

    /** 账号 */
    @Schema(description = "账号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "account不能为空")
    private String account;

    /** 密码 */
    @Schema(description = "密码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "password不能为空")
    private String password;

    /** 验证码 */
    @Schema(description = "验证码")
    private String validCode;

    /** 验证码请求号 */
    @Schema(description = "验证码请求号")
    private String validCodeReqNo;

    /** 推荐人用户ID（扫码注册传入；可空） */
    @Schema(description = "推荐人用户ID")
    private String parentUserId;

    /** 邀请码（邀请人用户名 account；可空；与 parentUserId 同时传时以 parentUserId 为准） */
    @Schema(description = "邀请码（用户名）")
    private String inviteCode;
}
