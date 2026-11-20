/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 秒杀商品添加参数
 **/
@Getter
@Setter
public class MarketingSeckillProductAddParam {

    @NotNull(message = "活动ID不能为空")
    private Long activityId;

    private Long shopProductId;

    @NotBlank(message = "秒杀标题不能为空")
    private String seckillTitle;

    private String seckillIntro;

    private String mainImage;

    private String sliderImages;

    private String description;

    private BigDecimal seckillPrice;

    private BigDecimal originalPrice;

    private BigDecimal costPrice;

    private Integer stock;

    private Integer totalLimit;

    private Integer singleBuyLimit;

    private List<Long> timeSlotIdList;

    private String listingStatus;

    private String isHot;

    private Integer sortCode;

    private List<MarketingSeckillSkuParam> skuList;
}
