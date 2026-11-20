/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcategory.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品分类实体
 *
 * @author 百花缭乱
 **/
@Getter
@Setter
@TableName("shop_product_category")
public class ShopProductCategory extends CommonEntity {

    /** 主键 */
    @TableId
    @Schema(description = "主键")
    private Long id;

    /** 父级分类ID，0为顶级 */
    @Schema(description = "父级分类")
    private Long parentId;

    /** 分类名称 */
    @Schema(description = "分类名称")
    private String categoryName;

    /** 分类层级：1/2/3 */
    @Schema(description = "分类层级：")
    private Integer level;

    /** 排序 */
    @Schema(description = "排序")
    private Integer sortCode;

    /** 未选中图标 */
    @Schema(description = "未选中图标")
    private String icon;

    /** 选中图标 */
    @Schema(description = "选中图标")
    private String activeIcon;

    /** 状态：ENABLE启用 DISABLE禁用 */
    @Schema(description = "状态：")
    private String status;
}
