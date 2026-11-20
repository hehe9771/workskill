package vip.ql.shop.modular.productcategory;

import org.junit.jupiter.api.Test;
import vip.ql.shop.modular.productcategory.entity.ShopProductCategory;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopProductCategoryScopeTest {

    @Test
    void includesTheSelectedCategoryAndEveryDescendant() {
        List<ShopProductCategory> categories = List.of(
                category(1L, 0L),
                category(2L, 1L),
                category(3L, 1L),
                category(4L, 2L),
                category(9L, 8L));

        assertEquals(List.of(1L, 2L, 3L, 4L), ShopProductCategoryScope.withDescendants(1L, categories));
    }

    @Test
    void keepsALeafAsItself() {
        assertEquals(List.of(3L), ShopProductCategoryScope.withDescendants(3L, List.of(category(3L, 1L))));
    }

    @Test
    void keepsAnUnknownIdAndIgnoresCycles() {
        ShopProductCategory left = category(1L, 2L);
        ShopProductCategory right = category(2L, 1L);

        List<Long> ids = ShopProductCategoryScope.withDescendants(1L, List.of(left, right));

        assertEquals(List.of(1L, 2L), ids);
        assertTrue(ShopProductCategoryScope.withDescendants(null, List.of()).isEmpty());
    }

    private ShopProductCategory category(Long id, Long parentId) {
        ShopProductCategory category = new ShopProductCategory();
        category.setId(id);
        category.setParentId(parentId);
        return category;
    }
}
