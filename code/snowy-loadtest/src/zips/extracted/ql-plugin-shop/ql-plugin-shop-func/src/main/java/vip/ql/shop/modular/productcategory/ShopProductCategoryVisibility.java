package vip.ql.shop.modular.productcategory;

import vip.ql.shop.modular.productcategory.entity.ShopProductCategory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 对外可选的分类：自身启用，且每一级上级也启用。 */
public final class ShopProductCategoryVisibility {

    public static final String ENABLE = "ENABLE";

    private ShopProductCategoryVisibility() {
    }

    public static List<ShopProductCategory> enabledBranch(List<ShopProductCategory> categories) {
        if (categories == null || categories.isEmpty()) {
            return List.of();
        }
        Map<Long, ShopProductCategory> byId = new HashMap<>();
        for (ShopProductCategory category : categories) {
            if (category != null && category.getId() != null) {
                byId.put(category.getId(), category);
            }
        }
        List<ShopProductCategory> visible = new ArrayList<>();
        for (ShopProductCategory category : categories) {
            if (isOnEnabledBranch(category, byId)) {
                visible.add(category);
            }
        }
        return visible;
    }

    static boolean isOnEnabledBranch(ShopProductCategory category, Map<Long, ShopProductCategory> byId) {
        if (category == null || category.getId() == null || !ENABLE.equals(category.getStatus())) {
            return false;
        }
        Set<Long> seen = new HashSet<>();
        seen.add(category.getId());
        Long parentId = category.getParentId();
        while (parentId != null && parentId != 0L) {
            if (!seen.add(parentId)) {
                return false;
            }
            ShopProductCategory parent = byId.get(parentId);
            if (parent == null) {
                return true;
            }
            if (!ENABLE.equals(parent.getStatus())) {
                return false;
            }
            parentId = parent.getParentId();
        }
        return true;
    }
}
