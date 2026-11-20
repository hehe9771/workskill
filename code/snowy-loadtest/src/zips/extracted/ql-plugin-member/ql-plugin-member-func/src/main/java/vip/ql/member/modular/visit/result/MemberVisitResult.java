package vip.ql.member.modular.visit.result;

import lombok.Getter;
import lombok.Setter;

/**
 * 一条访问或足迹。
 */
@Getter
@Setter
public class MemberVisitResult {

    private Long id;
    private String visitKind;
    private Long targetId;
    private String content;
    private String createTime;
}
