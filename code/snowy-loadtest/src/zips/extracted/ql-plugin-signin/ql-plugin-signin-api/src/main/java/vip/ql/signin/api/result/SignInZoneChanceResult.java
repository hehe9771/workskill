/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.result;

import lombok.Getter;
import lombok.Setter;

/**
 * 签到到ZoneChance结果
 */
@Getter
@Setter
public class SignInZoneChanceResult {

    private String account;
    private String label;
    private Integer remainingChance;
    private Integer todayRemainingChance;
    private Boolean showOneClick;
}
