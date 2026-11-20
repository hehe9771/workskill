/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.blacklist.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员用户黑名单编辑参数
 */
@Getter
@Setter
public class MemberUserBlacklistEditParam {

    @NotNull(message = "id不能为空")
    @Schema(description = "主键")
    private Long id;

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
}
