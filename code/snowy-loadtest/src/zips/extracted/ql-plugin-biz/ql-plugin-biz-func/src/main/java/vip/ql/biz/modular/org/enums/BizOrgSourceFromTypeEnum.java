/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.org.enums;

import lombok.Getter;

/**
 * 机构来源类型枚举
 *
 * @author xuyuxiang
 **/
@Getter
public enum BizOrgSourceFromTypeEnum {

    /** 系统自建 */
    SYSTEM_ADD("SYSTEM_ADD"),

    /** 身份源 */
    ID_SOURCE("ID_SOURCE");

    private final String value;

    BizOrgSourceFromTypeEnum(String value) {
        this.value = value;
    }
}
