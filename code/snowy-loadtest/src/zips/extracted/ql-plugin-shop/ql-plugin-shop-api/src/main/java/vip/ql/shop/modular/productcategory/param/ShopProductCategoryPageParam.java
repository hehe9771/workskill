/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productcategory.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品分类查询参数
 *
 * @author 百花缭乱
 **/
@Getter
@Setter
public class ShopProductCategoryPageParam {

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

    /** 父级ID */
    @Schema(description = "父级ID")
    private Long parentId;

    /** 分类名称 */
    @Schema(description = "分类名称")
    private String categoryName;

    /** 分类层级：1/2/3 */
    @Schema(description = "分类层级：1/2/3")
    private Integer level;

    /** 状态：ENABLE启用 DISABLE禁用 */
    @Schema(description = "状态")
    private String status;

}
