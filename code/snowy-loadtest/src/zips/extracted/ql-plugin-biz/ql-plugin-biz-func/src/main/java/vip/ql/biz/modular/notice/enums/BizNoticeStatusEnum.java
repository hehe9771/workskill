/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.notice.enums;

import lombok.Getter;
import vip.ql.common.exception.CommonException;

/**
 * 通知公告状态枚举
 *
 * @author yubaoshan
 */
@Getter
public enum BizNoticeStatusEnum {

    /**
     * 正常
     */
    ENABLE("ENABLE"),

    /**
     * 禁用
     */
    DISABLE("DISABLE");

    private final String value;

    BizNoticeStatusEnum(String value) {
        this.value = value;
    }

    public static void validate(String value) {
        boolean flag = ENABLE.getValue().equals(value) || DISABLE.getValue().equals(value);
        if(!flag) {
            throw new CommonException("不支持的状态：{}", value);
        }
    }
}
