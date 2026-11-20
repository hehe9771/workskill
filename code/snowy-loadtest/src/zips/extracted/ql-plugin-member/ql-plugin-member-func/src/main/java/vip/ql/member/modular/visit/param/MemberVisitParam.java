package vip.ql.member.modular.visit.param;

import lombok.Getter;
import lombok.Setter;

/**
 * C端上报一次访问或足迹。
 */
@Getter
@Setter
public class MemberVisitParam {

    private String visitKind;
    private Long targetId;
    private String content;
    private String anonymousKey;
}
