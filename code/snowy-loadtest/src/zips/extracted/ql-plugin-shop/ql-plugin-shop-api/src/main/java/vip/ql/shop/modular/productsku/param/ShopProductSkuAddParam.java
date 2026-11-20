/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productsku.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品SKU表添加参数
 *
 * @author 百花缭乱
 **/
@Getter
@Setter
public class ShopProductSkuAddParam {

    @Schema(description = "SKU ID，编辑时用于保留稳定引用")
    private Long id;

    /** 商品ID */
    @Schema(description = "商品ID")
    private Long productId;

    /** SKU编码 */
    @Schema(description = "SKU编码")
    private String skuCode;

    @Schema(description = "爱家商品编码")
    private String miaodaItemCode;

    @Schema(description = "爱家SKU条码")
    private String miaodaSkuBarcode;

    /** 规格描述 */
    @Schema(description = "规格描述")
    @NotBlank(message = "specDesc不能为空")
    private String specDesc;

    /** 销售单位 */
    @Schema(description = "销售单位：瓶/盒/桶/件")
    private String saleUnit;

    /** 1销售单位折合标准桶数 */
    @Schema(description = "折合标准桶数")
    private BigDecimal baseBarrelQty;

    @Schema(description = "库存类型 PIECE/BARREL，空按标准桶")
    private String inventoryUnit;

    @Schema(description = "一件销售单位对应的标准件或标准桶数量")
    private Integer inventoryQty;

    @Schema(description = "允许作为套餐子商品 Y/N")
    private String bundleComponentEnabled;

    /** 包装说明 */
    @Schema(description = "包装说明")
    private String packDesc;

    /** 规格值ID组合（逗号分隔） */
    @Schema(description = "规格值ID组合")
    private String specValueIds;

    /** 首购价 */
    @Schema(description = "首购价")
    private BigDecimal firstPrice;

    /** 复购价 */
    @Schema(description = "复购价")
    private BigDecimal repurchasePrice;

    @Schema(description = "标准价")
    private BigDecimal standardPrice;

    /** 结算价 */
    @Schema(description = "结算价")
    @NotNull(message = "costPrice不能为空")
    private BigDecimal costPrice;

    @Schema(description = "重量kg")
    private BigDecimal weight;

    @Schema(description = "体积m3")
    private BigDecimal volume;

    /** 库存 */
    @Schema(description = "库存")
    private Integer stock;

    @Schema(description = "首单库存")
    private Integer firstStock;

    @Schema(description = "复购库存")
    private Integer repurchaseStock;

    @Schema(description = "标准库存")
    private Integer standardStock;

    /** 销量 */
    @Schema(description = "销量")
    private Integer sales;

    /** 规格主图 */
    @Schema(description = "规格主图")
    private String mainImage;

    /** 是否默认规格：Y/N */
    @Schema(description = "是否默认规格：Y/N")
    @NotBlank(message = "isDefault不能为空")
    private String isDefault;

    /** 排序 */
    @Schema(description = "排序")
    private Integer sortCode;

    /** 状态 */
    @Schema(description = "状态")
    private String status;

}
