/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.group.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.marketing.modular.group.entity.MarketingGroupSku;

import java.math.BigDecimal;

/**
 * 营销拼团SKUC端出参
 */
@Getter
@Setter
@Schema(description = "C端拼团规格公开信息")
public class MarketingGroupSkuClientResult {

    private Long id;
    private String specDesc;
    private String skuImage;
    private BigDecimal regularPrice;
    private BigDecimal groupPrice;
    private Integer stock;
    private Integer limitCount;
    private BigDecimal weight;

    public static MarketingGroupSkuClientResult from(MarketingGroupSku source) {
        MarketingGroupSkuClientResult result = new MarketingGroupSkuClientResult();
        result.setId(source.getId());
        result.setSpecDesc(source.getSpecDesc());
        result.setSkuImage(source.getSkuImage());
        result.setRegularPrice(source.getRegularPrice());
        result.setGroupPrice(source.getGroupPrice());
        result.setStock(source.getStock());
        result.setLimitCount(source.getLimitCount());
        result.setWeight(source.getWeight());
        return result;
    }
}
