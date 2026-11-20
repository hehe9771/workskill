/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.giftcard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.marketing.modular.giftcard.entity.MarketingGiftcardProduct;

/**
 * C端礼品卡商品安全结果。
 */
@Getter
@Setter
public class MarketingGiftcardClientProductResult {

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

    public static MarketingGiftcardClientProductResult from(MarketingGiftcardProduct source) {
        MarketingGiftcardClientProductResult result = new MarketingGiftcardClientProductResult();
        result.setShopProductId(source.getShopProductId());
        result.setShopSkuId(source.getShopSkuId());
        result.setProductName(source.getProductName());
        result.setSpecDesc(source.getSpecDesc());
        result.setMainImage(source.getMainImage());
        result.setGiftQuantity(source.getGiftQuantity());
        return result;
    }
}
