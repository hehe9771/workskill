/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.enums;

import lombok.Getter;

/**
 * 是与否枚举
 *
 * @author yubaoshan
 **/
@Getter
public enum PayYesNoEnum {

    /** 是 */
    Y("Y"),

    /** 否 */
    N("N");

    private final String value;

    PayYesNoEnum(String value) {
        this.value = value;
    }
}
