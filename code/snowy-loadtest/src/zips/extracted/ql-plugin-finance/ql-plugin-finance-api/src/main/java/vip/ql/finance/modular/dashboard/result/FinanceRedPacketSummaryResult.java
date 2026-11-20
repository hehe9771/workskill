/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 财务RedPacket汇总出参
 */
@Getter
@Setter
public class FinanceRedPacketSummaryResult {

    @Schema(description = "红包池总额")
    private BigDecimal poolTotal;

    @Schema(description = "总抽奖次数")
    private Long totalDrawTimes;

    @Schema(description = "剩余可抽金额")
    private BigDecimal remainAmount;

    @Schema(description = "待抽次数")
    private Long remainDrawTimes;

    @Schema(description = "累计发放")
    private BigDecimal totalDrawn;

    @Schema(description = "累计笔数")
    private Long totalCount;

    @Schema(description = "本月发放")
    private BigDecimal monthDrawn;

    @Schema(description = "本月笔数")
    private Long monthCount;

    @Schema(description = "今日发放")
    private BigDecimal todayDrawn;

    @Schema(description = "今日笔数")
    private Long todayCount;
}
