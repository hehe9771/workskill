/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 商城商品批量审核Reject入参
 */
@Getter
@Setter
public class ShopProductBatchAuditRejectParam {

    @Schema(description = "商品ID列表")
    @NotEmpty(message = "商品ID列表不能为空")
    private List<Long> ids;

    @Schema(description = "驳回原因")
    @NotBlank(message = "驳回原因不能为空")
    private String rejectReason;
}
