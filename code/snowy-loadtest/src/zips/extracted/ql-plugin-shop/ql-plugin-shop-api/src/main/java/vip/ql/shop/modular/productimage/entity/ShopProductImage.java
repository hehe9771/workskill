/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productimage.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 商城商品图片
 */
@Getter
@Setter
@TableName("shop_product_image")
public class ShopProductImage extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "图片URL")
    private String imageUrl;

    @Schema(description = "图片类型 MAIN/DETAIL")
    private String imageType;

    @Schema(description = "排序")
    private Integer sortCode;
}
