/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品维护查询参数
 *
 * @author 百花缭乱
 **/
@Getter
@Setter
public class ShopProductPageParam {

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
    private Long id;

    /** 分类ID */
    @Schema(description = "分类ID")
    private Long categoryId;

    /** 商品名称 */
    @Schema(description = "商品名称")
    private String productName;

    /** 商品编码 */
    @Schema(description = "商品编码")
    private String productCode;

    /** 品牌 */
    @Schema(description = "品牌")
    private Long brandId;

    /** 热门推荐 */
    @Schema(description = "热门推荐")
    private String isHot;

    /** 新品 */
    @Schema(description = "新品")
    private String isNew;

    /** 上架状态 */
    @Schema(description = "上架状态")
    private String status;

    /** 供应商ID */
    @Schema(description = "供应商ID")
    private Long supplierId;

    /** 添加来源 PLATFORM/SUPPLIER */
    @Schema(description = "添加来源 PLATFORM/SUPPLIER")
    private String addSource;

    /** 排除的状态（未指定 status 时生效，如商品管理默认排除待审核） */
    @Schema(description = "排除的状态")
    private String excludeStatus;

    /** 快捷 Tab：ALL/ON/OFF/DELETED */
    @Schema(description = "快捷 Tab")
    private String quickTab;

    /** SKU 编码（模糊） */
    @Schema(description = "SKU编码")
    private String skuCode;

    /** 是否配置最小SKU：Y 至少有一个可组合套餐的 SKU，N 没有 */
    @Schema(description = "是否配置最小SKU Y/N")
    private String minSku;

    /** 低库存筛选阈值（stock <= stockLt） */
    @Schema(description = "库存上限（低库存筛选）")
    private Integer stockLt;

    /** 批量商品ID（逗号分隔，精确 in 查询） */
    @Schema(description = "批量商品ID，逗号分隔")
    private String productIds;

}
