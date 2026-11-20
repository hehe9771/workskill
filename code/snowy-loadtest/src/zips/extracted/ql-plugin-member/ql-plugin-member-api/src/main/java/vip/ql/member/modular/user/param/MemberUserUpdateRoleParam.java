/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员用户Update角色入参
 */
@Getter
@Setter
public class MemberUserUpdateRoleParam {

    @NotNull(message = "userId不能为空")
    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "身份标签")
    private String identityTag;

    @Schema(description = "角色编码（保存时传入，与 specialIdentity 同步）")
    private String beneficiaryCode;

    @Schema(description = "管辖省")
    private String regionProvince;

    @Schema(description = "管辖市")
    private String regionCity;

    @Schema(description = "管辖区县")
    private String regionDistrict;

    @Schema(description = "佣金计算开关 Y/N")
    private String commissionCalcEnabled;

    @Schema(description = "绑定服务商ID")
    private Long boundServiceProviderId;
}
