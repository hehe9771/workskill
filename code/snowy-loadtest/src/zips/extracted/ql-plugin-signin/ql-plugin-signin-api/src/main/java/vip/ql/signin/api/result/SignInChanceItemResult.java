/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 签到到ChanceItem结果
 */
@Getter
@Setter
public class SignInChanceItemResult {

    private Long id;
    private Long orderId;
    private String orderNo;
    private String createTime;
    private String status;
    private String statusLabel;
    private Integer totalChance;
    private Integer usedChance;
    private Integer remainingChance;
    private Integer dailyChance;
    private Integer todayUsedChance;
    private Integer todayRemainingChance;
    private BigDecimal totalAmount;
    private BigDecimal grantedAmount;
}
