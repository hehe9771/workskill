/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * C端商城消息分页参数
 */
@Getter
@Setter
public class BizMallMessageClientPageParam {

    @Schema(description = "当前页码")
    private Integer current;

    @Schema(description = "每页条数")
    private Integer size;

    @Schema(description = "消息类型")
    private String messageType;
}
