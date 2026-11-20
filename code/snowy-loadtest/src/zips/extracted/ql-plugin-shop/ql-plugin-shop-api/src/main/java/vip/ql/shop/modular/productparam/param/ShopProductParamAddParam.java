/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productparam.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 商品参数添加参数
 **/
@Getter
@Setter
public class ShopProductParamAddParam {

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "参数名")
    private String paramName;

    @Schema(description = "参数值")
    private String paramValue;

    @Schema(description = "排序")
    private Integer sortCode;
}
