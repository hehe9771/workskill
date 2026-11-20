/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.auth;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import vip.ql.common.consts.AppConstant;
import vip.ql.common.exception.CommonException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 服务间 Feign 内部令牌：请求头写出与入口校验。
 *
 * @author lyq
 */
public final class InnerFeignAuthSupport {

    public static final String TOKEN_PROPERTY = "QL_INNER_FEIGN_TOKEN";

    private static Supplier<String> tokenSource;
    private static Boolean prodOverride;

    private InnerFeignAuthSupport() {
    }

    public static void applyHeader(BiConsumer<String, String> headerSetter) {
        applyHeader(null, headerSetter);
    }

    public static void applyHeader(Consumer<String> headerRemover, BiConsumer<String, String> headerSetter) {
        if (headerRemover != null) {
            headerRemover.accept(AppConstant.INNER_FEIGN_TOKEN_HEADER);
        }
        String token = configuredToken();
        if (StrUtil.isNotBlank(token) && headerSetter != null) {
            headerSetter.accept(AppConstant.INNER_FEIGN_TOKEN_HEADER, token);
        }
    }

    public static void requireValid(String headerValue) {
        String expected = configuredToken();
        if (StrUtil.isBlank(expected)) {
            if (isProd()) {
                throw new CommonException("内部调用未授权");
            }
            return;
        }
        if (!constantTimeEquals(expected, headerValue)) {
            throw new CommonException("内部调用未授权");
        }
    }

    public static void assertConfiguredIfProd() {
        if (isProd() && StrUtil.isBlank(configuredToken())) {
            throw new IllegalStateException("生产环境必须配置 QL_INNER_FEIGN_TOKEN");
        }
    }

    public static void setTokenSourceForTest(Supplier<String> source) {
        tokenSource = source;
    }

    public static void setProdForTest(boolean prod) {
        prodOverride = prod;
    }

    public static void resetForTest() {
        tokenSource = null;
        prodOverride = null;
    }

    private static String configuredToken() {
        if (tokenSource != null) {
            return tokenSource.get();
        }
        try {
            String fromSpring = SpringUtil.getProperty(TOKEN_PROPERTY);
            if (StrUtil.isNotBlank(fromSpring)) {
                return fromSpring;
            }
        } catch (Exception ignored) {
            // Spring 未就绪时回退环境变量
        }
        return System.getenv(TOKEN_PROPERTY);
    }

    private static boolean isProd() {
        if (prodOverride != null) {
            return prodOverride;
        }
        try {
            String profiles = SpringUtil.getProperty("spring.profiles.active");
            return StrUtil.isNotBlank(profiles) && profiles.contains("prod");
        } catch (Exception ignored) {
            return false;
        }
    }

    private static boolean constantTimeEquals(String expected, String actual) {
        if (actual == null) {
            return false;
        }
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8));
    }
}
