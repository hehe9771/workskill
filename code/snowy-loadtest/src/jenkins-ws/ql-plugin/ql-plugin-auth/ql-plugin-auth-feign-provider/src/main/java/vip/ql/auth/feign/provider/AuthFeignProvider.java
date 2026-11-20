/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.feign.provider;

import cn.hutool.json.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.auth.api.AuthApi;
import vip.ql.auth.feign.AuthFeign;

/**
 * AuthFeignProvider
 *
 * @author dongxiayu
 */
@Slf4j
@RequiredArgsConstructor
@RestController
public class AuthFeignProvider implements AuthFeign {

    private final AuthApi authApi;

    /**
     * 获取基础登录业务数据，b端在线用户，c端在线用户
     *
     * @author yubaoshan
     * @date 2026/6/1 16:27
     */
    @Override
    public JSONObject getUserSessionCount() {
        return this.authApi.getUserSessionCount();
    }

    /**
     * 获取三方用户总量
     *
     * @author yubaoshan
     * @date 2026/6/8 10:54
     */
    @Override
    public Long getThirdUserCount() {
        return this.authApi.getThirdUserCount();
    }

    /**
     * 获取B端验证码是否开启
     *
     * @author xuyuxiang
     * @date 2026/7/7 9:12
     **/
    @Override
    public boolean getDefaultCaptchaOpenForB() {
        return this.authApi.getDefaultCaptchaOpenForB();
    }

    /**
     * 获取C端验证码是否开启
     *
     * @author xuyuxiang
     * @date 2026/8/7 17:06
     **/
    @Override
    public boolean getDefaultCaptchaOpenForC() {
        return this.authApi.getDefaultCaptchaOpenForC();
    }

    /**
     * 校验验证码
     *
     * @param phoneOrEmail
     * @param validCode
     * @param validCodeReqNo
     * @author xuyuxiang
     * @date 2026/6/11 13:45
     */
    @Override
    public void validValidCode(String phoneOrEmail, String validCode, String validCodeReqNo) {
        this.authApi.validValidCode(phoneOrEmail, validCode, validCodeReqNo);
    }

    /**
     * B端账号密码登录
     *
     * @param account
     * @param password
     * @param validCode
     * @param validCodeReqNo
     * @author yubaoshan
     * @date 2026/6/6 17:18
     */
    @Override
    public String doLoginForB(String account, String password, String validCode, String validCodeReqNo) {
        return this.authApi.doLoginForB(account, password, validCode, validCodeReqNo);
    }

    /**
     * C端账号密码登录
     *
     * @param account
     * @param password
     * @param validCode
     * @param validCodeReqNo
     * @author yubaoshan
     * @date 2026/6/17 9:00
     */
    @Override
    public String doLoginForC(String account, String password, String validCode, String validCodeReqNo) {
        return this.authApi.doLoginForC(account, password, validCode, validCodeReqNo);
    }

    /**
     * B端用户id登录
     *
     * @param userId
     * @param device
     * @author yubaoshan
     * @date 2026/6/11 13:00
     */
    @Override
    public String doLoginByIdForB(String userId, String device) {
        return this.authApi.doLoginByIdForB(userId, device);
    }

    /**
     * C端用户id登录
     *
     * @param userId
     * @param device
     * @author yubaoshan
     * @date 2026/7/2 11:15
     */
    @Override
    public String doLoginByIdForC(String userId, String device) {
        return this.authApi.doLoginByIdForC(userId, device);
    }

    /**
     * B端账号登录
     *
     * @param account
     * @param device
     * @author yubaoshan
     * @date 2026/7/2 12:15
     */
    @Override
    public String doLoginByAccountForB(String account, String device) {
        return this.authApi.doLoginByAccountForB(account, device);
    }

    /**
     * C端账号登录
     *
     * @param account
     * @param device
     * @author yubaoshan
     * @date 2026/6/14 17:54
     */
    @Override
    public String doLoginByAccountForC(String account, String device) {
        return this.authApi.doLoginByAccountForC(account, device);
    }

    /**
     * B端手机号登录
     *
     * @param phone
     * @param device
     * @author yubaoshan
     * @date 2026/6/19 15:54
     */
    @Override
    public String doLoginByPhoneForB(String phone, String device) {
        return this.authApi.doLoginByEmailForB(phone, device);
    }

    /**
     * C端手机号登录
     *
     * @param phone
     * @param device
     * @author yubaoshan
     * @date 2026/7/14 13:00
     */
    @Override
    public String doLoginByPhoneForC(String phone, String device) {
        return this.authApi.doLoginByPhoneForC(phone, device);
    }

    /**
     * B端邮箱登录
     *
     * @param email
     * @param device
     * @author yubaoshan
     * @date 2026/6/29 15:30
     */
    @Override
    public String doLoginByEmailForB(String email, String device) {
        return this.authApi.doLoginByEmailForB(email, device);
    }

    /**
     * C端邮箱登录
     *
     * @param email
     * @param device
     * @author yubaoshan
     * @date 2026/7/17 16:12
     */
    @Override
    public String doLoginByEmailForC(String email, String device) {
        return this.authApi.doLoginByEmailForC(email, device);
    }
}