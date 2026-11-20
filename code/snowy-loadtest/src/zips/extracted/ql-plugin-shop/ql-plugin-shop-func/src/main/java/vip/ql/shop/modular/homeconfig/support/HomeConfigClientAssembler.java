/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.homeconfig.support;

import cn.hutool.core.util.StrUtil;
import vip.ql.shop.modular.homebanner.entity.ShopHomeBanner;
import vip.ql.shop.modular.homeconfig.result.ShopHomeConfigItemResult;
import vip.ql.shop.modular.homenav.entity.ShopHomeNav;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class HomeConfigClientAssembler {

    private HomeConfigClientAssembler() {
    }

    public static List<ShopHomeConfigItemResult> banners(List<ShopHomeBanner> rows) {
        if (rows == null || rows.isEmpty()) {
            return new ArrayList<>();
        }
        return rows.stream()
                .filter(row -> HomeConfigRules.ENABLE.equals(row.getStatus()))
                .filter(row -> StrUtil.isNotBlank(StrUtil.trim(row.getImageUrl())))
                .sorted(bannerOrder())
                .map(HomeConfigClientAssembler::fromBanner)
                .toList();
    }

    public static List<ShopHomeConfigItemResult> navs(List<ShopHomeNav> rows) {
        if (rows == null || rows.isEmpty()) {
            return new ArrayList<>();
        }
        return rows.stream()
                .filter(row -> HomeConfigRules.ENABLE.equals(row.getStatus()))
                .filter(row -> StrUtil.isNotBlank(StrUtil.trim(row.getImageUrl())))
                .filter(row -> StrUtil.isNotBlank(StrUtil.trim(row.getTitle())))
                .sorted(navOrder())
                .map(HomeConfigClientAssembler::fromNav)
                .toList();
    }

    private static Comparator<ShopHomeBanner> bannerOrder() {
        return Comparator
                .comparing((ShopHomeBanner row) -> HomeConfigRules.weight(row.getWeight()))
                .reversed()
                .thenComparing(ShopHomeBanner::getId, Comparator.nullsLast(Long::compareTo));
    }

    private static Comparator<ShopHomeNav> navOrder() {
        return Comparator
                .comparing((ShopHomeNav row) -> HomeConfigRules.weight(row.getWeight()))
                .reversed()
                .thenComparing(ShopHomeNav::getId, Comparator.nullsLast(Long::compareTo));
    }

    private static ShopHomeConfigItemResult fromBanner(ShopHomeBanner row) {
        return toItem(row.getImageUrl(), row.getTitle(), row.getLinkType(), row.getPagePath(),
                row.getMiniAppId(), row.getMiniPath(), row.getH5Url());
    }

    private static ShopHomeConfigItemResult fromNav(ShopHomeNav row) {
        return toItem(row.getImageUrl(), row.getTitle(), row.getLinkType(), row.getPagePath(),
                row.getMiniAppId(), row.getMiniPath(), row.getH5Url());
    }

    private static ShopHomeConfigItemResult toItem(String imageUrl, String title, String linkType,
            String pagePath, String miniAppId, String miniPath, String h5Url) {
        ShopHomeConfigItemResult item = new ShopHomeConfigItemResult();
        item.setImageUrl(StrUtil.blankToDefault(StrUtil.trim(imageUrl), ""));
        item.setTitle(StrUtil.blankToDefault(StrUtil.trim(title), ""));
        item.setLinkType(StrUtil.blankToDefault(StrUtil.trim(linkType), ""));
        item.setPagePath(StrUtil.blankToDefault(StrUtil.trim(pagePath), ""));
        item.setMiniAppId(StrUtil.blankToDefault(StrUtil.trim(miniAppId), ""));
        item.setMiniPath(StrUtil.blankToDefault(StrUtil.trim(miniPath), ""));
        item.setH5Url(StrUtil.blankToDefault(StrUtil.trim(h5Url), ""));
        return item;
    }
}
