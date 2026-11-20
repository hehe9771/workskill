/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.brand.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 品牌维护ExportRow
 */
@Getter
@Setter
public class ShopBrandExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("品牌名称")
    private String brandName;

    @ExcelProperty("品牌logo")
    private String brandLogo;

    @ExcelProperty("排序")
    private Integer sortCode;

    @ExcelProperty("状态")
    private String statusLabel;

    @ExcelProperty("创建时间")
    private Date createTime;
}
