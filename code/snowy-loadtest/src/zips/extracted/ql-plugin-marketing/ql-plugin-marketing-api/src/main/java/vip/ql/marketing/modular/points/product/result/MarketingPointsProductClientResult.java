/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.product.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.marketing.modular.points.product.entity.MarketingPointsProduct;

import java.math.BigDecimal;
import java.util.List;

/**
 * 营销积分商品C端出参
 */
@Getter
@Setter
@Schema(description = "C端积分商品")
public class MarketingPointsProductClientResult {

    @Schema(description = "积分商品ID")
    private Long id;
    @Schema(description = "引用的商城商品ID")
    private Long productId;
    @Schema(description = "引用的商城商品规格ID")
    private Long skuId;
    @Schema(description = "商品名称")
    private String productName;
    @Schema(description = "商品规格描述")
    private String specDesc;
    @Schema(description = "主图")
    private String mainImage;
    @Schema(description = "商品详情富文本（引用模式取商城商品描述，仅详情接口）")
    private String detailContent;
    @Schema(description = "画廊图列表（引用商城商品图片，仅详情接口，按sortCode排序）")
    private java.util.List<String> galleryImages;
    @Schema(description = "详情图列表（引用商城商品DETAIL图，仅详情接口，按sortCode排序；商品详情富文本为空时兜底展示）")
    private java.util.List<String> detailImages;
    @Schema(description = "兑换积分，0=不扣积分")
    private Integer exchangePoints;
    @Schema(description = "现金金额（积分+现金模式，0=纯积分兑换；现金部分由充值金或支付渠道组合支付，不支持余额）")
    private BigDecimal exchangeAmount;
    @Schema(description = "充值金金额（旧配置兼容，引用模式下恒为0）")
    private BigDecimal rechargeCreditAmount;
    @Schema(description = "剩余可兑库存（引用模式为商城SKU实时库存）")
    private Integer stock;
    @Schema(description = "引用商城商品配置的配送方式，逗号分隔字典值（MALL=商城配送，STORE_EXPRESS=同城配送）")
    private String deliveryMode;
    @Schema(description = "已兑数量")
    private Integer sold;
    @Schema(description = "每人限兑，0=不限")
    private Integer limitPerUser;

    public static MarketingPointsProductClientResult from(MarketingPointsProduct source, boolean includeDetail) {
        MarketingPointsProductClientResult r = new MarketingPointsProductClientResult();
        r.setId(source.getId());
        r.setProductId(source.getProductId());
        r.setSkuId(source.getSkuId());
        r.setProductName(source.getProductName());
        r.setMainImage(source.getMainImage());
        if (includeDetail) {
            r.setDetailContent(source.getDetailContent());
        }
        r.setExchangePoints(source.getExchangePoints());
        r.setExchangeAmount(source.getExchangeAmount());
        r.setRechargeCreditAmount(source.getRechargeCreditAmount());
        r.setStock(source.getStock());
        r.setSold(source.getSold());
        r.setLimitPerUser(source.getLimitPerUser());
        return r;
    }
}
