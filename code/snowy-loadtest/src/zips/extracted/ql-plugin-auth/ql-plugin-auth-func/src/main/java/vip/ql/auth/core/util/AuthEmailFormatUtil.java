/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.core.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONObject;
import vip.ql.dev.api.DevConfigApi;

/**
 * 认证相关邮件格式化工具类
 *
 * @author xuyuxiang
 **/
public class AuthEmailFormatUtil {

    /** 系统名称 */
    private static final String QL_SYS_NAME_KEY = "QL_SYS_NAME";

    /**
     * 格式化邮件内容
     *
     * @author xuyuxiang
     * @date 2026/6/30 16:54
     **/
    public static String format(String content, JSONObject paramMap) {
        DevConfigApi devConfigApi = SpringUtil.getBean(DevConfigApi.class);
        // 获取系统名称
        String sysName = devConfigApi.getValueByKey(QL_SYS_NAME_KEY);
        // 系统名称
        paramMap.set("sysName", sysName);
        // 当前时间
        paramMap.set("sysNowTime", DateUtil.now());
        return StrUtil.format(content, paramMap);
    }
}
