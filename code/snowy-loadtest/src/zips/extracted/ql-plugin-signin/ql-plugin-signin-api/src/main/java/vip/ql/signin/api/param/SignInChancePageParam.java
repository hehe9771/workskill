/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.param;

import lombok.Getter;
import lombok.Setter;

/**
 * 签到到Chance分页查询参数
 */
@Getter
@Setter
public class SignInChancePageParam {

    private Integer current;
    private Integer size;
    private String status;
    private String startDate;
    private String endDate;
}
