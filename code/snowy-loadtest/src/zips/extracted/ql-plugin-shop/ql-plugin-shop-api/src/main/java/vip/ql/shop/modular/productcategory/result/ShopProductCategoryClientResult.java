/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcategory.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.shop.modular.productcategory.entity.ShopProductCategory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * C端公开商品分类。
 */
@Getter
@Setter
@Schema(description = "C端公开商品分类")
public class ShopProductCategoryClientResult {

    @Schema(description = "分类ID")
    private Long id;

    @Schema(description = "上级分类ID")
    private Long parentId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "未选中图标")
    private String icon;

    @Schema(description = "选中图标")
    private String activeIcon;

    @Schema(description = "排序")
    private Integer sortCode;

    @Schema(description = "子分类")
    private List<ShopProductCategoryClientResult> children = new ArrayList<>();

    public static List<ShopProductCategoryClientResult> fromFlatList(List<ShopProductCategory> categories) {
        Map<Long, ShopProductCategoryClientResult> nodes = new LinkedHashMap<>();
        for (ShopProductCategory category : categories) {
            if (category.getId() == null || category.getCategoryName() == null
                    || category.getCategoryName().isBlank()) {
                continue;
            }
            ShopProductCategoryClientResult node = new ShopProductCategoryClientResult();
            node.setId(category.getId());
            node.setParentId(category.getParentId());
            node.setCategoryName(category.getCategoryName());
            node.setIcon(category.getIcon());
            node.setActiveIcon(category.getActiveIcon());
            node.setSortCode(category.getSortCode());
            nodes.put(node.getId(), node);
        }

        List<ShopProductCategoryClientResult> roots = new ArrayList<>();
        for (ShopProductCategoryClientResult node : nodes.values()) {
            ShopProductCategoryClientResult parent = nodes.get(node.getParentId());
            if (parent == null || parent == node) {
                roots.add(node);
            } else {
                parent.getChildren().add(node);
            }
        }
        return roots;
    }
}
