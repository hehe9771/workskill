package vip.ql.shop.modular.productcategory;

import vip.ql.shop.modular.productcategory.entity.ShopProductCategory;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 把选中的分类展开成自身加全部下级，供 C 端「全部」查商品。 */
public final class ShopProductCategoryScope {

    private ShopProductCategoryScope() {
    }

    public static List<Long> withDescendants(Long categoryId, List<ShopProductCategory> categories) {
        if (categoryId == null) {
            return List.of();
        }
        Map<Long, List<Long>> childrenByParent = new HashMap<>();
        if (categories != null) {
            for (ShopProductCategory category : categories) {
                if (category == null || category.getId() == null) {
                    continue;
                }
                Long parentId = category.getParentId() == null ? 0L : category.getParentId();
                childrenByParent.computeIfAbsent(parentId, key -> new ArrayList<>()).add(category.getId());
            }
        }
        List<Long> result = new ArrayList<>();
        ArrayDeque<Long> pending = new ArrayDeque<>();
        Set<Long> seen = new HashSet<>();
        pending.add(categoryId);
        while (!pending.isEmpty()) {
            Long current = pending.removeFirst();
            if (!seen.add(current)) {
                continue;
            }
            result.add(current);
            for (Long childId : childrenByParent.getOrDefault(current, List.of())) {
                if (!seen.contains(childId)) {
                    pending.add(childId);
                }
            }
        }
        return result;
    }
}
