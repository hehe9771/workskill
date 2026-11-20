/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.userfavorite.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 用户收藏ExportRow
 */
@Getter
@Setter
public class ShopUserFavoriteExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("用户编号")
    private Integer cid;

    @ExcelProperty("用户ID")
    private Long userId;

    @ExcelProperty("商品ID")
    private Long productId;

    @ExcelProperty("收藏时间")
    private Date createTime;
}
