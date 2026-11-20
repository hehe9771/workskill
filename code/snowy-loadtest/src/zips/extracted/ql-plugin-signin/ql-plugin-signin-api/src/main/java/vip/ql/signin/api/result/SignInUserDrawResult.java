/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.result;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * 用户抽奖名单结果
 */
@Getter
@Setter
public class SignInUserDrawResult {

    private Long id;
    private Long userId;
    private String userName;
    private String oneClickOverride;
    private String autoDrawTime;
    private LocalDate lastAutoDrawDate;
}
