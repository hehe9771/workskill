package vip.ql.shop.modular.productcategory;

import org.junit.jupiter.api.Test;
import vip.ql.shop.modular.productcategory.entity.ShopProductCategory;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShopProductCategoryVisibilityTest {

    @Test
    void hidesDisabledCategoryAndItsEnabledChildren() {
        ShopProductCategory disabled = category(1L, 0L, "DISABLE");
        ShopProductCategory child = category(2L, 1L, "ENABLE");
        ShopProductCategory enabled = category(3L, 0L, "ENABLE");
        ShopProductCategory disabledChild = category(4L, 3L, "DISABLE");
        ShopProductCategory grandchild = category(5L, 4L, "ENABLE");
        ShopProductCategory openChild = category(6L, 3L, "ENABLE");
        ShopProductCategory unset = category(7L, 0L, null);

        List<Long> ids = ShopProductCategoryVisibility.enabledBranch(
                List.of(disabled, child, enabled, disabledChild, grandchild, openChild, unset))
                .stream().map(ShopProductCategory::getId).toList();

        assertEquals(List.of(3L, 6L), ids);
    }

    @Test
    void keepsEnabledCategoryWhoseParentRowIsMissing() {
        ShopProductCategory orphan = category(8L, 99L, "ENABLE");

        List<Long> ids = ShopProductCategoryVisibility.enabledBranch(List.of(orphan))
                .stream().map(ShopProductCategory::getId).toList();

        assertEquals(List.of(8L), ids);
    }

    private static ShopProductCategory category(Long id, Long parentId, String status) {
        ShopProductCategory category = new ShopProductCategory();
        category.setId(id);
        category.setParentId(parentId);
        category.setStatus(status);
        category.setCategoryName("分类" + id);
        return category;
    }
}
