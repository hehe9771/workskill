/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.product.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 积分兑换商品上架状态变更参数
 */
@Getter
@Setter
public class MarketingPointsProductChangeListingStatusParam {

    @Schema(description = "主键")
    @NotNull(message = "id不能为空")
    private Long id;

    @Schema(description = "上架状态 ON/OFF")
    @NotBlank(message = "上架状态不能为空")
    private String listingStatus;
}
