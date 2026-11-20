/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.product.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 积分兑换商品添加参数
 */
@Getter
@Setter
public class MarketingPointsProductAddParam {

    @Schema(description = "商品名称（引用商城商品模式下由后端按所选商品补齐，无需前端传入）")
    private String productName;

    @Schema(description = "主图（引用商城商品模式下由后端按所选SKU/商品补齐，无需前端传入）")
    private String mainImage;

    @Schema(description = "商品详情")
    private String detailContent;

    @Schema(description = "商城商品ID（兼容，可空）")
    private Long productId;

    @Schema(description = "商城SKU ID（兼容，可空）")
    private Long skuId;

    @Schema(description = "兑换积分，0=不扣积分")
    @NotNull(message = "兑换积分不能为空")
    private Integer exchangePoints;

    @Schema(description = "余额金额，0=不扣余额")
    private BigDecimal exchangeAmount;

    @Schema(description = "充值金金额，0=不扣充值金")
    private BigDecimal rechargeCreditAmount;

    @Schema(description = "是否允许余额兑换 Y/N，空=允许")
    private String allowBalanceExchange;

    @Schema(description = "余额最大抵扣比例%(0-100)，已停用")
    private Integer maxBalanceDeductRatio;

    @Schema(description = "充值金最大抵扣比例%(0-100)，已停用")
    private Integer maxRechargeCreditDeductRatio;

    @Schema(description = "兑换库存（引用商城商品模式下取商城SKU实时库存，后端置空，无需前端传入）")
    private Integer stock;

    @Schema(description = "每人限兑，0=不限")
    private Integer limitPerUser;

    @Schema(description = "上架状态 ON/OFF")
    private String listingStatus;

    @Schema(description = "排序")
    private Integer sortCode;
}
