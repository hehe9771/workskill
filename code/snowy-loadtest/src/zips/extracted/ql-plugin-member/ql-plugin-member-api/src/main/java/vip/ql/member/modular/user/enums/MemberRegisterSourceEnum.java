/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.enums;

import cn.hutool.core.util.StrUtil;

/**
 * 会员注册来源展示
 */
public enum MemberRegisterSourceEnum {

    H5("H5", "H5"),
    WECHAT_MINI("WECHAT_MINI", "小程序"),
    MINI("MINI", "小程序"),
    MP("MP", "小程序"),
    APP("APP", "App"),
    ANDROID("ANDROID", "App"),
    IOS("IOS", "App"),
    SYSTEM_ADD("SYSTEM_ADD", "系统添加");

    private final String code;
    private final String label;

    MemberRegisterSourceEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static String getLabel(String code) {
        if (StrUtil.isBlank(code)) {
            return "-";
        }
        for (MemberRegisterSourceEnum item : values()) {
            if (item.code.equalsIgnoreCase(code)) {
                return item.label;
            }
        }
        return code;
    }
}
