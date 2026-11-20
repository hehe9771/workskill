/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.param;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemberDepositHoldItem {
    private Long productId;
    private Integer quantity;
    private String depositFlag;
    private String productName;
}
