/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.exchange.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * C端积分兑换预览结果
 */
@Getter
@Setter
public class MarketingPointsExchangePreviewResult {

    @Schema(description = "积分商品ID")
    private Long pointsProductId;

    @Schema(description = "商品ID（引用模式=商城商品ID，存量简易模式=积分商品ID）")
    private Long productId;

    @Schema(description = "SKU ID（引用模式=商城商品规格ID，存量简易模式为空）")
    private Long skuId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "规格描述")
    private String specDesc;

    @Schema(description = "主图")
    private String mainImage;

    @Schema(description = "商品详情")
    private String detailContent;

    @Schema(description = "兑换积分，0=不扣积分")
    private Integer exchangePoints;

    @Schema(description = "现金金额（积分+现金模式，0=纯积分兑换；引用模式下现金由充值金或支付渠道组合支付，不支持余额；存量简易模式为余额扣款金额）")
    private BigDecimal exchangeAmount;

    @Schema(description = "充值金金额（存量简易模式旧配置；引用模式恒为0，不作为支付要求）")
    private BigDecimal rechargeCreditAmount;

    @Schema(description = "用户当前余额")
    private BigDecimal userBalance;

    @Schema(description = "用户当前充值金")
    private BigDecimal userRechargeCredit;

    @Schema(description = "剩余兑换库存（引用模式为商城SKU实时库存）")
    private Integer stock;

    @Schema(description = "引用商城商品配置的配送方式，逗号分隔字典值（MALL=商城配送，STORE_EXPRESS=同城配送）；存量独立商品为空")
    private String deliveryMode;

    @Schema(description = "运费（商城配送按运费模板试算，同城配送为0）")
    private BigDecimal freightAmount;

    @Schema(description = "每人限兑，0=不限")
    private Integer limitPerUser;

    @Schema(description = "用户当前积分")
    private Integer userPoints;

    @Schema(description = "用户已兑次数（不含已取消）")
    private Long userExchangedCount;
}
