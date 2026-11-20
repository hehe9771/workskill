/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client;

import cn.hutool.core.util.PhoneUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import vip.ql.common.exception.CommonException;

/**
 * 下单、签到前确认 C 端用户已经绑定手机号。
 * 调用方没注入用户接口时不拦截，避免单测在没有会员服务时被挡住。
 */
public final class BoundPhoneGuard {

    public static final String MESSAGE = "请先绑定手机号";

    private BoundPhoneGuard() {
    }

    /**
     * 手机号列优先。历史账号把手机号写在 account 上、phone 列为空，也算已绑定。
     */
    public static String boundPhone(String phone, String account) {
        if (StrUtil.isNotBlank(phone)) {
            return phone.trim();
        }
        String accountPhone = StrUtil.trim(account);
        if (StrUtil.isNotBlank(accountPhone) && PhoneUtil.isMobile(accountPhone)) {
            return accountPhone;
        }
        return null;
    }

    public static void require(ClientUserApi api, Long userId) {
        if (api == null || userId == null) {
            return;
        }
        JSONObject user = api.getUserByIdWithoutException(String.valueOf(userId));
        String phone = user == null ? null : boundPhone(user.getStr("phone"), user.getStr("account"));
        if (StrUtil.isBlank(phone)) {
            throw new CommonException(MESSAGE);
        }
    }
}
