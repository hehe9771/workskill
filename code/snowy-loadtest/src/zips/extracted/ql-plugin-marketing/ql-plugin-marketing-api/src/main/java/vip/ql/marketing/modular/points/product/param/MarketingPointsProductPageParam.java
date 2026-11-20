/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.product.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 积分兑换商品分页参数
 */
@Getter
@Setter
public class MarketingPointsProductPageParam {

    @Schema(description = "当前页")
    private Integer current;

    @Schema(description = "每页条数")
    private Integer size;

    @Schema(description = "商城商品ID")
    private Long productId;

    @Schema(description = "上架状态 ON/OFF")
    private String listingStatus;

    @Schema(description = "关键词（商品ID）")
    private String searchKey;

    @Schema(description = "排序字段")
    private String sortField;

    @Schema(description = "排序方式")
    private String sortOrder;
}
