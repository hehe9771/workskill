/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productperf.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 商城商品业绩Step入参
 */
@Getter
@Setter
public class ShopProductPerfStepParam {

    @Schema(description = "排序")
    private Integer sortCode;

    @Schema(description = "所需直推业绩")
    private BigDecimal requiredDirectPerf;

    @Schema(description = "可购买件数")
    private Integer quotaQty;
}
