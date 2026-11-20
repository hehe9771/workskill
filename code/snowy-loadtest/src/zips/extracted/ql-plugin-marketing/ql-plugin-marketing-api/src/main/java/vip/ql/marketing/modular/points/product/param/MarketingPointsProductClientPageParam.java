/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.product.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 营销积分商品C端分页查询参数
 */
@Getter
@Setter
public class MarketingPointsProductClientPageParam {

    @Schema(description = "当前页")
    private Integer current;

    @Schema(description = "每页条数")
    private Integer size;

    @Schema(description = "积分档位：空=全部；0_99 / 100_500 / 501_1000")
    private String range;
}
