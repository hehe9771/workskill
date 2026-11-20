/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 签到包改归属结果：剩余签到次数与剩余奖池。
 */
@Getter
@Setter
public class SignInReassignResult {

    private int remainSignTimes;
    private BigDecimal remainPoolAmount;
}
