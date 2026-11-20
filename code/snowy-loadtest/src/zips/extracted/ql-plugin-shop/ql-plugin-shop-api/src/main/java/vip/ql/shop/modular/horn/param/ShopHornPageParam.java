/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.horn.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 云喇叭分页
 */
@Getter
@Setter
public class ShopHornPageParam {

    @Schema(description = "当前页码")
    private Integer current;

    @Schema(description = "每页条数")
    private Integer size;

    @Schema(description = "标题")
    private String subject;

    @Schema(description = "设备号")
    private String devId;

    @Schema(description = "绑定类型")
    private String modelName;

    @Schema(description = "绑定业务ID")
    private String modelId;

    @Schema(description = "状态")
    private String status;
}
