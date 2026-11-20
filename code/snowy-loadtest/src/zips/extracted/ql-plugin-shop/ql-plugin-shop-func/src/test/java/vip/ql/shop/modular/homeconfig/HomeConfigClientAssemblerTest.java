package vip.ql.shop.modular.homeconfig;

import org.junit.jupiter.api.Test;
import vip.ql.shop.modular.homebanner.entity.ShopHomeBanner;
import vip.ql.shop.modular.homeconfig.result.ShopHomeConfigItemResult;
import vip.ql.shop.modular.homeconfig.support.HomeConfigClientAssembler;
import vip.ql.shop.modular.homenav.entity.ShopHomeNav;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HomeConfigClientAssemblerTest {

    @Test
    void banners_dropBlankImageAndDisabled_thenSort() {
        ShopHomeBanner low = row(2L, "a.png", "低", 1, "ENABLE");
        ShopHomeBanner high = row(1L, "b.png", "", 9, "ENABLE");
        ShopHomeBanner same = row(3L, "c.png", "同", 9, "ENABLE");
        ShopHomeBanner off = row(4L, "d.png", "停", 100, "DISABLE");
        ShopHomeBanner blank = row(5L, " ", "空图", 100, "ENABLE");
        List<ShopHomeConfigItemResult> items = HomeConfigClientAssembler.banners(List.of(low, off, blank, same, high));
        assertEquals(List.of("b.png", "c.png", "a.png"), items.stream().map(ShopHomeConfigItemResult::getImageUrl).toList());
        assertEquals("", items.get(0).getTitle());
    }

    @Test
    void navs_dropBlankTitle() {
        ShopHomeNav ok = nav(1L, "i.png", "签到", 1, "ENABLE");
        ShopHomeNav blankTitle = nav(2L, "i.png", " ", 9, "ENABLE");
        List<ShopHomeConfigItemResult> items = HomeConfigClientAssembler.navs(List.of(blankTitle, ok));
        assertEquals(1, items.size());
        assertEquals("签到", items.get(0).getTitle());
    }

    @Test
    void emptyInput_returnsEmptyList() {
        assertTrue(HomeConfigClientAssembler.banners(null).isEmpty());
        assertTrue(HomeConfigClientAssembler.navs(List.of()).isEmpty());
    }

    private static ShopHomeBanner row(Long id, String imageUrl, String title, int weight, String status) {
        ShopHomeBanner row = new ShopHomeBanner();
        row.setId(id);
        row.setImageUrl(imageUrl);
        row.setTitle(title);
        row.setWeight(weight);
        row.setStatus(status);
        return row;
    }

    private static ShopHomeNav nav(Long id, String imageUrl, String title, int weight, String status) {
        ShopHomeNav row = new ShopHomeNav();
        row.setId(id);
        row.setImageUrl(imageUrl);
        row.setTitle(title);
        row.setWeight(weight);
        row.setStatus(status);
        return row;
    }
}
