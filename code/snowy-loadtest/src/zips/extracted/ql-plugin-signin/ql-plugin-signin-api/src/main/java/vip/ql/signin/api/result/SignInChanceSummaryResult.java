/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.result;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 签到到ChanceSummary结果
 */
@Getter
@Setter
public class SignInChanceSummaryResult {

    private Integer totalChance;
    private Integer usedChance;
    private Integer remainingChance;
    private Integer todayChance;
    private Integer todayUsedChance;
    private Integer todayRemainingChance;
    private Integer orderCount;
    private String oneClickButtonText;
    private List<SignInZoneChanceResult> zones;
}
