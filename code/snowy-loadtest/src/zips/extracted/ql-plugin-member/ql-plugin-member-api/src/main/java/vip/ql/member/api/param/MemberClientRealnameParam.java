/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.param;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemberClientRealnameParam {
    private Long userId;
    private String realName;
    private String idCardType;
    private String idCardNumber;
}
