/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 按用户编码查到的会员摘要
 */
@Getter
@Setter
public class MemberUserBriefResult {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户编码")
    private Integer cid;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "用户状态 ENABLE/DISABLE")
    private String userStatus;
}
