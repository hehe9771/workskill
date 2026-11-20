/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConnectorIdParam {

    @NotNull(message = "id不能为空")
    @Schema(description = "主键")
    private Long id;
}
