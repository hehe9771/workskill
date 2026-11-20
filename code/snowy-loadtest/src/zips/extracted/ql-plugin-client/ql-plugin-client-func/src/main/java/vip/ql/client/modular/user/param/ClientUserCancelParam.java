package vip.ql.client.modular.user.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 注销账号
 */
@Getter
@Setter
public class ClientUserCancelParam {

    @Schema(description = "绑定手机号")
    @NotBlank(message = "手机号不能为空")
    private String phone;

    @Schema(description = "短信验证码")
    @NotBlank(message = "验证码不能为空")
    private String validCode;

    @Schema(description = "短信验证码请求号")
    @NotBlank(message = "验证码请求号不能为空")
    private String validCodeReqNo;
}
