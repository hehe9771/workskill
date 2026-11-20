/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.login.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.stp.parameter.SaLoginParameter;
import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.CircleCaptcha;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.PhoneUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import vip.ql.auth.api.SaBaseLoginUserApi;
import vip.ql.auth.core.enums.ClientAccountRestore;
import vip.ql.auth.core.enums.ClientUserStatusEnum;
import vip.ql.auth.core.enums.SaClientTypeEnum;
import vip.ql.auth.core.pojo.SaBaseClientLoginUser;
import vip.ql.auth.core.pojo.SaBaseLoginUser;
import vip.ql.auth.core.util.AuthEmailFormatUtil;
import vip.ql.auth.core.util.StpClientLoginUserUtil;
import vip.ql.auth.core.util.StpClientUtil;
import vip.ql.auth.core.util.StpLoginUserUtil;
import vip.ql.auth.modular.login.enums.AuthDeviceTypeEnum;
import vip.ql.auth.modular.login.enums.AuthExceptionEnum;
import vip.ql.auth.modular.login.enums.AuthPhoneOrEmailTypeEnum;
import vip.ql.auth.modular.login.enums.AuthStrategyWhenNoUserWithPhoneOrEmailEnum;
import vip.ql.auth.modular.login.param.*;
import vip.ql.auth.modular.login.prop.AuthThirdClientProperties;
import vip.ql.auth.modular.login.result.AuthPicValidCodeResult;
import vip.ql.auth.modular.login.support.ClientRegisterSupport;
import vip.ql.auth.modular.login.service.AuthService;
import vip.ql.client.BoundPhoneGuard;
import vip.ql.client.ClientUserApi;
import vip.ql.common.cache.CommonCacheOperator;
import vip.ql.common.degrade.UserActionRateLimiter;
import vip.ql.common.enums.SysBuildInEnum;
import vip.ql.common.exception.CommonException;
import vip.ql.common.util.CommonCryptogramUtil;
import vip.ql.common.util.XrshopPasswordUtil;
import vip.ql.common.util.CommonEmailUtil;
import vip.ql.common.util.CommonOtpUtil;
import vip.ql.common.util.CommonTimeFormatUtil;
import vip.ql.dev.api.DevConfigApi;
import vip.ql.dev.api.DevEmailApi;
import vip.ql.dev.api.DevSmsApi;
import vip.ql.sys.api.SysUserApi;
import vip.ql.ten.api.TenApi;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 登录Service接口实现类
 *
 * @author xuyuxiang
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    /**
     * 临时：未配置短信通道时跳过真实短信，固定验证码 123456。
     * 开通短信通道后将配置改为 false：ql.auth.sms-valid-code-mock=false
     */
    @Value("${ql.auth.sms-valid-code-mock:false}")
    private boolean smsValidCodeMock;

    private static final String SMS_VALID_CODE_MOCK_VALUE = "123456";

    /** B端验证码是否开启（适用图片验证码） */
    private static final String QL_SYS_DEFAULT_CAPTCHA_OPEN_FLAG_FOR_B_KEY = "QL_SYS_DEFAULT_CAPTCHA_OPEN_FLAG_FOR_B";

    /** C端验证码是否开启（适用图片验证码） */
    private static final String QL_SYS_DEFAULT_CAPTCHA_OPEN_FLAG_FOR_C_KEY = "QL_SYS_DEFAULT_CAPTCHA_OPEN_FLAG_FOR_C";

    /** B端验证码失效时间（适用图片验证码和短信验证码，单位：分钟，默认5分钟有效） */
    private static final String QL_SYS_DEFAULT_CAPTCHA_EXPIRED_DURATION_FOR_B_KEY = "QL_SYS_DEFAULT_CAPTCHA_EXPIRED_DURATION_FOR_B";

    /** C端验证码失效时间（适用图片验证码和短信验证码，单位：分钟，默认5分钟有效） */
    private static final String QL_SYS_DEFAULT_CAPTCHA_EXPIRED_DURATION_FOR_C_KEY = "QL_SYS_DEFAULT_CAPTCHA_EXPIRED_DURATION_FOR_C";

    /** B端登录验证码短信消息模板编码 */
    private static final String QL_SMS_TEMPLATE_VALID_CODE_LOGIN_FOR_B_KEY = "QL_SMS_TEMPLATE_VALID_CODE_LOGIN_FOR_B";

    /** C端登录验证码短信消息模板编码 */
    private static final String QL_SMS_TEMPLATE_VALID_CODE_LOGIN_FOR_C_KEY = "QL_SMS_TEMPLATE_VALID_CODE_LOGIN_FOR_C";

    /** B端登录验证码邮件消息模板内容 */
    private static final String QL_EMAIL_TEMPLATE_VALID_CODE_LOGIN_FOR_B_KEY = "QL_EMAIL_TEMPLATE_VALID_CODE_LOGIN_FOR_B";

    /** C端登录验证码邮件消息模板内容 */
    private static final String QL_EMAIL_TEMPLATE_VALID_CODE_LOGIN_FOR_C_KEY = "QL_EMAIL_TEMPLATE_VALID_CODE_LOGIN_FOR_C";

    /** B端连续登录失败持续时间（即N分钟内连续登录失败，单位：分钟） */
    private static final String QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_DURATION_FOR_B_KEY = "QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_DURATION_FOR_B";

    /** C端连续登录失败持续时间（即N分钟内连续登录失败，单位：分钟） */
    private static final String QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_DURATION_FOR_C_KEY = "QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_DURATION_FOR_C";

    /** B端连续登录失败次数（即指定分钟内连续登录失败N次） */
    private static final String QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_TIMES_FOR_B_KEY = "QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_TIMES_FOR_B";

    /** C端连续登录失败次数（即指定分钟内连续登录失败N次） */
    private static final String QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_TIMES_FOR_C_KEY = "QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_TIMES_FOR_C";

    /** B端连续登录失败锁定时间（即指定分钟内连续登录失败指定次数，锁定N分钟，单位：分钟） */
    private static final String QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_LOCK_DURATION_FOR_B_KEY = "QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_LOCK_DURATION_FOR_B";

    /** C端连续登录失败锁定时间（即指定分钟内连续登录失败指定次数，锁定N分钟，单位：分钟） */
    private static final String QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_LOCK_DURATION_FOR_C_KEY = "QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_LOCK_DURATION_FOR_C";

    /** B端手机号登录是否开启 */
    private static final String QL_SYS_DEFAULT_ALLOW_PHONE_LOGIN_FLAG_FOR_B_KEY = "QL_SYS_DEFAULT_ALLOW_PHONE_LOGIN_FLAG_FOR_B";

    /** C端手机号登录是否开启 */
    private static final String QL_SYS_DEFAULT_ALLOW_PHONE_LOGIN_FLAG_FOR_C_KEY = "QL_SYS_DEFAULT_ALLOW_PHONE_LOGIN_FLAG_FOR_C";

    /** B端邮箱登录是否开启 */
    private static final String QL_SYS_DEFAULT_ALLOW_EMAIL_LOGIN_FLAG_FOR_B_KEY = "QL_SYS_DEFAULT_ALLOW_EMAIL_LOGIN_FLAG_FOR_B";

    /** C端邮箱登录是否开启 */
    private static final String QL_SYS_DEFAULT_ALLOW_EMAIL_LOGIN_FLAG_FOR_C_KEY = "QL_SYS_DEFAULT_ALLOW_EMAIL_LOGIN_FLAG_FOR_C";

    /** B端动态口令登录是否开启 */
    private static final String QL_SYS_DEFAULT_ALLOW_OTP_LOGIN_FLAG_FOR_B_KEY = "QL_SYS_DEFAULT_ALLOW_OTP_LOGIN_FLAG_FOR_B";

    /** C端动态口令登录是否开启 */
    private static final String QL_SYS_DEFAULT_ALLOW_OTP_LOGIN_FLAG_FOR_C_KEY = "QL_SYS_DEFAULT_ALLOW_OTP_LOGIN_FLAG_FOR_C";

    /** B端手机号无对应用户时策略 */
    private static final String QL_SYS_DEFAULT_STRATEGY_WHEN_NO_USER_WITH_PHONE_FOR_B_KEY = "QL_SYS_DEFAULT_STRATEGY_WHEN_NO_USER_WITH_PHONE_FOR_B";

    /** C端手机号无对应用户时策略 */
    private static final String QL_SYS_DEFAULT_STRATEGY_WHEN_NO_USER_WITH_PHONE_FOR_C_KEY = "QL_SYS_DEFAULT_STRATEGY_WHEN_NO_USER_WITH_PHONE_FOR_C";

    /** B端邮箱无对应用户时策略 */
    private static final String QL_SYS_DEFAULT_STRATEGY_WHEN_NO_USER_WITH_EMAIL_FOR_B_KEY = "QL_SYS_DEFAULT_STRATEGY_WHEN_NO_USER_WITH_EMAIL_FOR_B";

    /** C端邮箱无对应用户时策略 */
    private static final String QL_SYS_DEFAULT_STRATEGY_WHEN_NO_USER_WITH_EMAIL_FOR_C_KEY = "QL_SYS_DEFAULT_STRATEGY_WHEN_NO_USER_WITH_EMAIL_FOR_C";

    /** B端注册是否开启 */
    private static final String QL_SYS_DEFAULT_ALLOW_REGISTER_FLAG_FOR_B_KEY = "QL_SYS_DEFAULT_ALLOW_REGISTER_FLAG_FOR_B";

    /** C端注册是否开启 */
    private static final String QL_SYS_DEFAULT_ALLOW_REGISTER_FLAG_FOR_C_KEY = "QL_SYS_DEFAULT_ALLOW_REGISTER_FLAG_FOR_C";

    /** 验证码缓存前缀 */
    private static final String AUTH_VALID_CODE_CACHE_KEY = "auth-validCode:";

    /** 失败次数缓存前缀 */
    private static final String LOGIN_ERROR_TIMES_KEY_PREFIX = "login-error-times:";

    @Resource(name = "loginUserApi")
    private SaBaseLoginUserApi loginUserApi;

    @Resource(name = "clientLoginUserApi")
    private SaBaseLoginUserApi clientLoginUserApi;

    @Resource
    private DevConfigApi devConfigApi;

    @Resource
    private DevSmsApi devSmsApi;

    @Resource
    private DevEmailApi devEmailApi;

    @Resource
    private TenApi tenApi;

    @Resource
    private CommonCacheOperator commonCacheOperator;

    @Resource
    private SysUserApi sysUserApi;

    @Resource
    private ClientUserApi clientUserApi;

    @Resource
    private AuthThirdClientProperties authThirdClientProperties;

    @Resource
    private UserActionRateLimiter userActionRateLimiter;

    @Override
    public AuthPicValidCodeResult getPicCaptcha(String type) {
        // 生成验证码，随机4位字符
        CircleCaptcha circleCaptcha = CaptchaUtil.createCircleCaptcha(100, 38, 4, 10);
        // 定义返回结果
        AuthPicValidCodeResult authPicValidCodeResult = new AuthPicValidCodeResult();
        // 获取验证码的值
        String validCode = circleCaptcha.getCode();
        // 获取验证码的base64
        String validCodeBase64 = circleCaptcha.getImageBase64Data();
        // 生成请求号
        String validCodeReqNo = IdWorker.getIdStr();
        // 将base64返回前端
        authPicValidCodeResult.setValidCodeBase64(validCodeBase64);
        // 将请求号返回前端
        authPicValidCodeResult.setValidCodeReqNo(validCodeReqNo);
        // 获取验证码失效时间（单位：秒）
        long validCodeExpiredDuration = this.getValidCodeExpiredDuration(type);
        // 将请求号作为key，验证码的值作为value放到redis，用于校验
        commonCacheOperator.put(AUTH_VALID_CODE_CACHE_KEY + validCodeReqNo, validCode, validCodeExpiredDuration);
        return authPicValidCodeResult;
    }

    @Override
    public String getPhoneValidCode(AuthGetPhoneValidCodeParam authGetPhoneValidCodeParam, String type) {
        if (!SaClientTypeEnum.C.getValue().equals(type)) {
            this.checkAllowPhoneLoginFlag(type);
        }
        // 手机号
        String phone = authGetPhoneValidCodeParam.getPhone();
        // 验证码
        String validCode = authGetPhoneValidCodeParam.getValidCode();
        // 验证码请求号
        String validCodeReqNo = authGetPhoneValidCodeParam.getValidCodeReqNo();
        // 校验参数
        validValidCode(null, validCode, validCodeReqNo);
        // 生成手机验证码的请求号
        String phoneValidCodeReqNo = IdWorker.getIdStr();
        // 获取验证码失效时间（单位：秒）
        long validCodeExpiredDuration = this.getValidCodeExpiredDuration(type);
        // 临时 mock：未开通短信通道时固定 123456，不真实发送
        String phoneValidCode;
        if (smsValidCodeMock) {
            phoneValidCode = SMS_VALID_CODE_MOCK_VALUE;
            log.warn("短信验证码处于 mock 模式，手机号 {} 使用固定验证码 {}，未实际发送短信", phone, SMS_VALID_CODE_MOCK_VALUE);
        } else {
            // 生成手机验证码的值，随机6位数字
            phoneValidCode = RandomUtil.randomNumbers(6);
            // 登录验证码短信消息模板编码
            String smsTemplateCode;
            if(SaClientTypeEnum.B.getValue().equals(type)) {
                smsTemplateCode = devConfigApi.getValueByKey(QL_SMS_TEMPLATE_VALID_CODE_LOGIN_FOR_B_KEY);
            } else {
                smsTemplateCode = devConfigApi.getValueByKey(QL_SMS_TEMPLATE_VALID_CODE_LOGIN_FOR_C_KEY);
            }
            if(ObjectUtil.isEmpty(smsTemplateCode)){
                throw new CommonException("请联系管理员配置{}端登录验证码短信消息模板编码", type);
            }
            // 模板内容转为JSONObject
            JSONObject contentJSONObject = JSONUtil.parseObj(smsTemplateCode);
            // 定义变量参数
            JSONObject paramMap = JSONUtil.createObj().set("userPhone", phone).set("validCode", phoneValidCode).set("validTime", validCodeExpiredDuration/60);
            // 获取编码
            String codeValue = contentJSONObject.getStr("code");
            paramMap.set("smsContent", contentJSONObject.getStr("content"));
            // 发送短信
            devSmsApi.sendDynamicSms(phone, codeValue, paramMap);
        }
        // 将请求号作为key，验证码的值作为value放到redis，用于校验
        commonCacheOperator.put(AUTH_VALID_CODE_CACHE_KEY + phone + StrUtil.UNDERLINE + phoneValidCodeReqNo, phoneValidCode, validCodeExpiredDuration);
        // 返回请求号
        return phoneValidCodeReqNo;
    }

    /**
     * 校验是否允许手机号登录
     *
     * @author xuyuxiang
     * @date 2026/7/20 15:30
     **/
    private void checkAllowPhoneLoginFlag(String type) {
        // 是否允许手机号登录
        String allowPhoneLoginFlag;
        if(SaClientTypeEnum.B.getValue().equals(type)) {
            allowPhoneLoginFlag = devConfigApi.getValueByKey(QL_SYS_DEFAULT_ALLOW_PHONE_LOGIN_FLAG_FOR_B_KEY);
        } else {
            allowPhoneLoginFlag = devConfigApi.getValueByKey(QL_SYS_DEFAULT_ALLOW_PHONE_LOGIN_FLAG_FOR_C_KEY);
        }
        if(ObjectUtil.isNotEmpty(allowPhoneLoginFlag)) {
            if(!Convert.toBool(allowPhoneLoginFlag)) {
                throw new CommonException("管理员未开启手机号登录");
            }
        } else {
            throw new CommonException("管理员未开启手机号登录");
        }
    }

    @Override
    public String getEmailValidCode(AuthGetEmailValidCodeParam authGetEmailValidCodeParam, String type) {
        // 校验是否允许邮箱登录
        this.checkAllowEmailLoginFlag(type);
        // 邮箱 */
        String email = authGetEmailValidCodeParam.getEmail();
        // 验证码
        String validCode = authGetEmailValidCodeParam.getValidCode();
        // 验证码请求号
        String validCodeReqNo = authGetEmailValidCodeParam.getValidCodeReqNo();
        // 校验参数
        validValidCode(null, validCode, validCodeReqNo);
        // 生成邮箱验证码的值，随机6为数字
        String emailValidCode = RandomUtil.randomNumbers(6);
        // 生成邮箱验证码的请求号
        String emailValidCodeReqNo = IdWorker.getIdStr();
        // 登录验证码邮件消息模板内容
        String emailTemplateContent;
        if(SaClientTypeEnum.B.getValue().equals(type)) {
            emailTemplateContent = devConfigApi.getValueByKey(QL_EMAIL_TEMPLATE_VALID_CODE_LOGIN_FOR_B_KEY);
        } else {
            emailTemplateContent = devConfigApi.getValueByKey(QL_EMAIL_TEMPLATE_VALID_CODE_LOGIN_FOR_C_KEY);
        }
        if(ObjectUtil.isEmpty(emailTemplateContent)){
            throw new CommonException("请联系管理员配置{}端登录验证码邮件消息模板内容", type);
        }
        // 获取验证码失效时间（单位：秒）
        long validCodeExpiredDuration = this.getValidCodeExpiredDuration(type);
        // 模板内容转为JSONObject
        JSONObject contentJSONObject = JSONUtil.parseObj(emailTemplateContent);
        // 定义变量参数
        JSONObject paramMap = JSONUtil.createObj().set("userEmail", email).set("validCode", emailValidCode).set("validTime", validCodeExpiredDuration/60);
        // 获取格式化后的主题
        String subject = AuthEmailFormatUtil.format(contentJSONObject.getStr("subject"), paramMap);;
        // 获取格式化后的内容
        String content = AuthEmailFormatUtil.format(contentJSONObject.getStr("content"), paramMap);;
        // 发送邮件
        devEmailApi.sendDynamicHtmlEmail(email, subject, content);
        // 将请求号作为key，验证码的值作为value放到redis，用于校验
        commonCacheOperator.put(AUTH_VALID_CODE_CACHE_KEY + email + StrUtil.UNDERLINE + emailValidCodeReqNo, emailValidCode, validCodeExpiredDuration);
        // 返回请求号
        return emailValidCodeReqNo;
    }

    /**
     * 校验是否允许邮箱登录
     *
     * @author xuyuxiang
     * @date 2026/6/27 15:21
     **/
    private void checkAllowEmailLoginFlag(String type) {
        // 是否允许邮箱登录
        String allowEmailLoginFlag;
        if(SaClientTypeEnum.B.getValue().equals(type)) {
            allowEmailLoginFlag = devConfigApi.getValueByKey(QL_SYS_DEFAULT_ALLOW_EMAIL_LOGIN_FLAG_FOR_B_KEY);
        } else {
            allowEmailLoginFlag = devConfigApi.getValueByKey(QL_SYS_DEFAULT_ALLOW_EMAIL_LOGIN_FLAG_FOR_C_KEY);
        }
        if(ObjectUtil.isNotEmpty(allowEmailLoginFlag)) {
            if(!Convert.toBool(allowEmailLoginFlag)) {
                throw new CommonException("管理员未开启邮箱登录");
            }
        } else {
            throw new CommonException("管理员未开启邮箱登录");
        }
    }

    /**
     * 校验验证码方法
     *
     * @author xuyuxiang
     * @date 2026/8/29 14:18
     **/
    @Override
    public void validValidCode(String phoneOrEmail, String validCode, String validCodeReqNo) {
        // 依据请求号，取出缓存中的验证码进行校验
        Object existValidCode;
        if(ObjectUtil.isEmpty(phoneOrEmail)) {
            // 图形验证码
            existValidCode = commonCacheOperator.get(AUTH_VALID_CODE_CACHE_KEY + validCodeReqNo);
        } else {
            // 手机或者邮箱验证码
            existValidCode = commonCacheOperator.get(AUTH_VALID_CODE_CACHE_KEY + phoneOrEmail + StrUtil.UNDERLINE + validCodeReqNo);
        }
        // 缓存中不存在验证码则返回失效错误
        if (ObjectUtil.isEmpty(existValidCode)){
            throw new CommonException(AuthExceptionEnum.VALID_CODE_EXPIRED.getValue());
        }
        // 不一致则直接验证码错误
        if (!validCode.equalsIgnoreCase(Convert.toStr(existValidCode))) {
            throw new CommonException(AuthExceptionEnum.VALID_CODE_ERROR.getValue());
        }
        // 验证成功，移除该验证码
        if(ObjectUtil.isEmpty(phoneOrEmail)) {
            // 图形验证码
            commonCacheOperator.remove(AUTH_VALID_CODE_CACHE_KEY + validCodeReqNo);
        } else {
            // 手机或者邮箱验证码
            commonCacheOperator.remove(AUTH_VALID_CODE_CACHE_KEY + phoneOrEmail + StrUtil.UNDERLINE + validCodeReqNo);
        }
    }

    @Override
    public boolean getDefaultCaptchaOpenForB() {
        String defaultCaptchaOpen = devConfigApi.getValueByKey(QL_SYS_DEFAULT_CAPTCHA_OPEN_FLAG_FOR_B_KEY);
        if(ObjectUtil.isNotEmpty(defaultCaptchaOpen)) {
            return Convert.toBool(defaultCaptchaOpen);
        } else {
            return false;
        }
    }

    @Override
    public boolean getDefaultCaptchaOpenForC() {
        String defaultCaptchaOpen = devConfigApi.getValueByKey(QL_SYS_DEFAULT_CAPTCHA_OPEN_FLAG_FOR_C_KEY);
        if(ObjectUtil.isNotEmpty(defaultCaptchaOpen)) {
            return Convert.toBool(defaultCaptchaOpen);
        } else {
            return false;
        }
    }

    /**
     * 校验手机号与验证码等参数
     *
     * @author xuyuxiang
     * @date 2026/7/28 13:24
     **/
    private String validPhoneOrEmailValidCodeParam(String phoneOrEmail, String phoneOrEmailType,
                                                   String validCode, String validCodeReqNo, String type) {
        // 校验手机号或邮箱类型
        AuthPhoneOrEmailTypeEnum.validate(phoneOrEmailType);
        // 校验手机号或邮箱格式
        if(phoneOrEmailType.equals(AuthPhoneOrEmailTypeEnum.PHONE.getValue())) {
            if(!PhoneUtil.isMobile(phoneOrEmail)) {
                throw new CommonException(AuthExceptionEnum.PHONE_FORMAT_ERROR.getValue());
            }
        } else {
            if(CommonEmailUtil.isNotEmail(phoneOrEmail)) {
                throw new CommonException(AuthExceptionEnum.EMAIL_FORMAT_ERROR.getValue());
            }
        }
        // 先校验验证码
        validValidCode(phoneOrEmail, validCode, validCodeReqNo);
        // 根据手机号或者邮箱获取用户信息，判断用户是否存在，根据B端或C端判断
        if(SaClientTypeEnum.B.getValue().equals(type)) {
            if(phoneOrEmailType.equals(AuthPhoneOrEmailTypeEnum.PHONE.getValue())) {
                SaBaseLoginUser saBaseLoginUser = loginUserApi.getUserByPhone(phoneOrEmail);
                if(ObjectUtil.isEmpty(saBaseLoginUser)) {
                    // B端手机号无对应用户时策略
                    return devConfigApi.getValueByKey(QL_SYS_DEFAULT_STRATEGY_WHEN_NO_USER_WITH_PHONE_FOR_B_KEY);
                } else {
                    // 存在则允许登录
                    return AuthStrategyWhenNoUserWithPhoneOrEmailEnum.ALLOW_LOGIN.getValue();
                }
            } else {
                SaBaseLoginUser saBaseLoginUser = loginUserApi.getUserByEmail(phoneOrEmail);
                if(ObjectUtil.isEmpty(saBaseLoginUser)) {
                    // B端邮箱无对应用户时策略
                    return devConfigApi.getValueByKey(QL_SYS_DEFAULT_STRATEGY_WHEN_NO_USER_WITH_EMAIL_FOR_B_KEY);
                } else {
                    // 存在则允许登录
                    return AuthStrategyWhenNoUserWithPhoneOrEmailEnum.ALLOW_LOGIN.getValue();
                }
            }
        } else {
            if(phoneOrEmailType.equals(AuthPhoneOrEmailTypeEnum.PHONE.getValue())) {
                SaBaseClientLoginUser saBaseClientLoginUser = clientLoginUserApi.getClientUserByPhone(phoneOrEmail);
                if(ObjectUtil.isEmpty(saBaseClientLoginUser)) {
                    // C端手机号无对应用户时策略
                    return devConfigApi.getValueByKey(QL_SYS_DEFAULT_STRATEGY_WHEN_NO_USER_WITH_PHONE_FOR_C_KEY);
                } else {
                    // 存在则允许登录
                    return AuthStrategyWhenNoUserWithPhoneOrEmailEnum.ALLOW_LOGIN.getValue();
                }
            } else {
                SaBaseClientLoginUser saBaseClientLoginUser = clientLoginUserApi.getClientUserByEmail(phoneOrEmail);
                if(ObjectUtil.isEmpty(saBaseClientLoginUser)) {
                    // C端邮箱无对应用户时策略
                    return devConfigApi.getValueByKey(QL_SYS_DEFAULT_STRATEGY_WHEN_NO_USER_WITH_EMAIL_FOR_C_KEY);
                } else {
                    // 存在则允许登录
                    return AuthStrategyWhenNoUserWithPhoneOrEmailEnum.ALLOW_LOGIN.getValue();
                }
            }
        }
    }

    /**
     * 同一账号的登录频率。账号为空时交给后面的参数校验，避免空账号挤在同一个桶里。
     */
    private void limitLogin(String type, String account) {
        userActionRateLimiter.checkLogin(type, account);
    }

    /**
     * 账号密码登录：先校验封禁和图形验证码，再 SM2 解密密码后按 B/C 端分流。
     */
    @Override
    public String doLogin(AuthAccountPasswordLoginParam authAccountPasswordLoginParam, String type) {
        limitLogin(type, authAccountPasswordLoginParam.getAccount());
        // 判断账号是否被封禁
        isDisableTime(authAccountPasswordLoginParam.getAccount());
        // 获取账号
        String account = authAccountPasswordLoginParam.getAccount();
        // 获取密码
        String password = authAccountPasswordLoginParam.getPassword();
        // 获取设备
        String device = authAccountPasswordLoginParam.getDevice();
        // 默认指定为PC，如在小程序跟移动端的情况下，自行指定即可
        if(ObjectUtil.isEmpty(device)) {
            device = AuthDeviceTypeEnum.PC.getValue();
        } else {
            AuthDeviceTypeEnum.validate(device);
        }
        // 校验验证码
        boolean defaultCaptchaOpen;
        if(SaClientTypeEnum.B.getValue().equals(type)) {
            defaultCaptchaOpen = getDefaultCaptchaOpenForB();
        } else {
            defaultCaptchaOpen = getDefaultCaptchaOpenForC();
        }
        if(defaultCaptchaOpen) {
            // 获取验证码
            String validCode = authAccountPasswordLoginParam.getValidCode();
            // 获取验证码请求号
            String validCodeReqNo = authAccountPasswordLoginParam.getValidCodeReqNo();
            // 开启验证码则必须传入验证码
            if(ObjectUtil.isEmpty(validCode)) {
                throw new CommonException(AuthExceptionEnum.VALID_CODE_EMPTY.getValue());
            }
            // 开启验证码则必须传入验证码请求号
            if(ObjectUtil.isEmpty(validCodeReqNo)) {
                throw new CommonException(AuthExceptionEnum.VALID_CODE_REQ_NO_EMPTY.getValue());
            }
            // 执行校验图形验证码
            validValidCode(null, validCode, validCodeReqNo);
        }
        // SM2解密并获得前端传来的密码哈希值（兼容明文密码）
        String plainPassword;
        String passwordHash;
        try {
            plainPassword = this.resolvePassword(password);
            passwordHash = CommonCryptogramUtil.doHashValue(plainPassword);
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            throw new CommonException(AuthExceptionEnum.PWD_DECRYPT_ERROR.getValue());
        }
        // 根据账号获取用户信息，根据B端或C端判断
        if(SaClientTypeEnum.B.getValue().equals(type)) {
            SaBaseLoginUser saBaseLoginUser = loginUserApi.getUserByAccount(account);
            if(ObjectUtil.isEmpty(saBaseLoginUser)) {
                // 提示账号错误
                throw new CommonException(AuthExceptionEnum.ACCOUNT_ERROR.getValue());
            }
            if (!saBaseLoginUser.getPassword().equals(passwordHash)) {
                // 密码错误，处理剩余次数提示信息
                handleRemainingTimes(account, AuthExceptionEnum.PWD_ERROR.getValue(), type);
            }
            // 执行B端登录
            return execLoginB(saBaseLoginUser, device);
        } else {
            // C端：account 支持账号或手机号（先账号，未命中且像手机号再按手机号）
            SaBaseClientLoginUser saBaseClientLoginUser = clientLoginUserApi.getClientUserByAccount(account);
            if (ObjectUtil.isEmpty(saBaseClientLoginUser) && PhoneUtil.isMobile(account)) {
                saBaseClientLoginUser = clientLoginUserApi.getClientUserByPhone(account);
            }
            if(ObjectUtil.isEmpty(saBaseClientLoginUser)) {
                // 提示账号错误
                throw new CommonException(AuthExceptionEnum.ACCOUNT_ERROR.getValue());
            }
            String storedPassword = saBaseClientLoginUser.getPassword();
            assertClientPasswordConfigured(storedPassword);
            boolean passwordMatched = storedPassword.equals(passwordHash);
            // xrshop20 迁移用户：兼容源站 SHA256(password+salt)
            if (!passwordMatched && XrshopPasswordUtil.isLegacyStored(storedPassword)) {
                passwordMatched = XrshopPasswordUtil.matches(plainPassword, storedPassword);
            }
            if (!passwordMatched) {
                // 密码错误，处理剩余次数提示信息
                clientLoginUserApi.recordClientLoginFail(saBaseClientLoginUser.getId());
                handleRemainingTimes(account, AuthExceptionEnum.PWD_ERROR.getValue(), type);
            }
            // 执行C端登录
            return execLoginC(saBaseClientLoginUser, device, "PASSWORD");
        }
    }

    @Override
    public String doLoginByPhone(AuthPhoneValidCodeLoginParam authPhoneValidCodeLoginParam, String type) {
        limitLogin(type, authPhoneValidCodeLoginParam.getPhone());
        // 校验是否允许手机号登录
        this.checkAllowPhoneLoginFlag(type);
        // 手机号
        String phone = authPhoneValidCodeLoginParam.getPhone();
        // 校验参数，返回手机号无对应用户时的策略
        String strategyWhenNoUserWithPhoneOrEmail = validPhoneOrEmailValidCodeParam(phone,
                AuthPhoneOrEmailTypeEnum.PHONE.getValue(), authPhoneValidCodeLoginParam.getValidCode(),
                authPhoneValidCodeLoginParam.getValidCodeReqNo(), type);
        // 设备
        String device = authPhoneValidCodeLoginParam.getDevice();
        // 执行登录
        return this.doLoginByPhone(phone, device, type, strategyWhenNoUserWithPhoneOrEmail);
    }

    @Override
    public String doLoginByEmail(AuthEmailValidCodeLoginParam authEmailValidCodeLoginParam, String type) {
        limitLogin(type, authEmailValidCodeLoginParam.getEmail());
        // 校验是否允许邮箱登录
        this.checkAllowEmailLoginFlag(type);
        // 邮箱
        String email = authEmailValidCodeLoginParam.getEmail();
        // 校验参数，返回邮箱无对应用户时的策略
        String strategyWhenNoUserWithPhoneOrEmail = validPhoneOrEmailValidCodeParam(email,
                AuthPhoneOrEmailTypeEnum.EMAIL.getValue(), authEmailValidCodeLoginParam.getValidCode(),
                authEmailValidCodeLoginParam.getValidCodeReqNo(), type);
        // 设备
        String device = authEmailValidCodeLoginParam.getDevice();
        // 执行登录
        return this.doLoginByEmail(email, device, type, strategyWhenNoUserWithPhoneOrEmail);
    }

    /** 微信开户不写密码。空密码按未设置提示，不记入密码错误次数。 */
    private void assertClientPasswordConfigured(String storedPassword) {
        if (StrUtil.isBlank(storedPassword)) {
            throw new CommonException("您还没有设置密码");
        }
    }

    /**
     * APP 验证码登录找不到手机号时，引导去小程序绑定。其他端保持原提示。
     */
    private CommonException unboundClientPhone(String device, String phone) {
        if (AuthDeviceTypeEnum.APP.getValue().equals(device)) {
            return new CommonException("暂时没有这个账号，需进入溪盟体验电商小程序授权登录后绑定手机号码才可以登录");
        }
        return new CommonException("手机号码：{}不存在对应用户", phone);
    }

    /**
     * 处理剩余次数提示信息
     */
    private void handleRemainingTimes(String account, String errorMessage, String type) {
        // 记录登录次数 和 过期时间
        int remainingTimes = saveLoginTimes(account, type);
        if(remainingTimes == 0) {
            // 此时已封禁，返回提示语
            isDisableTime(account);
        } else {
            // 提示错误
            throw new CommonException(errorMessage + "，您还可以尝试【" + remainingTimes + "】次");
        }
    }

    /**
     * 是否封禁状态
     * 如果被封禁了，执行以下逻辑，返回前端还需等待的时间
     */
    private void isDisableTime(String userAccount) {
        // disableTime = -2表示未被封禁
        long disableTime = StpUtil.getDisableTime(userAccount);
        if (disableTime > 0) {
            String formatTime = CommonTimeFormatUtil.formatSeconds(disableTime);
            throw new CommonException("账号" + userAccount + "已被封禁, 请在"+ formatTime+ "后重新尝试登录!");
        }
    }

    /**
     * redis中保存登录错误次数
     */
    private int saveLoginTimes(String userAccount, String type){
        // 获取连续登录失败持续时间
        String configContinuousLoginFailDuration;
        // 获取连续登录失败次数
        String configContinuousLoginFailTimes;
        // 获取连续登录失败锁定时间
        String configContinuousLoginFailLockDuration;
        if(SaClientTypeEnum.B.getValue().equals(type)) {
            configContinuousLoginFailDuration = devConfigApi.getValueByKey(QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_DURATION_FOR_B_KEY);
            configContinuousLoginFailTimes = devConfigApi.getValueByKey(QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_TIMES_FOR_B_KEY);
            configContinuousLoginFailLockDuration = devConfigApi.getValueByKey(QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_LOCK_DURATION_FOR_B_KEY);
        } else {
            configContinuousLoginFailDuration = devConfigApi.getValueByKey(QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_DURATION_FOR_C_KEY);
            configContinuousLoginFailTimes = devConfigApi.getValueByKey(QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_TIMES_FOR_C_KEY);
            configContinuousLoginFailLockDuration = devConfigApi.getValueByKey(QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_LOCK_DURATION_FOR_C_KEY);
        }
        // 连续登录失败持续时间默认5分钟
        long continuousLoginFailDuration = 5 * 60;
        if(ObjectUtil.isNotEmpty(configContinuousLoginFailDuration)){
            // 配置了则使用配置的失效时间
            continuousLoginFailDuration = Convert.toLong(configContinuousLoginFailDuration) * 60;
        }

        // 连续登录失败次数默认5次
        int continuousLoginFailTimes = 5;
        if(ObjectUtil.isNotEmpty(configContinuousLoginFailTimes)){
            // 配置了则使用配置的失效时间
            continuousLoginFailTimes = Convert.toInt(configContinuousLoginFailTimes);
        }

        // 连续登录失败锁定时间默认5分钟
        long continuousLoginFailLockDuration = 5 * 60;
        if(ObjectUtil.isNotEmpty(configContinuousLoginFailLockDuration)){
            // 配置了则使用配置的失效时间
            continuousLoginFailLockDuration = Convert.toLong(configContinuousLoginFailLockDuration) * 60;
        }
        // 获取登录失败次数缓存键
        String loginErrorKey = LOGIN_ERROR_TIMES_KEY_PREFIX  + ":" + userAccount;
        // 获取登录失败次数缓存值
        Integer number = (Integer) commonCacheOperator.get(loginErrorKey);
        if (number == null) {
            // 如果redis中没有保存，代表失败第一次，如果配置的值为1次
            if(continuousLoginFailTimes  == 1) {
                // 直接进入isDisableTime方法，返回用户还需等待时间
                StpUtil.disable(userAccount, continuousLoginFailLockDuration);
                // 删除redis 中的key
                clearLoginErrorTimes(userAccount);
                return 0;
            } else {
                // 否则失败次数为2
                number = 2;
                commonCacheOperator.put(loginErrorKey, number, continuousLoginFailDuration);
                return continuousLoginFailTimes - number + 1;
            }
        } else {
            if (number < continuousLoginFailTimes) {
                number++;
                commonCacheOperator.put(loginErrorKey, number, continuousLoginFailDuration);
                return continuousLoginFailTimes - number + 1;
            } else {
                // 第N次封禁账号，第N+1次进入isDisableTime方法，返回用户还需等待时间
                StpUtil.disable(userAccount, continuousLoginFailLockDuration);
                // 删除redis 中的key
                clearLoginErrorTimes(userAccount);
                return 0;
            }
        }
    }

    /**
     * 登录成功、清空登录次数
     * @param userAccount 账号
     */
    private void clearLoginErrorTimes(String userAccount) {
        // 获取登录失败次数缓存键
        String loginErrorKey = LOGIN_ERROR_TIMES_KEY_PREFIX  + ":" + userAccount;
        // 删除redis中的key
        commonCacheOperator.remove(loginErrorKey);
    }

    /**
     * 执行B端登录
     *
     * @author xuyuxiang
     * @date 2026/7/2 12:48
     **/
    private String execLoginB(SaBaseLoginUser saBaseLoginUser, String device) {
        // 校验状态
        if(!saBaseLoginUser.getEnabled()) {
            throw new CommonException(AuthExceptionEnum.ACCOUNT_DISABLED.getValue());
        }
        // 执行登录
        StpUtil.login(saBaseLoginUser.getId(), new SaLoginParameter().setDeviceType(device).setExtra("name", saBaseLoginUser.getName()));
        // 填充B端用户信息并更新缓存
        fillSaBaseLoginUserAndUpdateCache(saBaseLoginUser);
        // 返回token
        return StpUtil.getTokenInfo().tokenValue;
    }

    /**
     * 填充B端用户信息并更新缓存
     *
     * @author xuyuxiang
     * @date 2026/6/22 11:42
     */
    private void fillSaBaseLoginUserAndUpdateCache(SaBaseLoginUser saBaseLoginUser) {
        // 角色集合（后续查询依赖角色ID，必须先执行）
        List<JSONObject> roleList = loginUserApi.getRoleListByUserId(saBaseLoginUser.getId());
        // 角色id集合
        List<String> roleIdList = roleList.stream().map(jsonObject -> jsonObject.getStr("id")).collect(Collectors.toList());
        // 角色码集合
        List<String> roleCodeList = roleList.stream().map(jsonObject -> jsonObject.getStr("code")).collect(Collectors.toList());
        // 角色id和用户id集合
        List<String> userAndRoleIdList = CollectionUtil.unionAll(roleIdList, CollectionUtil.newArrayList(saBaseLoginUser.getId()));
        // 获取角色码
        saBaseLoginUser.setRoleCodeList(roleCodeList);

        // 超管快路径：跳过海量 API 权限与数据范围预计算，显著缩短登录耗时
        boolean isSuperAdmin = CollectionUtil.contains(roleCodeList, SysBuildInEnum.BUILD_IN_ROLE_CODE.getValue());
        if (isSuperAdmin) {
            RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
            String tenantId = tenApi.getCurrentTenId();
            CompletableFuture<List<String>> buttonCodeFuture = CompletableFuture.supplyAsync(() -> {
                RequestContextHolder.setRequestAttributes(requestAttributes);
                tenApi.changeTen(tenantId);
                try {
                    return loginUserApi.getButtonCodeListListByUserAndRoleIdList(userAndRoleIdList);
                } finally {
                    RequestContextHolder.resetRequestAttributes();
                    tenApi.clearCurrentTen();
                }
            });
            CompletableFuture<List<String>> mobileButtonCodeFuture = CompletableFuture.supplyAsync(() -> {
                RequestContextHolder.setRequestAttributes(requestAttributes);
                tenApi.changeTen(tenantId);
                try {
                    return loginUserApi.getMobileButtonCodeListListByUserIdAndRoleIdList(userAndRoleIdList);
                } finally {
                    RequestContextHolder.resetRequestAttributes();
                    tenApi.clearCurrentTen();
                }
            });
            CompletableFuture.allOf(buttonCodeFuture, mobileButtonCodeFuture).join();
            saBaseLoginUser.setButtonCodeList(buttonCodeFuture.join());
            saBaseLoginUser.setMobileButtonCodeList(mobileButtonCodeFuture.join());
            saBaseLoginUser.setDataScopeList(CollectionUtil.newArrayList());
            saBaseLoginUser.setPermissionCodeList(CollectionUtil.newArrayList("*"));
            StpUtil.getTokenSession().set("loginUser", saBaseLoginUser);
            return;
        }

        // 获取当前请求上下文和租户ID
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        String tenantId = tenApi.getCurrentTenId();

        // 以下三个查询互不依赖，并行执行
        CompletableFuture<List<String>> buttonCodeFuture = CompletableFuture.supplyAsync(() -> {
            // 企业版专属
            RequestContextHolder.setRequestAttributes(requestAttributes);
            tenApi.changeTen(tenantId);
            try {
                return loginUserApi.getButtonCodeListListByUserAndRoleIdList(userAndRoleIdList);
            } finally {
                RequestContextHolder.resetRequestAttributes();
                tenApi.clearCurrentTen();
            }
        });
        CompletableFuture<List<String>> mobileButtonCodeFuture = CompletableFuture.supplyAsync(() -> {
            // 企业版专属
            RequestContextHolder.setRequestAttributes(requestAttributes);
            tenApi.changeTen(tenantId);
            try {
                return loginUserApi.getMobileButtonCodeListListByUserIdAndRoleIdList(userAndRoleIdList);
            } finally {
                RequestContextHolder.resetRequestAttributes();
                tenApi.clearCurrentTen();
            }
        });
        CompletableFuture<List<SaBaseLoginUser.DataScope>> dataScopeFuture = CompletableFuture.supplyAsync(() -> {
            // 企业版专属
            RequestContextHolder.setRequestAttributes(requestAttributes);
            tenApi.changeTen(tenantId);
            try {
                return Convert.toList(SaBaseLoginUser.DataScope.class,
                        loginUserApi.getPermissionListByUserIdAndRoleIdList(userAndRoleIdList, saBaseLoginUser.getOrgId()));
            } finally {
                RequestContextHolder.resetRequestAttributes();
                tenApi.clearCurrentTen();
            }
        });
        // 等待所有查询完成
        CompletableFuture.allOf(buttonCodeFuture, mobileButtonCodeFuture, dataScopeFuture).join();
        // 获取按钮码
        saBaseLoginUser.setButtonCodeList(buttonCodeFuture.join());
        // 获取移动端按钮码
        saBaseLoginUser.setMobileButtonCodeList(mobileButtonCodeFuture.join());
        // 获取数据范围
        saBaseLoginUser.setDataScopeList(dataScopeFuture.join());
        // 获取权限码
        List<String> permissionCodeList = saBaseLoginUser.getDataScopeList().stream()
                .map(SaBaseLoginUser.DataScope::getApiUrl).collect(Collectors.toList());
        // 设置权限码
        saBaseLoginUser.setPermissionCodeList(permissionCodeList);
        // 缓存用户信息，此处使用TokenSession为了指定时间内无操作则自动下线
        StpUtil.getTokenSession().set("loginUser", saBaseLoginUser);
        // 异步刷新用户数据范围预计算表（不阻塞登录返回，权限数据已写入TokenSession）
        String userId = saBaseLoginUser.getId();
        List<SaBaseLoginUser.DataScope> dataScopeList = saBaseLoginUser.getDataScopeList();
        CompletableFuture.runAsync(() -> {
            // 企业版专属
            RequestContextHolder.setRequestAttributes(requestAttributes);
            tenApi.changeTen(tenantId);
            loginUserApi.refreshUserDataScope(userId, dataScopeList);
        });
    }

    /**
     * 执行C端登录
     *
     * @author xuyuxiang
     * @date 2026/8/1 12:54
     **/
    private String execLoginC(SaBaseClientLoginUser saBaseClientLoginUser, String device, String loginChannel) {
        // 校验状态
        if (!saBaseClientLoginUser.getEnabled()) {
            if (ClientAccountRestore.onVerifiedLogin(saBaseClientLoginUser.getUserStatus(), loginChannel)) {
                clientLoginUserApi.restoreCancelledClientUser(saBaseClientLoginUser.getId());
                saBaseClientLoginUser.setUserStatus(ClientUserStatusEnum.ENABLE.getValue());
            } else if (ClientUserStatusEnum.CANCELLED.getValue().equals(saBaseClientLoginUser.getUserStatus())) {
                throw new CommonException("账号已注销，请使用手机号验证码重新登录");
            } else {
                throw new CommonException(AuthExceptionEnum.ACCOUNT_DISABLED.getValue());
            }
        }
        // 执行登录
        StpClientUtil.login(saBaseClientLoginUser.getId(), new SaLoginParameter().setDeviceType(device)
                .setExtra("name", saBaseClientLoginUser.getName()).setExtra("loginChannel", loginChannel));
        // 填充C端用户信息并更新缓存
        fillSaBaseClientLoginUserAndUpdateCache(saBaseClientLoginUser);
        // 返回token
        return StpClientUtil.getTokenInfo().tokenValue;
    }

    /**
     * 填充C端用户信息
     *
     * @author xuyuxiang
     * @date 2026/7/11 10:00
     */
    private void fillSaBaseClientLoginUserAndUpdateCache(SaBaseClientLoginUser saBaseClientLoginUser) {
        // 角色集合（后续查询依赖角色ID，必须先执行）
        List<JSONObject> roleList = CollectionUtil.emptyIfNull(
                clientLoginUserApi.getRoleListByUserId(saBaseClientLoginUser.getId()));
        // 角色id集合
        List<String> roleIdList = roleList.stream().map(jsonObject -> jsonObject.getStr("id")).collect(Collectors.toList());
        // 角色码集合
        List<String> roleCodeList = roleList.stream().map(jsonObject -> jsonObject.getStr("code")).collect(Collectors.toList());
        // 角色id和用户id集合
        List<String> userAndRoleIdList = CollectionUtil.unionAll(roleIdList, CollectionUtil.newArrayList(saBaseClientLoginUser.getId()));
        // 以下三个查询互不依赖，并行执行
        CompletableFuture<List<String>> buttonCodeFuture = CompletableFuture.supplyAsync(() ->
                clientLoginUserApi.getButtonCodeListListByUserAndRoleIdList(userAndRoleIdList));
        CompletableFuture<List<String>> mobileButtonCodeFuture = CompletableFuture.supplyAsync(() ->
                clientLoginUserApi.getMobileButtonCodeListListByUserIdAndRoleIdList(userAndRoleIdList));
        CompletableFuture<List<SaBaseClientLoginUser.DataScope>> dataScopeFuture = CompletableFuture.supplyAsync(() ->
                Convert.toList(SaBaseClientLoginUser.DataScope.class,
                        clientLoginUserApi.getPermissionListByUserIdAndRoleIdList(userAndRoleIdList, null)));
        // 等待所有查询完成
        CompletableFuture.allOf(buttonCodeFuture, mobileButtonCodeFuture, dataScopeFuture).join();
        // 获取按钮码
        saBaseClientLoginUser.setButtonCodeList(buttonCodeFuture.join());
        // 获取移动端按钮码
        saBaseClientLoginUser.setMobileButtonCodeList(mobileButtonCodeFuture.join());
        // 获取数据范围
        List<SaBaseClientLoginUser.DataScope> dataScopeList = CollectionUtil.emptyIfNull(dataScopeFuture.join());
        saBaseClientLoginUser.setDataScopeList(dataScopeList);
        // 获取权限码
        List<String> permissionCodeList = dataScopeList.stream()
                .map(SaBaseClientLoginUser.DataScope::getApiUrl).collect(Collectors.toList());
        // 设置权限码
        saBaseClientLoginUser.setPermissionCodeList(permissionCodeList);
        // 获取角色码
        saBaseClientLoginUser.setRoleCodeList(roleCodeList);
        // 缓存用户信息，此处使用TokenSession为了指定时间内无操作则自动下线
        StpClientUtil.getTokenSession().set("loginUser", saBaseClientLoginUser);
    }

    /**
     * 获取B端登录用户信息
     *
     * @author xuyuxiang
     * @date 2026/8/30 18:06
     **/
    @Override
    public SaBaseLoginUser getLoginUser() {
        // 直接从TokenSession获取缓存的用户信息
        SaBaseLoginUser saBaseLoginUser = StpLoginUserUtil.getLoginUser();
        // 如果缓存中没有用户信息（如旧session），回退到查DB+填充缓存
        if(ObjectUtil.isEmpty(saBaseLoginUser)) {
            saBaseLoginUser = loginUserApi.getUserById(StpUtil.getLoginIdAsString());
            fillSaBaseLoginUserAndUpdateCache(saBaseLoginUser);
        }
        // 通过JSON序列化深拷贝，避免修改缓存中的对象
        SaBaseLoginUser result = JSONUtil.toBean(JSONUtil.toJsonStr(saBaseLoginUser), saBaseLoginUser.getClass());
        // 去掉密码
        result.setPassword("******");
        // 去掉权限码
        result.setPermissionCodeList(CollectionUtil.newArrayList());
        // 去掉数据范围
        result.setDataScopeList(CollectionUtil.newArrayList());
        // 返回
        return result;
    }

    /**
     * 获取C端登录用户信息
     *
     * @author xuyuxiang
     * @date 2026/6/18 17:48
     **/
    @Override
    public SaBaseClientLoginUser getClientLoginUser() {
        // 直接从TokenSession获取缓存的用户信息
        SaBaseClientLoginUser saBaseClientLoginUser = StpClientLoginUserUtil.getClientLoginUser();
        // 如果缓存中没有用户信息（如旧session），回退到查DB+填充缓存
        if(ObjectUtil.isEmpty(saBaseClientLoginUser)) {
            saBaseClientLoginUser = clientLoginUserApi.getClientUserById(StpClientUtil.getLoginIdAsString());
            fillSaBaseClientLoginUserAndUpdateCache(saBaseClientLoginUser);
        }
        // 通过JSON序列化深拷贝，避免修改缓存中的对象
        SaBaseClientLoginUser result = JSONUtil.toBean(JSONUtil.toJsonStr(saBaseClientLoginUser), saBaseClientLoginUser.getClass());
        // 去掉密码
        result.setPassword("******");
        // 去掉权限码
        result.setPermissionCodeList(CollectionUtil.newArrayList());
        // 去掉数据范围
        result.setDataScopeList(CollectionUtil.newArrayList());
        // 旧 session 缓存可能缺少用户编码，回源补齐
        if (ObjectUtil.isEmpty(result.getCid()) || StrUtil.isBlank(result.getPhone())) {
            SaBaseClientLoginUser freshUser = clientLoginUserApi.getClientUserById(result.getId());
            if (ObjectUtil.isNotEmpty(freshUser)) {
                if (ObjectUtil.isEmpty(result.getCid())) {
                    result.setCid(freshUser.getCid());
                    saBaseClientLoginUser.setCid(freshUser.getCid());
                }
                // 登录后才写入的手机号不在 token 缓存里，下单会误判未绑定。
                if (StrUtil.isBlank(result.getPhone())) {
                    String phone = BoundPhoneGuard.boundPhone(freshUser.getPhone(), freshUser.getAccount());
                    if (StrUtil.isBlank(phone)) {
                        phone = BoundPhoneGuard.boundPhone(null, result.getAccount());
                    }
                    if (StrUtil.isNotBlank(phone)) {
                        result.setPhone(phone);
                        saBaseClientLoginUser.setPhone(phone);
                    }
                }
            }
        }
        // 返回
        return result;
    }

    @Override
    public String doLoginById(String userId, String device, String type) {
        return doLoginById(userId, device, type, SaClientTypeEnum.C.getValue().equals(type) ? "ID" : null);
    }

    @Override
    public String doLoginById(String userId, String device, String type, String loginChannel) {
        // 根据id获取用户信息，根据B端或C端判断
        if(SaClientTypeEnum.B.getValue().equals(type)) {
            SaBaseLoginUser saBaseLoginUser = loginUserApi.getUserById(userId);
            if (ObjectUtil.isEmpty(saBaseLoginUser)) {
                throw new CommonException(AuthExceptionEnum.ACCOUNT_ERROR.getValue());
            }
            // 执行B端登录
            return execLoginB(saBaseLoginUser, device);
        } else {
            SaBaseClientLoginUser saBaseClientLoginUser = clientLoginUserApi.getClientUserById(userId);
            if (ObjectUtil.isEmpty(saBaseClientLoginUser)) {
                throw new CommonException(AuthExceptionEnum.ACCOUNT_ERROR.getValue());
            }
            // 执行C端登录
            return execLoginC(saBaseClientLoginUser, device, loginChannel);
        }
    }

    @Override
    public String doLoginByAccount(String account, String device, String type) {
        // 根据id获取用户信息，根据B端或C端判断
        if(SaClientTypeEnum.B.getValue().equals(type)) {
            SaBaseLoginUser saBaseLoginUser = loginUserApi.getUserByAccount(account);
            if (ObjectUtil.isEmpty(saBaseLoginUser)) {
                throw new CommonException(AuthExceptionEnum.ACCOUNT_ERROR.getValue());
            }
            // 执行B端登录
            return execLoginB(saBaseLoginUser, device);
        } else {
            SaBaseClientLoginUser saBaseClientLoginUser = clientLoginUserApi.getClientUserByAccount(account);
            if (ObjectUtil.isEmpty(saBaseClientLoginUser)) {
                throw new CommonException(AuthExceptionEnum.ACCOUNT_ERROR.getValue());
            }
            // 执行C端登录
            return execLoginC(saBaseClientLoginUser, device, "ID");
        }
    }

    @Override
    public String doLoginByPhone(String phone, String device, String type, String strategy) {
        // 默认指定为PC，如在小程序跟移动端的情况下，自行指定即可
        if(ObjectUtil.isEmpty(device)) {
            device = AuthDeviceTypeEnum.PC.getValue();
        } else {
            AuthDeviceTypeEnum.validate(device);
        }
        // 根据手机号获取用户信息，根据B端或C端判断
        if(SaClientTypeEnum.B.getValue().equals(type)) {
            // 判断手机号无对应用户时的策略，如果为空则直接抛出异常
            if(ObjectUtil.isEmpty(strategy)) {
                throw new CommonException("手机号码：{}不存在对应用户", phone);
            } else {
                // 如果不允许登录，则抛出异常
                if(AuthStrategyWhenNoUserWithPhoneOrEmailEnum.NOT_ALLOW_LOGIN.getValue().equals(strategy)) {
                    // 依然先查询该用户是否存在
                    SaBaseLoginUser saBaseLoginUser = loginUserApi.getUserByPhone(phone);
                    // 如果不存在则抛出异常
                    if(ObjectUtil.isEmpty(saBaseLoginUser)) {
                        throw new CommonException("手机号码：{}不存在对应用户", phone);
                    }
                    // 执行B端登录
                    return execLoginB(saBaseLoginUser, device);
                } else {
                    // 定义B端用户
                    SaBaseLoginUser saBaseLoginUser;
                    if(AuthStrategyWhenNoUserWithPhoneOrEmailEnum.ALLOW_LOGIN.getValue().equals(strategy)) {
                        // 允许登录，即用户存在
                        saBaseLoginUser = loginUserApi.getUserByPhone(phone);
                        // 如果用户不存在，则抛出异常
                        if(ObjectUtil.isEmpty(saBaseLoginUser)) {
                            throw new CommonException("手机号码：{}不存在对应用户", phone);
                        }
                    }else if(AuthStrategyWhenNoUserWithPhoneOrEmailEnum.AUTO_CREATE_USER.getValue().equals(strategy)) {
                        // 依然先查询该用户是否存在
                        saBaseLoginUser = loginUserApi.getUserByPhone(phone);
                        // 如果不存在则创建
                        if(ObjectUtil.isEmpty(saBaseLoginUser)) {
                            // 根据手机号自动创建B端用户
                            saBaseLoginUser = loginUserApi.createUserWithPhone(phone);
                        }
                    } else {
                        throw new CommonException("不支持的手机号或邮箱无对应用户时策略类型：{}", strategy);
                    }
                    // 执行B端登录
                    return execLoginB(saBaseLoginUser, device);
                }
            }
        } else {
            // 判断手机号无对应用户时的策略，如果为空则直接抛出异常
            if(ObjectUtil.isEmpty(strategy)) {
                throw unboundClientPhone(device, phone);
            } else {
                // 如果不允许登录，则抛出异常
                if(AuthStrategyWhenNoUserWithPhoneOrEmailEnum.NOT_ALLOW_LOGIN.getValue().equals(strategy)) {
                    // /依然先查询该用户是否存在
                    SaBaseClientLoginUser saBaseClientLoginUser = clientLoginUserApi.getClientUserByPhone(phone);
                    // 如果不存在则抛出异常
                    if(ObjectUtil.isEmpty(saBaseClientLoginUser)) {
                        throw unboundClientPhone(device, phone);
                    }
                    // 执行C端登录
                    return execLoginC(saBaseClientLoginUser, device, "PHONE");
                } else {
                    // 定义C端用户
                    SaBaseClientLoginUser saBaseClientLoginUser;
                    if(AuthStrategyWhenNoUserWithPhoneOrEmailEnum.ALLOW_LOGIN.getValue().equals(strategy)) {
                        // 允许登录，即用户存在
                        saBaseClientLoginUser = clientLoginUserApi.getClientUserByPhone(phone);
                        // 如果用户不存在，则抛出异常
                        if(ObjectUtil.isEmpty(saBaseClientLoginUser)) {
                            throw unboundClientPhone(device, phone);
                        }
                    }else if(AuthStrategyWhenNoUserWithPhoneOrEmailEnum.AUTO_CREATE_USER.getValue().equals(strategy)) {
                        // 依然先查询该用户是否存在
                        saBaseClientLoginUser = clientLoginUserApi.getClientUserByPhone(phone);
                        // APP 不按手机号开新户，避免和未绑手机的小程序账号拆成两个
                        if(ObjectUtil.isEmpty(saBaseClientLoginUser)) {
                            if (AuthDeviceTypeEnum.APP.getValue().equals(device)) {
                                throw unboundClientPhone(device, phone);
                            }
                            saBaseClientLoginUser = clientLoginUserApi.createClientUserWithPhone(phone);
                        }
                    } else {
                        throw new CommonException("不支持的手机号或邮箱无对应用户时策略类型：{}", strategy);
                    }
                    // 执行C端登录
                    return execLoginC(saBaseClientLoginUser, device, "PHONE");
                }
            }
        }
    }

    @Override
    public String doLoginByEmail(String email, String device, String type, String strategy) {
        // 默认指定为PC，如在小程序跟移动端的情况下，自行指定即可
        if(ObjectUtil.isEmpty(device)) {
            device = AuthDeviceTypeEnum.PC.getValue();
        } else {
            AuthDeviceTypeEnum.validate(device);
        }
        // 根据邮箱获取用户信息，根据B端或C端判断
        if(SaClientTypeEnum.B.getValue().equals(type)) {
            // 判断邮箱无对应用户时的策略，如果为空则直接抛出异常
            if(ObjectUtil.isEmpty(strategy)) {
                throw new CommonException("邮箱：{}不存在对应用户", email);
            } else {
                // 如果不允许登录，则抛出异常
                if(AuthStrategyWhenNoUserWithPhoneOrEmailEnum.NOT_ALLOW_LOGIN.getValue().equals(strategy)) {
                    // 依然先查询该用户是否存在
                    SaBaseLoginUser saBaseLoginUser = loginUserApi.getUserByEmail(email);
                    // 如果不存在则抛出异常
                    if(ObjectUtil.isEmpty(saBaseLoginUser)) {
                        throw new CommonException("邮箱：{}不存在对应用户", email);
                    }
                    // 执行B端登录
                    return execLoginB(saBaseLoginUser, device);
                } else {
                    // 定义B端用户
                    SaBaseLoginUser saBaseLoginUser;
                    if(AuthStrategyWhenNoUserWithPhoneOrEmailEnum.ALLOW_LOGIN.getValue().equals(strategy)) {
                        // 允许登录，即用户存在
                        saBaseLoginUser = loginUserApi.getUserByEmail(email);
                        // 如果用户不存在，则抛出异常
                        if(ObjectUtil.isEmpty(saBaseLoginUser)) {
                            throw new CommonException("邮箱：{}不存在对应用户", email);
                        }
                    }else if(AuthStrategyWhenNoUserWithPhoneOrEmailEnum.AUTO_CREATE_USER.getValue().equals(strategy)) {
                        // 依然先查询该用户是否存在
                        saBaseLoginUser = loginUserApi.getUserByEmail(email);
                        // 如果不存在则创建
                        if(ObjectUtil.isEmpty(saBaseLoginUser)) {
                            // 根据邮箱自动创建B端用户
                            saBaseLoginUser = loginUserApi.createUserWithEmail(email);
                        }
                    } else {
                        throw new CommonException("不支持的手机号或邮箱无对应用户时策略类型：{}", strategy);
                    }
                    // 执行B端登录
                    return execLoginB(saBaseLoginUser, device);
                }
            }
        } else {
            // 判断邮箱无对应用户时的策略，如果为空则直接抛出异常
            if(ObjectUtil.isEmpty(strategy)) {
                throw new CommonException("邮箱：{}不存在对应用户", email);
            } else {
                // 如果不允许登录，则抛出异常
                if(AuthStrategyWhenNoUserWithPhoneOrEmailEnum.NOT_ALLOW_LOGIN.getValue().equals(strategy)) {
                    throw new CommonException("邮箱：{}不存在对应用户", email);
                } else {
                    // 定义C端用户
                    SaBaseClientLoginUser saBaseClientLoginUser;
                    if(AuthStrategyWhenNoUserWithPhoneOrEmailEnum.ALLOW_LOGIN.getValue().equals(strategy)) {
                        // 允许登录，即用户存在
                        saBaseClientLoginUser = clientLoginUserApi.getClientUserByEmail(email);
                    }else if(AuthStrategyWhenNoUserWithPhoneOrEmailEnum.AUTO_CREATE_USER.getValue().equals(strategy)) {
                        // 依然先查询该用户是否存在
                        saBaseClientLoginUser = clientLoginUserApi.getClientUserByEmail(email);
                        // 如果不存在则创建
                        if(ObjectUtil.isEmpty(saBaseClientLoginUser)) {
                            // 根据邮箱自动创建C端用户
                            saBaseClientLoginUser = clientLoginUserApi.createClientUserWithEmail(email);
                        }
                    } else {
                        throw new CommonException("不支持的手机号或邮箱无对应用户时策略类型：{}", strategy);
                    }
                    // 执行C端登录
                    return execLoginC(saBaseClientLoginUser, device, "EMAIL");
                }
            }
        }
    }

    /**
     * C 端必须手机号+短信验证码；B 端按开关校验图形验证码。密码 SM2 解密后建号。
     */
    @Override
    public void register(AuthRegisterParam authRegisterParam, String type) {
        // 校验是否允许注册
        this.checkAllowRegisterFlag(type);
        // 获取账号
        String account = authRegisterParam.getAccount();
        // 获取密码
        String password = authRegisterParam.getPassword();
        if (ClientRegisterSupport.requiresSmsOtp(type)) {
            // C 端：必须手机号 + 短信验证码，图形验证码不够
            ClientRegisterSupport.requireCPhoneAccount(account);
            account = account.trim();
            authRegisterParam.setAccount(account);
            ClientRegisterSupport.requireSmsOtp(authRegisterParam.getValidCode(), authRegisterParam.getValidCodeReqNo());
            validValidCode(account, authRegisterParam.getValidCode(), authRegisterParam.getValidCodeReqNo());
        } else {
            // 校验验证码
            boolean defaultCaptchaOpen;
            if(SaClientTypeEnum.B.getValue().equals(type)) {
                defaultCaptchaOpen = getDefaultCaptchaOpenForB();
            } else {
                defaultCaptchaOpen = getDefaultCaptchaOpenForC();
            }
            if(Convert.toBool(defaultCaptchaOpen)) {
                // 获取验证码
                String validCode = authRegisterParam.getValidCode();
                // 获取验证码请求号
                String validCodeReqNo = authRegisterParam.getValidCodeReqNo();
                // 开启验证码则必须传入验证码
                if(ObjectUtil.isEmpty(validCode)) {
                    throw new CommonException(AuthExceptionEnum.VALID_CODE_EMPTY.getValue());
                }
                // 开启验证码则必须传入验证码请求号
                if(ObjectUtil.isEmpty(validCodeReqNo)) {
                    throw new CommonException(AuthExceptionEnum.VALID_CODE_REQ_NO_EMPTY.getValue());
                }
                // 执行校验图形验证码
                validValidCode(null, validCode, validCodeReqNo);
            }
        }
        // SM2解密前端传来的密码（兼容明文密码，开放接口对接常见场景）
        String passwordDecrypt = this.resolvePassword(password);
        // 根据账号获取用户信息，根据B端或C端判断
        if(SaClientTypeEnum.B.getValue().equals(type)) {
            loginUserApi.doRegister(account, passwordDecrypt);
        } else {
            clientLoginUserApi.doRegister(account, passwordDecrypt, resolveClientParentUserId(authRegisterParam));
        }
    }

    /**
     * C 端注册推荐人：优先 parentUserId；否则用 inviteCode（邀请人 account）解析。
     */
    private String resolveClientParentUserId(AuthRegisterParam authRegisterParam) {
        if (StrUtil.isNotBlank(authRegisterParam.getParentUserId())) {
            return authRegisterParam.getParentUserId().trim();
        }
        if (StrUtil.isBlank(authRegisterParam.getInviteCode())) {
            return null;
        }
        String inviteCode = authRegisterParam.getInviteCode().trim();
        SaBaseClientLoginUser inviter = clientLoginUserApi.getClientUserByAccount(inviteCode);
        if (ObjectUtil.isEmpty(inviter)) {
            throw new CommonException("邀请码无效");
        }
        return inviter.getId();
    }

    /**
     * 解析登录/注册密码：优先 SM2 解密；明显为明文时直接使用。
     * <p>开放接口若未做 SM2 加密直接传明文，原先 doSm2Decrypt 会得到空串，
     * 进而误报「密码最小长度应为：6」。</p>
     */
    private String resolvePassword(String password) {
        if (StrUtil.isBlank(password)) {
            return password;
        }
        String trimmed = password.trim();
        // SM2 密文一般为较长十六进制；短串或非 hex 按明文处理
        boolean maybeSm2Cipher = trimmed.length() >= 80 && trimmed.matches("(?i)^[0-9a-f]+$");
        if (!maybeSm2Cipher) {
            return trimmed;
        }
        try {
            String decrypted = CommonCryptogramUtil.doSm2Decrypt(trimmed);
            if (StrUtil.isNotBlank(decrypted)) {
                return decrypted;
            }
        } catch (Exception e) {
            throw new CommonException(AuthExceptionEnum.PWD_DECRYPT_ERROR.getValue());
        }
        throw new CommonException(AuthExceptionEnum.PWD_DECRYPT_ERROR.getValue());
    }

    /**
     * 动态口令登录：开关打开后先过图形验证码，再校验 OTP。
     */
    @Override
    public String doLoginByOtp(AuthOtpLoginParam authOtpLoginParam, String type) {
        limitLogin(type, authOtpLoginParam.getAccount());
        // 校验是否允许动态口令登录
        this.checkAllowOtpLoginFlag(type);
        // 定义验证码是否打开
        boolean defaultCaptchaOpen;
        if(SaClientTypeEnum.B.getValue().equals(type)) {
            defaultCaptchaOpen = this.getDefaultCaptchaOpenForB();
        } else {
            defaultCaptchaOpen = this.getDefaultCaptchaOpenForC();
        }
        // 获取验证码
        String validCode = authOtpLoginParam.getValidCode();
        // 获取请求号
        String validCodeReqNo = authOtpLoginParam.getValidCodeReqNo();
        // 验证码不能为空校验
        if(defaultCaptchaOpen) {
            if(ObjectUtil.hasEmpty(validCode, validCodeReqNo)) {
                throw new CommonException("验证码不能为空");
            }
            // 校验验证码
            this.validValidCode(null, authOtpLoginParam.getValidCode(), authOtpLoginParam.getValidCodeReqNo());
        }
        // 获取账号
        String account = authOtpLoginParam.getAccount();
        // 定义用户id
        String userId;
        // 根据id获取用户信息，根据B端或C端判断
        if(SaClientTypeEnum.B.getValue().equals(type)) {
            SaBaseLoginUser saBaseLoginUser = loginUserApi.getUserByAccount(account);
            if (ObjectUtil.isEmpty(saBaseLoginUser)) {
                throw new CommonException("账号错误");
            }
            userId = saBaseLoginUser.getId();
        } else {
            SaBaseClientLoginUser saBaseClientLoginUser = clientLoginUserApi.getClientUserByAccount(account);
            if (ObjectUtil.isEmpty(saBaseClientLoginUser)) {
                throw new CommonException("账号错误");
            }
            userId = saBaseClientLoginUser.getId();
        }
        // 获取用户扩展信息
        String otpSecretKey;
        if(SaClientTypeEnum.B.getValue().equals(type)) {
            JSONObject sysUserExtJsonObject = sysUserApi.getOrCreateSysUserExt(userId);
            if(!sysUserExtJsonObject.getBool("hasBindOtp")) {
                throw new CommonException("该账号未绑定动态口令");
            }
            // 解密密钥
            otpSecretKey = CommonCryptogramUtil.doSm4CbcDecrypt(sysUserExtJsonObject.getStr("otpSecretKey"));
        } else {
            JSONObject clientUserExtJsonObject = clientUserApi.getOrCreateClientUserExt(userId);
            if(!clientUserExtJsonObject.getBool("hasBindOtp")) {
                clientLoginUserApi.recordClientLoginFail(userId, "OTP");
                throw new CommonException("该账号未绑定动态口令");
            }
            // 解密密钥
            otpSecretKey = CommonCryptogramUtil.doSm4CbcDecrypt(clientUserExtJsonObject.getStr("otpSecretKey"));
        }

        // 获取动态口令
        String otpCode = authOtpLoginParam.getOtpCode();
        // 校验动态口令
        boolean isValid = CommonOtpUtil.validateCode(otpSecretKey, otpCode, 1);
        if(!isValid){
            if(!SaClientTypeEnum.B.getValue().equals(type)) {
                clientLoginUserApi.recordClientLoginFail(userId, "OTP");
            }
            throw new CommonException("动态口令错误");
        }
        // 获取设备
        String device = authOtpLoginParam.getDevice();
        // 执行登录
        if(SaClientTypeEnum.B.getValue().equals(type)) {
            return this.doLoginByAccount(account, ObjectUtil.isNotEmpty(device)?device:AuthDeviceTypeEnum.PC.getValue(), SaClientTypeEnum.B.getValue());
        } else {
            return this.doLoginById(userId, ObjectUtil.isNotEmpty(device)?device:AuthDeviceTypeEnum.PC.getValue(),
                    SaClientTypeEnum.C.getValue(), "OTP");
        }
    }

    /**
     * 校验是否允许动态口令登录
     *
     * @author xuyuxiang
     * @date 2026/7/9 17:54
     **/
    private void checkAllowOtpLoginFlag(String type) {
        // 是否允许邮箱登录
        String allowOtpLoginFlag;
        if(SaClientTypeEnum.B.getValue().equals(type)) {
            allowOtpLoginFlag = devConfigApi.getValueByKey(QL_SYS_DEFAULT_ALLOW_OTP_LOGIN_FLAG_FOR_B_KEY);
        } else {
            allowOtpLoginFlag = devConfigApi.getValueByKey(QL_SYS_DEFAULT_ALLOW_OTP_LOGIN_FLAG_FOR_C_KEY);
        }
        if(ObjectUtil.isNotEmpty(allowOtpLoginFlag)) {
            if(!Convert.toBool(allowOtpLoginFlag)) {
                throw new CommonException("管理员未开启动态口令登录");
            }
        } else {
            throw new CommonException("管理员未开启动态口令登录");
        }
    }

    @Override
    public String doLoginByThirdToken(AuthThirdTokenLoginParam authThirdTokenLoginParam) {
        // 校验是否配置了第三方用户信息接口地址（配置了即开启）
        String userInfoUrl = authThirdClientProperties.getUserInfoUrl();
        if(ObjectUtil.isEmpty(userInfoUrl)) {
            throw new CommonException("未配置第三方用户信息接口地址，无法使用Token交换登录");
        }
        // 用accessToken调用第三方用户信息接口
        JSONObject thirdUserInfo = requestThirdUserInfo(userInfoUrl, authThirdTokenLoginParam.getAccessToken());
        // 从第三方返回中解析用户信息（固定字段：account、email、phone）
        String thirdAccount = thirdUserInfo.getStr("account");
        String thirdEmail = thirdUserInfo.getStr("email");
        String thirdPhone = thirdUserInfo.getStr("phone");
        // 三级降级匹配本地用户：account → email → phone
        SaBaseLoginUser saBaseLoginUser = matchLocalUser(thirdAccount, thirdEmail, thirdPhone);
        // 执行B端登录
        return execLoginB(saBaseLoginUser, AuthDeviceTypeEnum.PC.getValue());
    }

    /**
     * 调用第三方用户信息接口
     * 规范：GET请求，Header传Authorization: Bearer xxx
     * 返回格式：{code:200, data:{account,email,phone}}
     */
    private JSONObject requestThirdUserInfo(String userInfoUrl, String accessToken) {
        try {
            HttpResponse response = HttpRequest.get(userInfoUrl)
                    .header("Authorization", "Bearer " + accessToken)
                    .timeout(10000)
                    .execute();
            if(!response.isOk()) {
                throw new CommonException("调用第三方用户信息接口失败，HTTP状态码：{}", response.getStatus());
            }
            String body = response.body();
            if(ObjectUtil.isEmpty(body)) {
                throw new CommonException("第三方用户信息接口返回为空");
            }
            JSONObject resultJson = JSONUtil.parseObj(body);
            // 校验code
            Integer code = resultJson.getInt("code");
            if(code == null || code != 200) {
                throw new CommonException("第三方用户信息接口返回业务异常，code={}", code);
            }
            // 提取data
            JSONObject dataJson = resultJson.getJSONObject("data");
            if(ObjectUtil.isEmpty(dataJson)) {
                throw new CommonException("第三方用户信息接口返回数据中未找到data字段");
            }
            return dataJson;
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            throw new CommonException("调用第三方用户信息接口异常：{}", e.getMessage());
        }
    }

    /**
     * 三级降级匹配本地用户：account → email → phone
     */
    private SaBaseLoginUser matchLocalUser(String thirdAccount, String thirdEmail, String thirdPhone) {
        // 优先通过account查找
        if(StrUtil.isNotBlank(thirdAccount)) {
            SaBaseLoginUser user = loginUserApi.getUserByAccount(thirdAccount);
            if(ObjectUtil.isNotEmpty(user)) {
                return user;
            }
        }
        // 其次通过email查找
        if(StrUtil.isNotBlank(thirdEmail)) {
            SaBaseLoginUser user = loginUserApi.getUserByEmail(thirdEmail);
            if(ObjectUtil.isNotEmpty(user)) {
                return user;
            }
        }
        // 最后通过phone查找
        if(StrUtil.isNotBlank(thirdPhone)) {
            SaBaseLoginUser user = loginUserApi.getUserByPhone(thirdPhone);
            if(ObjectUtil.isNotEmpty(user)) {
                return user;
            }
        }
        // 三种方式都找不到
        throw new CommonException("第三方用户（account={}, email={}, phone={}）在本系统中未找到对应用户，请联系管理员同步用户",
                thirdAccount, thirdEmail, thirdPhone);
    }

    /**
     * 校验是否开启注册
     *
     * @author xuyuxiang
     * @date 2026/8/25 12:45
     **/
    private void checkAllowRegisterFlag(String type) {
        // 是否允许注册
        String allowRegisterFlag;
        if(SaClientTypeEnum.B.getValue().equals(type)) {
            allowRegisterFlag = devConfigApi.getValueByKey(QL_SYS_DEFAULT_ALLOW_REGISTER_FLAG_FOR_B_KEY);
        } else {
            allowRegisterFlag = devConfigApi.getValueByKey(QL_SYS_DEFAULT_ALLOW_REGISTER_FLAG_FOR_C_KEY);
        }
        if(ObjectUtil.isNotEmpty(allowRegisterFlag)) {
            if(!Convert.toBool(allowRegisterFlag)) {
                throw new CommonException("管理员未开启注册");
            }
        } else {
            throw new CommonException("管理员未开启注册");
        }
    }

    /**
     * 获取验证码失效时间（单位：秒）
     *
     * @author xuyuxiang
     * @date 2026/7/24 10:24
     **/
    private long getValidCodeExpiredDuration(String type) {
        // 默认5分钟
        int defaultExpiredTime = 5;
        // 获取配置验证码失效时间（单位：分钟）
        String configCaptchaExpiredDuration;
        if(SaClientTypeEnum.B.getValue().equals(type)) {
            configCaptchaExpiredDuration = devConfigApi.getValueByKey(QL_SYS_DEFAULT_CAPTCHA_EXPIRED_DURATION_FOR_B_KEY);
        } else {
            configCaptchaExpiredDuration = devConfigApi.getValueByKey(QL_SYS_DEFAULT_CAPTCHA_EXPIRED_DURATION_FOR_C_KEY);
        }
        // 判断是否为空
        if(ObjectUtil.isNotEmpty(configCaptchaExpiredDuration)){
            // 配置了则使用配置的失效时间
            defaultExpiredTime = Convert.toInt(configCaptchaExpiredDuration);
        }
        // 转为秒
        return defaultExpiredTime * 60L;
    }
}