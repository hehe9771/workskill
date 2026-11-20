/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.util;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import org.springframework.core.env.Environment;

/**
 * 开发态异常详情：local/dev/test 或显式开关开启时，将 Java 异常摘要回传前端，便于联调定位。
 *
 * @author lyq
 */
public final class CommonExceptionDetailUtil {

    private static final int MAX_MSG_LENGTH = 1000;

    private CommonExceptionDetailUtil() {
    }

    /**
     * 是否向客户端暴露异常详情（生产默认关闭）。
     */
    public static boolean exposeErrorDetail() {
        try {
            Environment env = SpringUtil.getBean(Environment.class);
            Boolean enabled = env.getProperty("ql.config.common.expose-error-detail", Boolean.class);
            if (Boolean.TRUE.equals(enabled)) {
                return true;
            }
            if (Boolean.FALSE.equals(enabled)) {
                // 显式关掉后，即便 local/dev 也不回异常详情
                return false;
            }
            for (String profile : env.getActiveProfiles()) {
                if ("local".equalsIgnoreCase(profile)
                        || "dev".equalsIgnoreCase(profile)
                        || "test".equalsIgnoreCase(profile)) {
                    return true;
                }
            }
        } catch (Exception ignored) {
            // Spring 未就绪时按不暴露处理
        }
        return false;
    }

    /**
     * 未知异常对外文案：开发态带类型与根因，生产态仅「服务器异常」。
     */
    public static String unknownErrorMsg(Throwable e) {
        if (!exposeErrorDetail() || e == null) {
            return "服务器异常";
        }
        return StrUtil.maxLength(buildDetail(e), MAX_MSG_LENGTH);
    }

    /**
     * 数据层异常对外文案。
     */
    public static String dataErrorMsg(Throwable e) {
        if (!exposeErrorDetail() || e == null) {
            return "数据操作异常";
        }
        return StrUtil.maxLength("数据操作异常：" + buildDetail(e), MAX_MSG_LENGTH);
    }

    /**
     * 通用前缀 + 详情（开发态）。
     */
    public static String withDetail(String safeMsg, Throwable e) {
        if (!exposeErrorDetail() || e == null) {
            return safeMsg;
        }
        return StrUtil.maxLength(safeMsg + "：" + buildDetail(e), MAX_MSG_LENGTH);
    }

    private static String buildDetail(Throwable e) {
        Throwable root = e;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        StringBuilder sb = new StringBuilder();
        sb.append('[').append(e.getClass().getSimpleName()).append("] ");
        sb.append(StrUtil.blankToDefault(e.getMessage(), "无 message"));
        if (root != e) {
            // 外层包装异常时把根因类型和文案一并带上
            sb.append(" | 根因[").append(root.getClass().getSimpleName()).append("] ");
            sb.append(StrUtil.blankToDefault(root.getMessage(), "无 message"));
        }
        return sb.toString();
    }
}
