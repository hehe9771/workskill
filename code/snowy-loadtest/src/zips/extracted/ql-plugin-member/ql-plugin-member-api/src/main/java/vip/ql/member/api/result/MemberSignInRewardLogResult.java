/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 会员签到InReward流水出参
 */
@Getter
@Setter
public class MemberSignInRewardLogResult {

    private Long id;
    private BigDecimal amount;
    private String createTime;
    private String description;
    private String account;
    private Integer signedTimes;
    private Integer totalSignTimes;
}
