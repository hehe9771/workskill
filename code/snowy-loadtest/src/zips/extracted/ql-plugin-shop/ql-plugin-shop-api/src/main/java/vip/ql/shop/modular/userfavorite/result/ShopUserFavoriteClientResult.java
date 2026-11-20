/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.userfavorite.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 商城用户收藏C端出参
 */
@Getter
@Setter
@Schema(description = "C端收藏结果")
public class ShopUserFavoriteClientResult {

    private Long id;

    private Long productId;

    private Date createTime;
}
