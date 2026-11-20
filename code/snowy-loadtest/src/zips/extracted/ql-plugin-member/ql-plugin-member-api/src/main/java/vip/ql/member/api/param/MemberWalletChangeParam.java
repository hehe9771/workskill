/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.param;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class MemberWalletChangeParam {
    private Long userId;
    private BigDecimal amount;
    private Long orderId;
    private String orderNo;
    private String remark;
    private String scene;
    private Long signPackageId;
    private Long refundId;
    private Long productId;
    private String bizId;
    private BigDecimal balance;
    private BigDecimal voucher;
    private BigDecimal subsidy;
    private Integer points;
    private String payMethod;
}
