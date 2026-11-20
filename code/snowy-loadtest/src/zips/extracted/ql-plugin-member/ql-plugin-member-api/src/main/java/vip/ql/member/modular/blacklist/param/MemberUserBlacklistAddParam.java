/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.blacklist.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员用户黑名单新增参数
 */
@Getter
@Setter
public class MemberUserBlacklistAddParam {

    @NotNull(message = "用户ID不能为空")
    @Schema(description = "C端用户ID")
    private Long userId;

    @Schema(description = "是否能支付 Y/N")
    private String canPay;

    @Schema(description = "是否能积分兑换 Y/N")
    private String canPointsExchange;

    @Schema(description = "是否禁用登录 Y/N")
    private String disabled;

    @Schema(description = "是否能提现 Y/N")
    private String canWithdraw;

    @Schema(description = "是否能转赠 Y/N")
    private String canTransfer;

    private String reasonCategory;

    private String reason;

    private String duration;

    @Schema(hidden = true)
    private String operatorName;
}
