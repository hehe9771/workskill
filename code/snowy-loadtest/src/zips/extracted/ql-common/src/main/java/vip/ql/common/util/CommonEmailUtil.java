/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.util;

import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.StrUtil;
import vip.ql.common.exception.CommonException;

/**
 * 通用邮件工具类
 *
 * @author xuyuxiang
 **/
public class CommonEmailUtil {

    /**
     * 判断是否邮箱
     *
     * @author xuyuxiang
     * @date 2026/7/1 17:51
     **/
    public static boolean isNotEmail(String email) {
        return !Validator.isEmail(email);
    }

    /**
     * 逗号分隔邮箱逐个校验，格式不对立刻抛。
     *
     * @author xuyuxiang
     * @date 2026/6/1 18:45
     **/
    public static void validEmail(String emails) {
        StrUtil.split(emails, StrUtil.COMMA).forEach(email -> {
            if(isNotEmail(email)) {
                throw new CommonException("邮件地址：{}格式错误", email);
            }
        });
    }
}
