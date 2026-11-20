/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员提现记录分页
 */
@Getter
@Setter
public class MemberUserCashPageParam {

    @Schema(description = "用户ID")
    @NotNull(message = "userId不能为空")
    private Long userId;

    @Schema(description = "当前页")
    private Long current;

    @Schema(description = "每页条数")
    private Long size;

    @Schema(description = "资产类型 BALANCE/COMMISSION/REFUND_CREDIT/RECHARGE_CREDIT/CASH_EARNINGS")
    private String assetType;

    @Schema(description = "审核状态 PENDING/APPROVED/REJECTED/CANCELED")
    private String applyStatus;

    @Schema(description = "打款状态 WAIT/PROCESSING/COMPLETED/FAILED")
    private String payStatus;

    @Schema(description = "申请开始时间 yyyy-MM-dd HH:mm:ss")
    private String createTimeStart;

    @Schema(description = "申请结束时间 yyyy-MM-dd HH:mm:ss")
    private String createTimeEnd;
}
