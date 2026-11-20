package vip.ql.auth.core.enums;

/**
 * 注销账号再次用手机号或微信授权登录时，恢复原账号，不当作新用户。
 * 密码登录不恢复，避免别人拿旧密码把已注销账号打开。
 */
public final class ClientAccountRestore {

    private ClientAccountRestore() {
    }

    public static boolean onVerifiedLogin(String status, String channel) {
        return ClientUserStatusEnum.CANCELLED.getValue().equals(status)
                && ("PHONE".equals(channel) || "WX_MINI".equals(channel));
    }
}
