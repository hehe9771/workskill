/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.modular.user.enums;

import lombok.Getter;

/**
 * 系统修改密码验证方式枚举
 *
 * @author xuyuxiang
 **/
@Getter
public enum ClientUpdatePasswordValidTypeEnum {

    /** 旧密码 */
    OLD("OLD"),

    /** 手机号 */
    PHONE("PHONE"),

    /** 邮箱 */
    EMAIL("EMAIL");

    private final String value;

    ClientUpdatePasswordValidTypeEnum(String value) {
        this.value = value;
    }
}
