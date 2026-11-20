/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.core.enums;

import lombok.Getter;

/**
 * 是否枚举
 *
 * @author yubaoshan
 **/
@Getter
public enum ClientYesOrNoEnum {

    /** 是 */
    YES("YES"),

    /** 否 */
    NO("NO");

    private final String value;

    ClientYesOrNoEnum(String value) {
        this.value = value;
    }
}
