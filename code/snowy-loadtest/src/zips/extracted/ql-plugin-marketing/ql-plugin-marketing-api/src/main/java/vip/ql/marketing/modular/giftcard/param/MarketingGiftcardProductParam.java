/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 兑换卡商品参数
 **/
@Getter
@Setter
public class MarketingGiftcardProductParam {

    @Schema(description = "商品ID")
    private Long shopProductId;

    @Schema(description = "SKU ID")
    private Long shopSkuId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "规格描述")
    private String specDesc;

    @Schema(description = "商品图")
    private String mainImage;

    @Schema(description = "赠送数量")
    private Integer giftQuantity;

    @Schema(description = "排序")
    private Integer sortCode;
}
