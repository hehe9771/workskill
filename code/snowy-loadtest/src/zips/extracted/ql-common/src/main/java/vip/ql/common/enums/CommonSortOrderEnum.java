/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.enums;

import cn.hutool.core.util.StrUtil;
import lombok.Getter;
import vip.ql.common.exception.CommonException;

/**
 * 通用排序方式枚举
 * <p>存小写 ascend/descend（兼容 Ant Design）；校验与判断忽略大小写，兼容 ASCEND/DESCEND。</p>
 *
 * @author xuyuxiang
 **/
@Getter
public enum CommonSortOrderEnum {

    /** 升序 */
    ASC("ASCEND"),

    /** 降序 */
    DESC("DESCEND");

    private final String value;

    CommonSortOrderEnum(String value) {
        this.value = value.toLowerCase();
    }

    public static void validate(String value) {
        if (!isAsc(value) && !isDesc(value)) {
            throw new CommonException("不支持该排序方式：{}", value);
        }
    }

    /** 是否升序（忽略大小写） */
    public static boolean isAsc(String value) {
        return StrUtil.isNotBlank(value) && ASC.getValue().equalsIgnoreCase(value.trim());
    }

    /** 是否降序（忽略大小写） */
    public static boolean isDesc(String value) {
        return StrUtil.isNotBlank(value) && DESC.getValue().equalsIgnoreCase(value.trim());
    }
}
