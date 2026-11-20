/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.param;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 会员签到InCredit入参
 */
@Getter
@Setter
public class MemberSignInCreditParam {

    private Long userId;
    private BigDecimal amount;
    private Long orderId;
    private String orderNo;
    private Long signPackageId;
    private Long productId;
    private String identityTagSnapshot;
    private Integer experienceSeq;

    /** 幂等键。签到余额为 signin:{userId}:{packageId}:{第几次} */
    private String bizId;
}
