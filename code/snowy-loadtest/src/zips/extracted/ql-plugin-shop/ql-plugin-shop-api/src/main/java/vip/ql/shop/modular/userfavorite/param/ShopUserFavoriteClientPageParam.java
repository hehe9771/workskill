/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.userfavorite.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 商城用户收藏C端分页查询参数
 */
@Getter
@Setter
@Schema(description = "C端收藏分页参数")
public class ShopUserFavoriteClientPageParam {

    @Schema(description = "商品ID")
    private Long productId;
}
