/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class MemberAmountCountResult {
    private BigDecimal total;
    private long count;
}
