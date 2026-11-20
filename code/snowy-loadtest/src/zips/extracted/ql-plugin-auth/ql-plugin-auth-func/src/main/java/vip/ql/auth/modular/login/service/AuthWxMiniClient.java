/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.login.service;

/**
 * 微信小程序开放接口
 *
 * @author lyq
 **/
public interface AuthWxMiniClient {

    /**
     * 用 wx.login jsCode 换取 openid
     */
    AuthWxMiniSession code2Session(String jsCode);

    /**
     * 用 getPhoneNumber phoneCode 换取手机号
     */
    String getPhoneNumber(String phoneCode);
}
