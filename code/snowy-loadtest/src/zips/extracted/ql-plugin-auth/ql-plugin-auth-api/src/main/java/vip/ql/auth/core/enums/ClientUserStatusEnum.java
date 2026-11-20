/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.core.enums;

import lombok.Getter;
import vip.ql.common.exception.CommonException;

/**
 * C端用户状态枚举
 *
 * @author xuyuxiang
 */
@Getter
public enum ClientUserStatusEnum {

    /**
     * 正常
     */
    ENABLE("ENABLE"),

    /**
     * 停用（管理员停用，不会因重新登录自动恢复）
     */
    DISABLED("DISABLED"),

    /**
     * 用户自行注销。账号仍在，同一手机号再次验证登录时恢复，不新建用户。
     */
    CANCELLED("CANCELLED");

    private final String value;

    ClientUserStatusEnum(String value) {
        this.value = value;
    }

    public static void validate(String value) {
        boolean flag = ENABLE.getValue().equals(value) || DISABLED.getValue().equals(value)
                || CANCELLED.getValue().equals(value);
        if(!flag) {
            throw new CommonException("不支持的C端用户状态：{}", value);
        }
    }
}
