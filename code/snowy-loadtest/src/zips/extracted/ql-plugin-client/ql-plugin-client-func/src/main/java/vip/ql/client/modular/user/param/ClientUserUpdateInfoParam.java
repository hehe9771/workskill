/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.modular.user.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户编辑个人信息参数
 *
 * @author xuyuxiang
 **/
@Getter
@Setter
public class ClientUserUpdateInfoParam {

    /** id */
    @Schema(description = "id")
    @NotNull(message = "id不能为空")
    private Long id;

    /** 姓名 */
    @Schema(description = "姓名")
    @NotBlank(message = "name不能为空")
    private String name;

    /** 用户名（账号） */
    @Schema(description = "用户名（账号），为空表示不修改")
    private String account;

    /** 昵称 */
    @Schema(description = "昵称")
    private String nickname;

    /** 性别 */
    @Schema(description = "性别")
    private String gender;

    /** 出生日期 */
    @Schema(description = "出生日期")
    private String birthday;
}
