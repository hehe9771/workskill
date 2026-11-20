/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.group.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 营销拼团SKU入参
 */
@Getter
@Setter
public class MarketingGroupSkuParam {

    private Long id;

    private Long shopSkuId;

    private String specDesc;

    private String skuImage;

    private BigDecimal costPrice;

    private BigDecimal regularPrice;

    private BigDecimal groupPrice;

    private Integer stock;

    private Integer limitCount;

    private BigDecimal weight;

    private String enabled;

    private Integer sortCode;
}
