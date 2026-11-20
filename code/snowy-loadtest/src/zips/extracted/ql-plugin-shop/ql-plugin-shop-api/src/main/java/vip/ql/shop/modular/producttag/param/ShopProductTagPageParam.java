/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.producttag.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 商品功能标签分页参数
 **/
@Getter
@Setter
public class ShopProductTagPageParam {

    @Schema(description = "当前页码")
    private Integer current;

    @Schema(description = "每页条数")
    private Integer size;

    @Schema(description = "排序字段")
    private String sortField;

    @Schema(description = "排序方式 ASCEND/DESCEND")
    private String sortOrder;

    @Schema(description = "标签名称")
    private String tagName;

    @Schema(description = "状态")
    private String status;
}
