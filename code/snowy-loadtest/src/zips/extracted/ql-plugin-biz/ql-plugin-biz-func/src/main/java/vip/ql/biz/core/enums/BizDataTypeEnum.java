/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.core.enums;

import lombok.Getter;

/**
 * 业务模块数据类型枚举
 *
 * @author xuyuxiang
 **/
@Getter
public enum BizDataTypeEnum {

    /**
     * 机构
     */
    ORG("ORG"),

    /**
     * 岗位
     */
    POSITION("POSITION"),

    /**
     * 人员
     */
    USER("USER"),

    /**
     * 用户组
     */
    GROUP("GROUP");


    private final String value;

    BizDataTypeEnum(String value) {
        this.value = value;
    }

}
