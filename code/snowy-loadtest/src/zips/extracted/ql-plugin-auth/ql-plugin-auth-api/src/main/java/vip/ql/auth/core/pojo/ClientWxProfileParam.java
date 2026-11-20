/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.core.pojo;

import lombok.Getter;
import lombok.Setter;

/**
 * 微信授权资料，登录时写回头像和昵称。
 **/
@Getter
@Setter
public class ClientWxProfileParam {

    private String userId;

    private String nickname;

    private String avatar;

    /** 仅当用户还没有手机号时写入 */
    private String phone;
}
