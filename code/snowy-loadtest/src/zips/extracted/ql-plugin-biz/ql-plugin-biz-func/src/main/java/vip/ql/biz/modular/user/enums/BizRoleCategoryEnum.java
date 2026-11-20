/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.user.enums;

import lombok.Getter;
import vip.ql.common.exception.CommonException;

/**
 * 角色分类枚举
 *
 * @author xuyuxiang
 **/
@Getter
public enum BizRoleCategoryEnum {

    /** 全局 */
    GLOBAL("GLOBAL"),

    /** 组织 */
    ORG("ORG");

    private final String value;

    BizRoleCategoryEnum(String value) {
        this.value = value;
    }

    public static void validate(String value) {
        boolean flag = GLOBAL.getValue().equals(value) || ORG.getValue().equals(value);
        if(!flag) {
            throw new CommonException("不支持的角色分类：{}", value);
        }
    }
}
