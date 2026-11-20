/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.producttag.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 商品-标签关联
 **/
@Getter
@Setter
@TableName("shop_product_tag_rel")
public class ShopProductTagRel extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "标签ID")
    private Long tagId;
}
