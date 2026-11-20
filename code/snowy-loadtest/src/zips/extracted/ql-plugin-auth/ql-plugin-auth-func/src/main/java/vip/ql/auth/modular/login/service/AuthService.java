/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.login.service;

import vip.ql.auth.core.pojo.SaBaseClientLoginUser;
import vip.ql.auth.core.pojo.SaBaseLoginUser;
import vip.ql.auth.modular.login.param.*;
import vip.ql.auth.modular.login.result.AuthPicValidCodeResult;

/**
 * 登录Service接口
 *
 * @author xuyuxiang
 */
public interface AuthService {

    /**
     * 获取图片验证码
     *
     * @author xuyuxiang
     * @date 2026/7/11 16:51
     **/
    AuthPicValidCodeResult getPicCaptcha(String type);

    /**
     * 获取手机登录验证码
     *
     * @author xuyuxiang
     * @date 2026/7/6 15:45
     **/
    String getPhoneValidCode(AuthGetPhoneValidCodeParam authGetPhoneValidCodeParam, String type);

    /**
     * 获取邮箱登录验证码
     *
     * @author xuyuxiang
     * @date 2026/7/31 14:48
     **/
    String getEmailValidCode(AuthGetEmailValidCodeParam authGetEmailValidCodeParam, String type);

    /**
     * 账号密码登录
     *
     * @author xuyuxiang
     * @date 2026/8/8 11:27
     **/
    String doLogin(AuthAccountPasswordLoginParam authAccountPasswordLoginParam, String type);

    /**
     * 手机验证码登录
     *
     * @author xuyuxiang
     * @date 2026/6/15 12:24
     **/
    String doLoginByPhone(AuthPhoneValidCodeLoginParam authPhoneValidCodeLoginParam, String type);

    /**
     * 邮箱验证码登录
     *
     * @author xuyuxiang
     * @date 2026/8/11 11:06
     **/
    String doLoginByEmail(AuthEmailValidCodeLoginParam authEmailValidCodeLoginParam, String type);

    /**
     * 获取B端登录用户信息
     *
     * @author xuyuxiang
     * @date 2026/8/17 18:18
     **/
    SaBaseLoginUser getLoginUser();

    /**
     * 获取C端登录用户信息
     *
     * @author xuyuxiang
     * @date 2026/8/14 14:12
     **/
    SaBaseClientLoginUser getClientLoginUser();

    /**
     * 根据用户id和客户端类型登录，用于第三方登录
     *
     * @author xuyuxiang
     * @date 2026/6/16 16:30
     */
    String doLoginById(String userId, String device, String type);

    /**
     * 根据用户id、客户端类型和登录渠道登录
     */
    String doLoginById(String userId, String device, String type, String loginChannel);

    /**
     * 根据用户账号和客户端类型登录，用于第三方登录
     *
     * @author xuyuxiang
     * @date 2026/7/20 12:18
     */
    String doLoginByAccount(String account, String device, String type);

    /**
     * 手机号登录
     *
     * @author xuyuxiang
     * @date 2026/8/11 13:21
     **/
    String doLoginByPhone(String phone, String device, String type, String strategy);

    /**
     * 邮箱登录
     *
     * @author xuyuxiang
     * @date 2026/8/6 13:12
     **/
    String doLoginByEmail(String email, String device, String type, String strategy);

    /**
     * C端注册
     *
     * @author xuyuxiang
     * @date 2026/8/9 16:51
     */
    void register(AuthRegisterParam authRegisterParam, String type);

    /**
     * B端动态口令登录
     *
     * @author xuyuxiang
     * @date 2026/8/6 14:51
     **/
    String doLoginByOtp(AuthOtpLoginParam authOtpLoginParam, String type);

    /**
     * 校验验证码
     *
     * @author xuyuxiang
     * @date 2026/7/28 12:27
     **/
    void validValidCode(String phoneOrEmail, String validCode, String validCodeReqNo);

    /**
     * 通过第三方Token交换登录（用于iframe嵌入免登）
     *
     * @param authThirdTokenLoginParam 第三方Token登录参数
     * @return 本系统Token
     * @author yubaoshan
     * @date 2026/8/22 18:18
     */
    String doLoginByThirdToken(AuthThirdTokenLoginParam authThirdTokenLoginParam);

    /**
     * 获取B端验证码是否开启
     *
     * @author xuyuxiang
     * @date 2026/8/27 16:42
     **/
    boolean getDefaultCaptchaOpenForB();

    /**
     * 获取C端验证码是否开启
     *
     * @author xuyuxiang
     * @date 2026/8/6 13:12
     **/
    boolean getDefaultCaptchaOpenForC();
}
