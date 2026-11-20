/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 会员单次抽奖入账记录
 */
@Getter
@Setter
public class MemberUserLotteryDrawRecordResult {

    @Schema(description = "余额流水ID")
    private Long id;

    @Schema(description = "入账金额")
    private BigDecimal amount;

    @Schema(description = "创建时间（yyyy-MM-dd HH:mm:ss）")
    private String createTime;

    @Schema(description = "说明")
    private String description;

    @Schema(description = "入账账户")
    private String account;

    @Schema(description = "本次是第几次签到")
    private Integer signedTimes;

    @Schema(description = "签到包总次数")
    private Integer totalSignTimes;
}
