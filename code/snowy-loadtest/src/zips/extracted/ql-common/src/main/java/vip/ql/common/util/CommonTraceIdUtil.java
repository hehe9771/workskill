/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.util;

import cn.hutool.core.util.StrUtil;
import jakarta.servlet.http.HttpServletRequest;

import java.util.UUID;

/**
 * TraceId工具类
 *
 * @author dongxiayu
 */
public class CommonTraceIdUtil {

    public static final String TRACE_ID_STRING = "traceId";

    private static final InheritableThreadLocal<String> TRACE_ID = new InheritableThreadLocal<>();

    /**
     * 优先沿用请求头里的 traceId，没有再生成无横线 UUID。
     */
    public static String generateTraceId(HttpServletRequest request) {
        String header = request.getHeader(TRACE_ID_STRING);
        if (header != null) {
            return header;
        }
        return UUID.randomUUID().toString().replace(StrUtil.DASHED, StrUtil.EMPTY);
    }

    public static String getTraceId() {
        return TRACE_ID.get();
    }

    /**
     * 当前线程已有 traceId 直接用，没有则从请求头生成并写入 ThreadLocal。
     */
    public static String getTraceId(HttpServletRequest request) {
        String traceId = getTraceId();
        if (traceId == null) {
            traceId = generateTraceId(request);
            setTraceId(traceId);
        }
        return traceId;
    }

    public static void setTraceId(String traceId) {
        TRACE_ID.set(traceId);
    }

    public static void clear() {
        TRACE_ID.remove();
    }
}
