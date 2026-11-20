/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.marketing.modular.seckill.entity.MarketingSeckillSku;

import java.math.BigDecimal;

/**
 * 营销秒杀SKUC端出参
 */
@Getter
@Setter
@Schema(description = "C端秒杀规格公开信息")
public class MarketingSeckillSkuClientResult {

    private Long id;
    private String specDesc;
    private String skuImage;
    private BigDecimal seckillPrice;
    private BigDecimal originalPrice;
    private Integer stock;
    private Integer salesCount;

    public static MarketingSeckillSkuClientResult from(MarketingSeckillSku source) {
        MarketingSeckillSkuClientResult result = new MarketingSeckillSkuClientResult();
        result.setId(source.getId());
        result.setSpecDesc(source.getSpecDesc());
        result.setSkuImage(source.getSkuImage());
        result.setSeckillPrice(source.getSeckillPrice());
        result.setOriginalPrice(source.getOriginalPrice());
        result.setStock(source.getStock());
        result.setSalesCount(source.getSalesCount());
        return result;
    }
}
