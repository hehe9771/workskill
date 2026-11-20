/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.api.param;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class MemberBalanceChangeParam {
    private Long userId;
    private BigDecimal amount;
    private Long orderId;
    private String orderNo;
    private String remark;
    private String bizId;
}
