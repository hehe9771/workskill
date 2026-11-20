/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.result;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 签到到ActiveRemainItem结果
 */
@Getter
@Setter
public class SignInActiveRemainItemResult {

    private Long userId;
    private BigDecimal remainAmount;
}
