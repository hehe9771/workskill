package vip.ql.common.tdengine;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 系统配置 QL_TDENGINE_ENABLED 控制是否读写涛思。没有这一项时，退回 yaml 的 ql.tdengine.enabled。
 */
@Component
public class TdengineRuntimeSwitch {

    public static final String CONFIG_KEY = "QL_TDENGINE_ENABLED";
    private static final long TTL_MS = 10_000L;

    private final TdengineProperties properties;
    private final ApplicationContext applicationContext;

    private volatile boolean cached;
    private volatile long cachedAt;

    public TdengineRuntimeSwitch(TdengineProperties properties, ApplicationContext applicationContext) {
        this.properties = properties;
        this.applicationContext = applicationContext;
    }

    /** 单测固定开关，不再读配置。 */
    public static TdengineRuntimeSwitch fixed(boolean enabled) {
        TdengineProperties properties = new TdengineProperties();
        properties.setEnabled(enabled);
        TdengineRuntimeSwitch runtimeSwitch = new TdengineRuntimeSwitch(properties, null);
        runtimeSwitch.cached = enabled;
        runtimeSwitch.cachedAt = Long.MAX_VALUE;
        return runtimeSwitch;
    }

    public boolean enabled() {
        long now = System.currentTimeMillis();
        if (cachedAt == Long.MAX_VALUE || (cachedAt > 0 && now - cachedAt < TTL_MS)) {
            return cached;
        }
        synchronized (this) {
            now = System.currentTimeMillis();
            if (cachedAt > 0 && now - cachedAt < TTL_MS) {
                return cached;
            }
            boolean next;
            try {
                next = resolve();
            } catch (RuntimeException ex) {
                if (cachedAt > 0) {
                    cachedAt = System.currentTimeMillis();
                    return cached;
                }
                next = properties.isEnabled();
            }
            cached = next;
            cachedAt = System.currentTimeMillis();
            return next;
        }
    }

    static boolean parse(String value, boolean fallback) {
        if (value == null) {
            return fallback;
        }
        return "true".equalsIgnoreCase(value.trim());
    }

    private boolean resolve() {
        return parse(readConfig(), properties.isEnabled());
    }

    private String readConfig() {
        if (applicationContext == null) {
            return null;
        }
        try {
            Class<?> type = Class.forName("vip.ql.dev.api.DevConfigApi");
            Map<String, ?> beans = applicationContext.getBeansOfType(type);
            if (beans.isEmpty()) {
                return null;
            }
            Object api = beans.values().iterator().next();
            Object value = type.getMethod("getValueByKey", String.class).invoke(api, CONFIG_KEY);
            if (value == null) {
                return null;
            }
            String text = String.valueOf(value).trim();
            return text.isEmpty() ? null : text;
        } catch (ReflectiveOperationException | BeansException ex) {
            throw new IllegalStateException("读取涛思开关失败", ex);
        }
    }
}
