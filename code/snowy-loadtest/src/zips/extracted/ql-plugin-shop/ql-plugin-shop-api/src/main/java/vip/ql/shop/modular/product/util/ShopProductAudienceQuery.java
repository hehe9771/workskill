/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import cn.hutool.core.collection.CollUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.util.ShopProductAudienceRules.AudienceUser;
import vip.ql.shop.modular.product.util.ShopProductAudienceRules.TagConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ShopProductAudienceQuery {

    public static final String MSG_NOT_FOUND = "商品不存在";

    private static final int MAX_REFILL_PAGES = 5;

    private ShopProductAudienceQuery() {
    }

    public static List<ShopProduct> filterVisible(List<ShopProduct> products,
                                                  AudienceUser audience,
                                                  Map<Long, List<TagConfig>> tagConfigsByProductId) {
        if (CollUtil.isEmpty(products)) {
            return List.of();
        }
        AudienceUser user = audience != null ? audience : ShopProductAudienceRules.guest();
        List<ShopProduct> visible = new ArrayList<>();
        for (ShopProduct product : products) {
            if (product == null || product.getId() == null) {
                continue;
            }
            List<TagConfig> configs = tagConfigsByProductId == null
                    ? List.of()
                    : tagConfigsByProductId.getOrDefault(product.getId(), List.of());
            if (!ShopProductAudienceRules.visible(configs, user)) {
                continue;
            }
            product.setTagNames(ShopProductAudienceRules.tagNames(configs));
            visible.add(product);
        }
        return visible;
    }

    public static void assertDetailVisible(List<TagConfig> enabledTags, AudienceUser audience) {
        if (!ShopProductAudienceRules.visible(enabledTags, audience)) {
            throw new CommonException(MSG_NOT_FOUND);
        }
    }

    public static int maxRefillPages() {
        return MAX_REFILL_PAGES;
    }
}
