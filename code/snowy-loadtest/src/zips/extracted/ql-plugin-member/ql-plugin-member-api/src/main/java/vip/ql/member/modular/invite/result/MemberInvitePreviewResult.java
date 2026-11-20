/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.invite.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * C端邀请码预览
 */
@Getter
@Setter
public class MemberInvitePreviewResult {

    @Schema(description = "邀请码")
    private String inviteCode;

    @Schema(description = "邀请人昵称")
    private String nickname;

    @Schema(description = "邀请人头像")
    private String avatar;

    @Schema(description = "是否有效")
    private boolean valid;
}
