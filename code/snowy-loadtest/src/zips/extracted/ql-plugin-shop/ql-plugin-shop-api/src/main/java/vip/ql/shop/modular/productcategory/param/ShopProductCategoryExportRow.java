/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcategory.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 商品分类ExportRow
 */
@Getter
@Setter
public class ShopProductCategoryExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("父级分类ID，0为顶级")
    private Long parentId;

    @ExcelProperty("分类名称")
    private String categoryName;

    @ExcelProperty("分类层级")
    private Integer level;

    @ExcelProperty("排序")
    private Integer sortCode;

    @ExcelProperty("未选中图标")
    private String icon;

    @ExcelProperty("选中图标")
    private String activeIcon;

    @ExcelProperty("状态")
    private String statusLabel;

    @ExcelProperty("创建时间")
    private Date createTime;
}
