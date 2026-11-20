/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 商城商品批量元数据入参
 */
@Getter
@Setter
public class ShopProductBatchMetaParam {

    @Schema(description = "商品ID列表")
    @NotEmpty(message = "商品ID列表不能为空")
    private List<Long> ids;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "热门推荐 Y/N")
    private String isHot;

    @Schema(description = "新品 Y/N")
    private String isNew;
}
