/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.result;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 签到到Chance详情结果
 */
@Getter
@Setter
public class SignInChanceDetailResult extends SignInChanceItemResult {

    private List<SignInChanceDrawRecordResult> records;
}
