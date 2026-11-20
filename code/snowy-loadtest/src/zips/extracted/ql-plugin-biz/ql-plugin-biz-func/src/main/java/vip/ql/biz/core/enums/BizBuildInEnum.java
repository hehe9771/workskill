/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.core.enums;

import lombok.Getter;

/**
 * 系统内置的不可删除的标识枚举
 *
 * @author xuyuxiang
 **/
@Getter
public enum BizBuildInEnum {

    /**
     * 超管用户账号
     */
    BUILD_IN_USER_ACCOUNT("superAdmin", "超管");

    private final String value;

    private final String name;

    BizBuildInEnum(String value, String name) {
        this.value = value;
        this.name = name;
    }
}
