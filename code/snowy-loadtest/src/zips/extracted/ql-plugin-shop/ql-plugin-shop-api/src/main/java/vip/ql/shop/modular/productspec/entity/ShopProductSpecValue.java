/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productspec.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 商城商品规格值
 */
@Getter
@Setter
@TableName("shop_product_spec_value")
public class ShopProductSpecValue extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "规格组ID")
    private Long specId;

    @Schema(description = "规格值")
    private String specValue;

    @Schema(description = "排序")
    private Integer sortCode;
}
