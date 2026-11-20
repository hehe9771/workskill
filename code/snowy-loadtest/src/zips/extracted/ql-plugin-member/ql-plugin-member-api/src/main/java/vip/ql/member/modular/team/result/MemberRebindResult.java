/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.team.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 推荐人改绑同步结果。
 */
@Getter
@Setter
public class MemberRebindResult {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "推荐人用户ID")
    private Long parentUserId;

    @Schema(description = "闭包状态 READY/REBUILDING")
    private String closureStatus;

    @Schema(description = "改绑版本")
    private Long relationVersion;
}
