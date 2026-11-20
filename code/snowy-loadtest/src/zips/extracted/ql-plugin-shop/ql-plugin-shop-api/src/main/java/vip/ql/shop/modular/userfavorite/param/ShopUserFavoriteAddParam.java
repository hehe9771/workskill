/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.userfavorite.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户收藏添加参数
 *
 * @author 百花缭乱
 **/
@Getter
@Setter
public class ShopUserFavoriteAddParam {

    /** 用户ID */
    @Schema(description = "用户ID")
    private Long userId;

    /** 商品ID */
    @Schema(description = "商品ID")
    private Long productId;

}
