/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 会员抽奖明细（机会摘要 + 每次抽奖记录）
 */
@Getter
@Setter
public class MemberUserLotteryDetailResult extends MemberUserLotteryItemResult {

    @Schema(description = "每次抽奖入账记录")
    private List<MemberUserLotteryDrawRecordResult> records;
}
