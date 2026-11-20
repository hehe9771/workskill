/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员余额Lookup出参
 */
@Getter
@Setter
public class MemberBalanceLookupResult {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户编码")
    private Integer cid;

    @Schema(description = "昵称/姓名")
    private String name;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "脱敏手机")
    private String phoneMasked;

    @Schema(description = "关系 DOWNLINE/UPLINE")
    private String relationType;

    @Schema(description = "关系文案")
    private String relationLabel;
}
