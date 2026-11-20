package vip.ql.shop.modular.productcategory.result;

import org.junit.jupiter.api.Test;
import vip.ql.shop.modular.productcategory.entity.ShopProductCategory;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShopProductCategoryClientResultTest {

    @Test
    void buildsPublicTreeAndKeepsOrphansVisible() {
        ShopProductCategory root = category(1L, 0L, "桶装水", 1);
        ShopProductCategory child = category(2L, 1L, "家庭用水", 2);
        ShopProductCategory orphan = category(3L, 99999L, "其他饮品", 3);
        ShopProductCategory invalid = category(4L, 0L, " ", 4);

        List<ShopProductCategoryClientResult> result =
                ShopProductCategoryClientResult.fromFlatList(List.of(root, child, orphan, invalid));

        assertEquals(2, result.size());
        assertEquals("桶装水", result.get(0).getCategoryName());
        assertEquals("家庭用水", result.get(0).getChildren().get(0).getCategoryName());
        assertEquals("其他饮品", result.get(1).getCategoryName());
    }

    private ShopProductCategory category(Long id, Long parentId, String name, int sortCode) {
        ShopProductCategory category = new ShopProductCategory();
        category.setId(id);
        category.setParentId(parentId);
        category.setCategoryName(name);
        category.setSortCode(sortCode);
        return category;
    }
}
