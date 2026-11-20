/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcomment.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品评论表查询参数
 *
 * @author 百花缭乱
 **/
@Getter
@Setter
public class ShopProductCommentPageParam {

    /** 当前页 */
    @Schema(description = "当前页码")
    private Integer current;

    /** 每页条数 */
    @Schema(description = "每页条数")
    private Integer size;

    /** 排序字段 */
    @Schema(description = "排序字段，字段驼峰名称，如：userName")
    private String sortField;

    /** 排序方式 */
    @Schema(description = "排序方式，升序：ASCEND；降序：DESCEND")
    private String sortOrder;

    /** 关键词 */
    @Schema(description = "关键词")
    private String searchKey;

    /** 商品ID */
    @Schema(description = "商品ID")
    private Long productId;

    /** 订单ID */
    @Schema(description = "订单ID")
    private Long orderId;

    /** 用户ID */
    @Schema(description = "用户ID")
    private Long userId;

    /** 规格ID */
    @Schema(description = "规格ID")
    private Long skuId;

    /** 虚拟评价 */
    @Schema(description = "虚拟评价")
    private String isVirtual;

    /** 显示状态 */
    @Schema(description = "显示状态")
    private String status;

}
