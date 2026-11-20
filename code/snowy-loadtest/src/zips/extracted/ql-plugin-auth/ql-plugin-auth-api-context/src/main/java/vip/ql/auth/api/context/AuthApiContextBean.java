/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.api.context;

import cn.hutool.json.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vip.ql.auth.api.AuthApi;
import vip.ql.auth.feign.AuthFeign;

/**
 *
 * AuthApi上下文Bean
 *
 * @author dongxiayu
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class AuthApiContextBean implements AuthApi {

    private final AuthFeign authFeign;

    /**
     * 获取基础登录业务数据，b端在线用户，c端在线用户
     *
     * @author yubaoshan
     * @date 2026/7/30 10:54
     */
    @Override
    public JSONObject getUserSessionCount() {
        return this.authFeign.getUserSessionCount();
    }

    /**
     * 获取三方用户总量
     *
     * @author yubaoshan
     * @date 2026/7/25 10:54
     */
    @Override
    public Long getThirdUserCount() {
        return this.authFeign.getThirdUserCount();
    }

    /**
     * 获取B端验证码是否开启
     *
     * @author xuyuxiang
     * @date 2026/7/1 11:27
     **/
    @Override
    public boolean getDefaultCaptchaOpenForB() {
        return this.authFeign.getDefaultCaptchaOpenForB();
    }

    /**
     * 获取C端验证码是否开启
     *
     * @author xuyuxiang
     * @date 2026/7/22 16:00
     **/
    @Override
    public boolean getDefaultCaptchaOpenForC() {
        return this.authFeign.getDefaultCaptchaOpenForC();
    }

    /**
     * 校验验证码
     *
     * @param phoneOrEmail
     * @param validCode
     * @param validCodeReqNo
     * @author xuyuxiang
     * @date 2026/6/12 12:36
     */
    @Override
    public void validValidCode(String phoneOrEmail, String validCode, String validCodeReqNo) {
        this.authFeign.validValidCode(phoneOrEmail, validCode, validCodeReqNo);
    }

    /**
     * B端账号密码登录
     *
     * @param account
     * @param password
     * @param validCode
     * @param validCodeReqNo
     * @author yubaoshan
     * @date 2026/8/8 9:30
     */
    @Override
    public String doLoginForB(String account, String password, String validCode, String validCodeReqNo) {
        return this.authFeign.doLoginForB(account, password, validCode, validCodeReqNo);
    }

    /**
     * C端账号密码登录
     *
     * @param account
     * @param password
     * @param validCode
     * @param validCodeReqNo
     * @author yubaoshan
     * @date 2026/8/29 15:24
     */
    @Override
    public String doLoginForC(String account, String password, String validCode, String validCodeReqNo) {
        return this.authFeign.doLoginForC(account, password, validCode, validCodeReqNo);
    }

    /**
     * B端用户id登录
     *
     * @param userId
     * @param device
     * @author yubaoshan
     * @date 2026/6/14 18:00
     */
    @Override
    public String doLoginByIdForB(String userId, String device) {
        return this.authFeign.doLoginByIdForB(userId, device);
    }

    /**
     * C端用户id登录
     *
     * @param userId
     * @param device
     * @author yubaoshan
     * @date 2026/6/21 14:54
     */
    @Override
    public String doLoginByIdForC(String userId, String device) {
        return this.authFeign.doLoginByIdForC(userId, device);
    }

    /**
     * B端账号登录
     *
     * @param account
     * @param device
     * @author yubaoshan
     * @date 2026/7/21 11:30
     */
    @Override
    public String doLoginByAccountForB(String account, String device) {
        return this.authFeign.doLoginByAccountForB(account, device);
    }

    /**
     * C端账号登录
     *
     * @param account
     * @param device
     * @author yubaoshan
     * @date 2026/8/5 14:51
     */
    @Override
    public String doLoginByAccountForC(String account, String device) {
        return this.authFeign.doLoginByAccountForC(account, device);
    }

    /**
     * B端手机号登录
     *
     * @param phone
     * @param device
     * @author yubaoshan
     * @date 2026/8/3 9:21
     */
    @Override
    public String doLoginByPhoneForB(String phone, String device) {
        return this.authFeign.doLoginByPhoneForB(phone, device);
    }

    /**
     * C端手机号登录
     *
     * @param phone
     * @param device
     * @author yubaoshan
     * @date 2026/7/6 12:42
     */
    @Override
    public String doLoginByPhoneForC(String phone, String device) {
        return this.authFeign.doLoginByPhoneForC(phone, device);
    }

    /**
     * B端邮箱登录
     *
     * @param email
     * @param device
     * @author yubaoshan
     * @date 2026/6/24 10:42
     */
    @Override
    public String doLoginByEmailForB(String email, String device) {
        return this.authFeign.doLoginByEmailForB(email, device);
    }

    /**
     * C端邮箱登录
     *
     * @param email
     * @param device
     * @author yubaoshan
     * @date 2026/8/29 11:48
     */
    @Override
    public String doLoginByEmailForC(String email, String device) {
        return this.authFeign.doLoginByEmailForC(email, device);
    }
}
