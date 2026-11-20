/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.brand.param;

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
 * 品牌维护编辑参数
 *
 * @author 百花缭乱
 **/
@Getter
@Setter
public class ShopBrandEditParam {

    /** 主键 */
    @ExcelProperty("主键")
    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "id不能为空")
    private Long id;

    /** 租户ID */
    @ExcelProperty("租户ID")
    @Schema(description = "租户ID")
    private String tenantId;

    /** 品牌名称 */
    @ExcelProperty("品牌名称")
    @Schema(description = "品牌名称")
    private String brandName;

    /** 品牌logo */
    @ExcelProperty("品牌logo")
    @Schema(description = "品牌logo")
    private String brandLogo;

    /** 排序 */
    @ExcelProperty("排序")
    @Schema(description = "排序")
    private Integer sortCode;

    /** 状态 */
    @ExcelProperty("状态")
    @Schema(description = "状态")
    private String status;

}
