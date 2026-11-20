/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productbundle.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 商城商品套餐明细
 */
@Getter
@Setter
@TableName("shop_product_bundle_item")
public class ShopProductBundleItem extends CommonEntity {
    @TableId
    private Long id;
    private String tenantId;
    private Long bundleProductId;
    private Long bundleSkuId;
    private Long componentProductId;
    private Long componentSkuId;
    @Schema(description = "一份套餐包含的子SKU数量")
    private Integer componentQuantity;
    private Integer sortCode;
}
