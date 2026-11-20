/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.modular.login.support;

import cn.hutool.core.util.PhoneUtil;
import cn.hutool.core.util.StrUtil;
import vip.ql.auth.core.enums.SaClientTypeEnum;
import vip.ql.common.exception.CommonException;

/**
 * C 端注册门槛：必须手机号 + 短信验证码。
 *
 * @author lyq
 */
public final class ClientRegisterSupport {

    private ClientRegisterSupport() {}

    /**
     * C 端必须走短信 OTP；B 端不强制。
     */
    public static boolean requiresSmsOtp(String type) {
        return SaClientTypeEnum.C.getValue().equals(type);
    }

    /**
     * C 端账号只能是手机号，邮箱/用户名不允许注册。
     */
    public static void requireCPhoneAccount(String account) {
        if (StrUtil.isBlank(account) || !PhoneUtil.isMobile(account.trim())) {
            throw new CommonException("请使用手机号注册");
        }
    }

    /**
     * 短信验证码和请求号都要有，前端须先调获取验证码接口。
     */
    public static void requireSmsOtp(String validCode, String validCodeReqNo) {
        if (StrUtil.isBlank(validCode) || StrUtil.isBlank(validCodeReqNo)) {
            throw new CommonException("请先获取并填写短信验证码");
        }
    }
}
