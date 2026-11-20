/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.homebanner.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 首页轮播分页
 */
@Getter
@Setter
public class ShopHomeBannerPageParam {

    @Schema(description = "文字")
    private String title;

    @Schema(description = "状态")
    private String status;
}
