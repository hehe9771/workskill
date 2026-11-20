/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.param;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemberPointsChangeParam {
    private Long userId;
    private int points;
    private String scene;
    private Long orderId;
    private String orderNo;
    private String bizId;
    private String remark;
    private boolean strict;
}
