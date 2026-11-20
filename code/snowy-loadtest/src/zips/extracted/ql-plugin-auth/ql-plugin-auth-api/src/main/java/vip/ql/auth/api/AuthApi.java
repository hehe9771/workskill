/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.api;

import cn.hutool.json.JSONObject;

/**
 * 认证鉴权API
 *
 * @author yubaoshan
 */
public interface AuthApi {

    /**
     * 获取基础登录业务数据，b端在线用户，c端在线用户
     *
     * @author yubaoshan
     * @date 2026/8/12 9:48
     */
    JSONObject getUserSessionCount();

    /**
     * 获取三方用户总量
     *
     * @author yubaoshan
     * @date 2026/6/4 12:48
     */
    Long getThirdUserCount();

    /**
     * 获取B端验证码是否开启
     *
     * @author xuyuxiang
     * @date 2026/6/24 12:36
     **/
    boolean getDefaultCaptchaOpenForB();

    /**
     * 获取C端验证码是否开启
     *
     * @author xuyuxiang
     * @date 2026/6/26 18:45
     **/
    boolean getDefaultCaptchaOpenForC();

    /**
     * 校验验证码
     *
     * @author xuyuxiang
     * @date 2026/7/14 16:12
     **/
    void validValidCode(String phoneOrEmail, String validCode, String validCodeReqNo);

    /**
     * B端账号密码登录
     *
     * @author yubaoshan
     * @date 2026/8/30 17:15
     */
    String doLoginForB(String account, String password, String validCode, String validCodeReqNo);

    /**
     * C端账号密码登录
     *
     * @author yubaoshan
     * @date 2026/8/2 16:21
     */
    String doLoginForC(String account, String password, String validCode, String validCodeReqNo);

    /**
     * B端用户id登录
     *
     * @author yubaoshan
     * @date 2026/7/31 18:45
     */
    String doLoginByIdForB(String userId, String device);

    /**
     * C端用户id登录
     *
     * @author yubaoshan
     * @date 2026/8/18 17:00
     */
    String doLoginByIdForC(String userId, String device);

    /**
     * B端账号登录
     *
     * @author yubaoshan
     * @date 2026/6/29 16:30
     */
    String doLoginByAccountForB(String account, String device);

    /**
     * C端账号登录
     *
     * @author yubaoshan
     * @date 2026/8/31 15:51
     */
    String doLoginByAccountForC(String account, String device);

    /**
     * B端手机号登录
     *
     * @author yubaoshan
     * @date 2026/6/23 9:48
     */
    String doLoginByPhoneForB(String phone, String device);

    /**
     * C端手机号登录
     *
     * @author yubaoshan
     * @date 2026/7/12 11:27
     */
    String doLoginByPhoneForC(String phone, String device);

    /**
     * B端邮箱登录
     *
     * @author yubaoshan
     * @date 2026/6/20 17:51
     */
    String doLoginByEmailForB(String email, String device);

    /**
     * C端邮箱登录
     *
     * @author yubaoshan
     * @date 2026/8/12 11:24
     */
    String doLoginByEmailForC(String email, String device);
}
