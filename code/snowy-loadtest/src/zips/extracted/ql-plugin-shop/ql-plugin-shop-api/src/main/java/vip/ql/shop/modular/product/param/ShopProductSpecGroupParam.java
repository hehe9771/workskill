/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 商城商品规格分组入参
 */
@Getter
@Setter
public class ShopProductSpecGroupParam {

    @Schema(description = "规格组名称")
    @NotBlank(message = "specName不能为空")
    private String specName;

    @Schema(description = "排序")
    private Integer sortCode;

    @Schema(description = "规格值列表")
    private List<String> specValueList;
}
