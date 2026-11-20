/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.param;

import lombok.Getter;
import lombok.Setter;

/**
 * 用户抽奖名单保存/删除参数
 */
@Getter
@Setter
public class SignInUserDrawSaveParam {

    private Long id;
    private Long userId;
    private String userName;
    private String oneClickOverride;
    private String autoDrawTime;
}
