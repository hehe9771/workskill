/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.brand.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 品牌维护查询参数
 *
 * @author 百花缭乱
 **/
@Getter
@Setter
public class ShopBrandPageParam {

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

    /** 品牌名称 */
    @Schema(description = "品牌名称")
    private String brandName;

    /** 状态 */
    @Schema(description = "状态")
    private String status;

}
