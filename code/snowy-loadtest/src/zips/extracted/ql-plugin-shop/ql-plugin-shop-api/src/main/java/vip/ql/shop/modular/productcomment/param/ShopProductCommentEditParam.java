/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcomment.param;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.Date;

/**
 * 商品评论表编辑参数
 *
 * @author 百花缭乱
 **/
@Getter
@Setter
public class ShopProductCommentEditParam {

    /** 主键 */
    @ExcelProperty("主键")
    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "id不能为空")
    private Long id;

    /** 商品ID */
    @ExcelProperty("商品ID")
    @Schema(description = "商品ID")
    private Long productId;

    /** 订单ID */
    @ExcelProperty("订单ID")
    @Schema(description = "订单ID")
    private Long orderId;

    /** 用户ID */
    @ExcelProperty("用户ID")
    @Schema(description = "用户ID")
    private Long userId;

    /** 规格ID */
    @ExcelProperty("规格ID")
    @Schema(description = "规格ID")
    private Long skuId;

    /** 商品评分1-5 */
    @ExcelProperty("商品评分1-5")
    @Schema(description = "商品评分1-5", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "productScore不能为空")
    @Min(value = 1, message = "productScore最小为1")
    @Max(value = 5, message = "productScore最大为5")
    private Integer productScore;

    /** 物流评分1-5 */
    @ExcelProperty("物流评分1-5")
    @Schema(description = "物流评分1-5", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "logisticsScore不能为空")
    @Min(value = 1, message = "logisticsScore最小为1")
    @Max(value = 5, message = "logisticsScore最大为5")
    private Integer logisticsScore;

    /** 客服评分1-5 */
    @ExcelProperty("客服评分1-5")
    @Schema(description = "客服评分1-5", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "serviceScore不能为空")
    @Min(value = 1, message = "serviceScore最小为1")
    @Max(value = 5, message = "serviceScore最大为5")
    private Integer serviceScore;

    /** 评论内容 */
    @ExcelProperty("评论内容")
    @Schema(description = "评论内容")
    private String content;

    /** 评论图片 */
    @ExcelProperty("评论图片")
    @Schema(description = "评论图片")
    private String images;

    /** 虚拟评价 */
    @ExcelProperty("虚拟评价")
    @Schema(description = "虚拟评价")
    private String isVirtual;

    /** 点赞数 */
    @ExcelProperty("点赞数")
    @Schema(description = "点赞数")
    private Integer likeCount;

    /** 客服回复内容 */
    @ExcelProperty("客服回复内容")
    @Schema(description = "客服回复内容")
    private String replyContent;

    /** 客服回复时间 */
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty("客服回复时间")
    @Schema(description = "客服回复时间")
    private Date replyTime;

    /** 显示状态 */
    @ExcelProperty("显示状态")
    @Schema(description = "显示状态")
    private String status;

}
