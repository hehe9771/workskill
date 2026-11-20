/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.modular.user.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户Id参数
 *
 * @author xuyuxiang
 **/
@Getter
@Setter
public class ClientUserIdParam {

    /** id */
    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "id不能为空")
    private Long id;
}
