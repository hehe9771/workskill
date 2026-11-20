/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.invite.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * C端我的推广二维码
 */
@Getter
@Setter
public class MemberInviteQrcodeResult {

    @Schema(description = "邀请码（用户名 account）")
    private String inviteCode;

    @Schema(description = "邀请链接")
    private String inviteUrl;

    @Schema(description = "小程序码 PNG 的 Base64，不含 data URL 前缀。scene 为邀请人账号")
    private String imageBase64;

    @Schema(description = "二维码图片URL，一期可空")
    private String qrImageUrl;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像")
    private String avatar;
}
