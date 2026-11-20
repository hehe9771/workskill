/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 通道当日额度
 */
@Getter
@Setter
public class PayChannelQuotaTodayResult {

    @Schema(description = "规则当日额度")
    private Item rule;

    @Schema(description = "商户当日额度")
    private Item merchant;

    @Getter
    @Setter
    public static class Item {

        @Schema(description = "RULE 或 MERCHANT")
        private String scopeType;

        @Schema(description = "规则或商户ID")
        private Long scopeId;

        @Schema(description = "预占金额")
        private BigDecimal reservedAmount;

        @Schema(description = "已确认金额")
        private BigDecimal confirmedAmount;

        @Schema(description = "日额度，null 表示不限")
        private BigDecimal dailyQuota;
    }
}
