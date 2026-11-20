/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.dict.enums;

import lombok.Getter;
import vip.ql.common.exception.CommonException;

/**
 * 业务字典分类枚举
 *
 * @author xuyuxiang
 */
@Getter
public enum BizDictCategoryEnum {

    /**
     * 业务
     */
    BIZ("BIZ");

    private final String value;

    BizDictCategoryEnum(String value) {
        this.value = value;
    }

    public static void validate(String value) {
        boolean flag = BIZ.getValue().equals(value);
        if(!flag) {
            throw new CommonException("不支持的字典分类：{}", value);
        }
    }
}
