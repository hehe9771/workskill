/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcomment.param;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 商品评论ExportRow
 */
@Getter
@Setter
public class ShopProductCommentExportRow {

    @ExcelProperty("编号")
    private Long id;

    @ExcelProperty("评论时间")
    private Date createTime;

    @ExcelProperty("商品ID")
    private Long productId;

    @ExcelProperty("订单ID")
    private Long orderId;

    @ExcelProperty("用户编号")
    private Integer cid;

    @ExcelProperty("用户ID")
    private Long userId;

    @ExcelProperty("规格ID")
    private Long skuId;

    @ExcelProperty("商品评分1-5")
    private Integer productScore;

    @ExcelProperty("物流评分1-5")
    private Integer logisticsScore;

    @ExcelProperty("客服评分1-5")
    private Integer serviceScore;

    @ExcelProperty("评论内容")
    private String content;

    @ExcelProperty("评论图片")
    private String images;

    @ExcelProperty("虚拟评价")
    private String isVirtualLabel;

    @ExcelProperty("匿名评价")
    private String anonymousLabel;

    @ExcelProperty("点赞数")
    private Integer likeCount;

    @ExcelProperty("客服回复内容")
    private String replyContent;

    @ExcelProperty("客服回复时间")
    private Date replyTime;

    @ExcelProperty("显示状态")
    private String statusLabel;
}
