/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.login.service;

import lombok.Getter;
import lombok.Setter;

/**
 * 微信小程序 jscode2session 结果
 *
 * @author lyq
 **/
@Getter
@Setter
public class AuthWxMiniSession {

    private String openid;

    private String unionid;

    private String sessionKey;
}
