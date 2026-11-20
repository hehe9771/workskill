/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productsku.param;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品SKU表编辑参数
 *
 * @author 百花缭乱
 **/
@Getter
@Setter
public class ShopProductSkuEditParam {

    /** 主键 */
    @ExcelProperty("主键")
    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "id不能为空")
    private Long id;

    /** 商品ID */
    @ExcelProperty("商品ID")
    @Schema(description = "商品ID")
    private Long productId;

    /** SKU编码 */
    @ExcelProperty("SKU编码")
    @Schema(description = "SKU编码")
    private String skuCode;

    @Schema(description = "爱家商品编码")
    private String miaodaItemCode;

    @Schema(description = "爱家SKU条码")
    private String miaodaSkuBarcode;

    /** 规格描述 */
    @ExcelProperty("规格描述")
    @Schema(description = "规格描述")
    private String specDesc;

    @ExcelProperty("销售单位")
    @Schema(description = "销售单位")
    private String saleUnit;

    @ExcelProperty("折合标准桶")
    @Schema(description = "折合标准桶数")
    private BigDecimal baseBarrelQty;

    @ExcelProperty("库存类型")
    @Schema(description = "库存类型 PIECE/BARREL，空按标准桶")
    private String inventoryUnit;

    @ExcelProperty("库存数量")
    @Schema(description = "一件销售单位对应的标准件或标准桶数量")
    private Integer inventoryQty;

    @ExcelProperty("包装说明")
    @Schema(description = "包装说明")
    private String packDesc;

    /** 首购价 */
    @ExcelProperty("首购价")
    @Schema(description = "首购价")
    private BigDecimal firstPrice;

    /** 复购价 */
    @ExcelProperty("复购价")
    @Schema(description = "复购价")
    private BigDecimal repurchasePrice;

    @ExcelProperty("标准价")
    @Schema(description = "标准价")
    private BigDecimal standardPrice;

    /** 结算价 */
    @ExcelProperty("结算价")
    @Schema(description = "结算价")
    private BigDecimal costPrice;

    @ExcelProperty("重量kg")
    @Schema(description = "重量kg")
    private BigDecimal weight;

    @ExcelProperty("体积m3")
    @Schema(description = "体积m3")
    private BigDecimal volume;

    /** 库存 */
    @ExcelProperty("库存")
    @Schema(description = "库存")
    private Integer stock;

    @ExcelProperty("首单库存")
    @Schema(description = "首单库存")
    private Integer firstStock;

    @ExcelProperty("复购库存")
    @Schema(description = "复购库存")
    private Integer repurchaseStock;

    @ExcelProperty("标准库存")
    @Schema(description = "标准库存")
    private Integer standardStock;

    /** 销量 */
    @ExcelProperty("销量")
    @Schema(description = "销量")
    private Integer sales;

    /** 规格主图 */
    @ExcelProperty("规格主图")
    @Schema(description = "规格主图")
    private String mainImage;

    /** 是否默认规格：Y/N */
    @ExcelProperty("是否默认规格")
    @Schema(description = "是否默认规格：Y/N")
    private String isDefault;

    /** 排序 */
    @ExcelProperty("排序")
    @Schema(description = "排序")
    private Integer sortCode;

    /** 状态 */
    @ExcelProperty("状态")
    @Schema(description = "状态")
    private String status;

}
