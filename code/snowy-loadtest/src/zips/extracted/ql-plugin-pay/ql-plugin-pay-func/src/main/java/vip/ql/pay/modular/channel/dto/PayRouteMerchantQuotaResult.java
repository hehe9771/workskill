/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 规则绑定商户额度
 */
@Getter
@Setter
public class PayRouteMerchantQuotaResult {

    @Schema(description = "规则ID")
    private Long ruleId;

    @Schema(description = "通道日额度")
    private BigDecimal ruleDailyQuota;

    @Schema(description = "商户ID")
    private Long merchantId;

    @Schema(description = "商户日额度")
    private BigDecimal merchantDailyQuota;

    @Schema(description = "商户状态")
    private Integer merchantStatus;

    @Schema(description = "绑定状态")
    private Integer bindStatus;
}
