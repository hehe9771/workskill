/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productsku.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品SKU表查询参数
 *
 * @author 百花缭乱
 **/
@Getter
@Setter
public class ShopProductSkuPageParam {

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

    /** SKU编码 */
    @Schema(description = "SKU编码")
    private String skuCode;

    /** 状态 */
    @Schema(description = "状态")
    private String status;

}
