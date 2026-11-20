/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.diy.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 装修页面分页参数
 */
@Getter
@Setter
public class ShopDiyPagePageParam {

    @Schema(description = "当前页码")
    private Integer current;

    @Schema(description = "每页条数")
    private Integer size;

    @Schema(description = "类型：1首页/专题")
    private Integer type;

    @Schema(description = "模板名称")
    private String name;

    @Schema(description = "Y=启用首页")
    private String status;
}
