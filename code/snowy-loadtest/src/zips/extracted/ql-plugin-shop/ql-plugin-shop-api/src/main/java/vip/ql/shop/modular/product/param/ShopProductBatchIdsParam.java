/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 商城商品批量Ids入参
 */
@Getter
@Setter
public class ShopProductBatchIdsParam {

    @Schema(description = "商品ID列表")
    @NotEmpty(message = "商品ID列表不能为空")
    private List<Long> ids;
}
