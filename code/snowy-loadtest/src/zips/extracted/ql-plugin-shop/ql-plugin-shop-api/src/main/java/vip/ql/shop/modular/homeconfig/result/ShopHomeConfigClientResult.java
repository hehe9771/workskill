/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.homeconfig.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * C端首页轮播和导航
 */
@Getter
@Setter
public class ShopHomeConfigClientResult {

    @Schema(description = "轮播")
    private List<ShopHomeConfigItemResult> banners = new ArrayList<>();

    @Schema(description = "导航")
    private List<ShopHomeConfigItemResult> navs = new ArrayList<>();
}
