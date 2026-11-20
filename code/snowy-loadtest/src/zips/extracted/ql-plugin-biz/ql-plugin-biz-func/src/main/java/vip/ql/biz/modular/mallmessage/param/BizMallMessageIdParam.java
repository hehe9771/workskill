/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 商城消息主键参数
 */
@Getter
@Setter
public class BizMallMessageIdParam {

    @Schema(description = "主键")
    @NotNull(message = "id不能为空")
    private Long id;
}
