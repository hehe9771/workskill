/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productspec.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.util.List;

/**
 * 商城商品规格
 */
@Getter
@Setter
@TableName("shop_product_spec")
public class ShopProductSpec extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "规格组名称")
    private String specName;

    @Schema(description = "排序")
    private Integer sortCode;

    @Schema(description = "规格值列表")
    @TableField(exist = false)
    private List<ShopProductSpecValue> specValueList;
}
