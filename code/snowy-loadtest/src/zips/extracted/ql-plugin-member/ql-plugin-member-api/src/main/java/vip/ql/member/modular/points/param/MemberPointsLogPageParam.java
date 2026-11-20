/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.points.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 积分流水分页参数
 */
@Getter
@Setter
public class MemberPointsLogPageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "场景")
    private String scene;

    @Schema(description = "起始时间")
    private String startTime;

    @Schema(description = "结束时间")
    private String endTime;
}
