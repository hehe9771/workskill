/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcategory.param;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品分类编辑参数
 *
 * @author 百花缭乱
 **/
@Getter
@Setter
public class ShopProductCategoryEditParam {

    /** 主键 */
    @ExcelProperty("主键")
    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "id不能为空")
    private Long id;

    /** 父级分类ID，0为顶级 */
    @ExcelProperty("父级分类ID，0为顶级")
    @Schema(description = "父级分类ID，0为顶级", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "parentId不能为空")
    private Long parentId;

    /** 分类名称 */
    @ExcelProperty("分类名称")
    @Schema(description = "分类名称")
    private String categoryName;

    /** 分类层级：1/2/3 */
    @ExcelProperty("分类层级")
    @Schema(description = "分类层级：1/2/3")
    private Integer level;

    /** 排序 */
    @ExcelProperty("排序")
    @Schema(description = "排序")
    private Integer sortCode;

    /** 未选中图标 */
    @ExcelProperty("未选中图标")
    @Schema(description = "未选中图标")
    private String icon;

    /** 选中图标 */
    @ExcelProperty("选中图标")
    @Schema(description = "选中图标")
    private String activeIcon;

    /** 状态：ENABLE启用 DISABLE禁用 */
    @ExcelProperty("状态：ENABLE启用 DISABLE禁用")
    @Schema(description = "状态：ENABLE启用 DISABLE禁用")
    private String status;

}
