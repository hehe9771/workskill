/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.param;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 秒杀规格参数
 **/
@Getter
@Setter
public class MarketingSeckillSkuParam {

    private Long id;

    private Long shopSkuId;

    private String specDesc;

    private String skuImage;

    private BigDecimal seckillPrice;

    private BigDecimal originalPrice;

    private Integer stock;

    private String enabled;

    private Integer sortCode;
}
