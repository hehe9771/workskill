/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 余额转账分页参数
 */
@Getter
@Setter
public class MemberBalanceTransferPageParam {

    @Schema(description = "转出用户ID")
    private Long fromUserId;

    @Schema(description = "转出角色ID")
    private Long fromRoleId;

    @Schema(description = "转入用户ID")
    private Long toUserId;

    @Schema(description = "用户ID（转出或转入）")
    private Long userId;

    @Schema(description = "转账单号")
    private String transferNo;

    @Schema(description = "状态 SUCCESS/RISK_REJECTED")
    private String status;

    @Schema(description = "是否触发风控 Y/N")
    private String riskFlag;

    @Schema(description = "风控类型 R1-R5")
    private String riskCode;

	@Schema(description = "起始时间")
	private String startTime;

	@Schema(description = "结束时间")
	private String endTime;

	@Schema(description = "转账类型 PLATFORM_TO_USER/USER_TO_USER/USER_TO_PLATFORM")
	private String transferType;

	@Schema(description = "当前页")
	private Long current;

	@Schema(description = "每页条数")
	private Long size;
}
