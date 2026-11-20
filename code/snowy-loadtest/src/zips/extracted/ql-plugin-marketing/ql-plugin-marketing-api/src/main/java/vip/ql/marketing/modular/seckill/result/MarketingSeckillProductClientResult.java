/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillProduct;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 营销秒杀商品C端出参
 */
@Getter
@Setter
@Schema(description = "C端秒杀商品公开信息")
public class MarketingSeckillProductClientResult {

    private Long id;
    private Long activityId;
    private Long shopProductId;
    private String seckillTitle;
    private String seckillIntro;
    private String mainImage;
    private String sliderImages;
    private String description;
    private BigDecimal seckillPrice;
    private BigDecimal originalPrice;
    private Integer stock;
    private Integer salesCount;
    private Integer totalLimit;
    private Integer singleBuyLimit;
    private String timeSlotIds;
    private String isHot;
    private String activityName;
    private String shopProductName;
    private List<Long> timeSlotIdList;
    private List<MarketingSeckillSkuClientResult> skuList;

    public static MarketingSeckillProductClientResult from(MarketingSeckillProduct source) {
        MarketingSeckillProductClientResult result = new MarketingSeckillProductClientResult();
        result.setId(source.getId());
        result.setActivityId(source.getActivityId());
        result.setShopProductId(source.getShopProductId());
        result.setSeckillTitle(source.getSeckillTitle());
        result.setSeckillIntro(source.getSeckillIntro());
        result.setMainImage(source.getMainImage());
        result.setSliderImages(source.getSliderImages());
        result.setDescription(source.getDescription());
        result.setSeckillPrice(source.getSeckillPrice());
        result.setOriginalPrice(source.getOriginalPrice());
        result.setStock(source.getStock());
        result.setSalesCount(source.getSalesCount());
        result.setTotalLimit(source.getTotalLimit());
        result.setSingleBuyLimit(source.getSingleBuyLimit());
        result.setTimeSlotIds(source.getTimeSlotIds());
        result.setIsHot(source.getIsHot());
        result.setActivityName(source.getActivityName());
        result.setShopProductName(source.getShopProductName());
        result.setTimeSlotIdList(toTimeSlotIds(source));
        result.setSkuList(source.getSkuList() == null
                ? Collections.emptyList()
                : source.getSkuList().stream()
                        .filter(sku -> "YES".equals(sku.getEnabled()))
                        .map(MarketingSeckillSkuClientResult::from)
                        .toList());
        return result;
    }

    private static List<Long> toTimeSlotIds(MarketingSeckillProduct source) {
        if (source.getTimeSlotIdList() != null) {
            return source.getTimeSlotIdList();
        }
        if (source.getTimeSlotIds() == null || source.getTimeSlotIds().isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(source.getTimeSlotIds().split(","))
                .map(String::trim)
                .filter(id -> !id.isEmpty())
                .map(Long::valueOf)
                .toList();
    }
}
