/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.userfavorite.param;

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
 * 用户收藏编辑参数
 *
 * @author 百花缭乱
 **/
@Getter
@Setter
public class ShopUserFavoriteEditParam {

    /** 主键 */
    @ExcelProperty("主键")
    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "id不能为空")
    private Long id;

    /** 用户ID */
    @ExcelProperty("用户ID")
    @Schema(description = "用户ID")
    private Long userId;

    /** 商品ID */
    @ExcelProperty("商品ID")
    @Schema(description = "商品ID")
    private Long productId;

}
