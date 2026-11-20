/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 会议绑定规格
 **/
@Getter
@Setter
public class ShopMeetingProductItemParam {

    @Schema(description = "商品ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "商品不能为空")
    private Long productId;

    @Schema(description = "规格ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "规格不能为空")
    private Long skuId;

    @Schema(description = "排序")
    private Integer sortCode;
}
