/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.result;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemberLogTableStats {
    private Long lastTimeMillis;
    private long count;
}
