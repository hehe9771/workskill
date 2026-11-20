/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.rechargefund.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * C端充值金资料
 */
@Getter
@Setter
public class MemberRechargeFundProfileResult {

    @Schema(description = "可用充值金")
    private BigDecimal rechargeCredit;

    @Schema(description = "是否开放提现")
    private Boolean withdrawEnabled;

    @Schema(description = "是否开放互转")
    private Boolean transferEnabled;
}
