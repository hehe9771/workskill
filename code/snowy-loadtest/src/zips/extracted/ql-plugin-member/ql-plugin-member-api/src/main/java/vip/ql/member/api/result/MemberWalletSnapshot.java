/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class MemberWalletSnapshot {
    private Long id;
    private BigDecimal balance;
    private Integer points;
    private BigDecimal voucherBalance;
    private BigDecimal subsidyBalance;
    private BigDecimal healthVoucherBalance;
    private BigDecimal refundCredit;
    private BigDecimal rechargeCredit;
    private String identityTag;
    private String benefitLevel;
}
