/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productbundle.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 商城套餐ComponentOption
 */
@Getter
@Setter
public class ShopBundleComponentOption {
    private Long productId;
    private String productName;
    private String productType;
    private Long skuId;
    private String skuCode;
    private String specDesc;
    private String saleUnit;
    private BigDecimal baseBarrelQty;
    private Integer stock;
    private String mainImage;
}
