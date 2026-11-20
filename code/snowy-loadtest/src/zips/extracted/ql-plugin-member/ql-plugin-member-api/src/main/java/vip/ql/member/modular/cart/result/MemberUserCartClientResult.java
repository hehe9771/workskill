/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.cart.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.member.modular.cart.entity.MemberUserCart;

import java.math.BigDecimal;

/**
 * C端购物车结果。
 */
@Getter
@Setter
public class MemberUserCartClientResult {

    @Schema(description = "主键")
    private Long id;
    @Schema(description = "商品ID")
    private Long productId;
    @Schema(description = "SKU ID")
    private Long skuId;
    @Schema(description = "数量")
    private Integer quantity;
    @Schema(description = "起购数量，空按1")
    private Integer minBuyQty;
    @Schema(description = "商品名称")
    private String productName;
    @Schema(description = "规格描述")
    private String specDesc;
    @Schema(description = "主图")
    private String mainImage;
    @Schema(description = "单价")
    private BigDecimal price;
    @Schema(description = "SKU库存")
    private Integer skuStock;
    @Schema(description = "商品形态 SINGLE/BUNDLE/VIRTUAL")
    private String productForm;
    @Schema(description = "商品配送方式字典值，逗号分隔")
    private String deliveryMode;
    @Schema(description = "供应商ID")
    private Long supplierId;
    @Schema(description = "失效原因")
    private String invalidReason;
    @Schema(description = "失效说明")
    private String invalidMessage;

    public static MemberUserCartClientResult from(MemberUserCart source) {
        MemberUserCartClientResult result = new MemberUserCartClientResult();
        result.setId(source.getId());
        result.setProductId(source.getProductId());
        result.setSkuId(source.getSkuId());
        result.setQuantity(source.getQuantity());
        result.setMinBuyQty(source.getMinBuyQty() == null || source.getMinBuyQty() < 1 ? 1 : source.getMinBuyQty());
        result.setProductName(source.getProductName());
        result.setSpecDesc(source.getSpecDesc());
        result.setMainImage(source.getMainImage());
        result.setPrice(source.getPrice());
        result.setSkuStock(source.getSkuStock());
        result.setProductForm(source.getProductForm());
        result.setDeliveryMode(source.getDeliveryMode());
        result.setSupplierId(source.getSupplierId());
        result.setInvalidReason(source.getInvalidReason());
        result.setInvalidMessage(source.getInvalidMessage());
        return result;
    }
}
