package vip.ql.member.modular.visit.param;

import lombok.Getter;
import lombok.Setter;

/**
 * 后台按会员和时间查访问足迹。
 */
@Getter
@Setter
public class MemberVisitPageParam {

    private Long userId;
    private String visitKind;
    private String startTime;
    private String endTime;
    private Long current;
    private Long size;
}
