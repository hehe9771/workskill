/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.param;

import lombok.Getter;
import lombok.Setter;

/**
 * 用户抽奖名单分页参数
 */
@Getter
@Setter
public class SignInUserDrawPageParam {

    private Long current;
    private Long size;
    private Long userId;
    private String userName;
}
