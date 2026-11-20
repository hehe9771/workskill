/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 会员用户批次Update入参
 */
@Getter
@Setter
public class MemberUserBatchUpdateParam {

    @NotEmpty(message = "用户ID列表不能为空")
    @Schema(description = "用户ID列表")
    private List<Long> userIds;

    @Schema(description = "身份标签")
    private String identityTag;

    @Schema(description = "会员特殊身份")
    private String specialIdentity;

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
