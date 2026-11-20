/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.login.service;

import vip.ql.auth.modular.login.param.AuthWxMiniLoginParam;
import vip.ql.auth.modular.login.result.AuthWxMiniLoginResult;

/**
 * 微信小程序登录
 *
 * @author lyq
 **/
public interface AuthWxMiniLoginService {

    /**
     * 小程序一键登录。第一次登录的新用户 firstLogin=true，需要再授权昵称和头像。
     */
    AuthWxMiniLoginResult doLogin(AuthWxMiniLoginParam param);
}
