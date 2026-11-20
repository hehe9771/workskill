/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class MemberLevelOption {
    private Long id;
    private String code;
    private String name;
    private BigDecimal discountRate;
}
