/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.sso.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * SSO 客户端回调参数（注销回调 / 推送客户端地址）
 */
@Getter
@Setter
public class AuthSsoClientCallbackParam {

    /** SSO 登录账号 ID，由认证中心回调时传入 */
    @Schema(description = "SSO登录账号ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "loginId不能为空")
    private String loginId;

    /** 签名（Sa-Token SSO 验签，可选） */
    @Schema(description = "签名")
    private String sign;

    /** 时间戳（Sa-Token SSO 验签，可选） */
    @Schema(description = "时间戳")
    private String timestamp;

    /** 随机串（Sa-Token SSO 验签，可选） */
    @Schema(description = "随机串")
    private String nonce;
}
