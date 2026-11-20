/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.group.enums;

import lombok.Getter;

/**
 * 用户组枚举
 *
 * @author yubaoshan
 **/
@Getter
public enum BizGroupEnum {

    /** 测试 */
    TEST("TEST");

    private final String value;

    BizGroupEnum(String value) {
        this.value = value;
    }
}
