/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.modular.user.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户通过验证旧密码修改密码参数
 *
 * @author xuyuxiang
 **/
@Getter
@Setter
public class ClientUserUpdatePwdByOldParam {

    /** 旧密码：已不再校验，仅为兼容旧版客户端保留，可不传 */
    @Schema(description = "旧密码（已不再校验，兼容旧版客户端保留）")
    private String password;

    /** 新密码 */
    @Schema(description = "新密码")
    @NotBlank(message = "newPassword不能为空")
    private String newPassword;
}
