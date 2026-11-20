package vip.ql.common.auth;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import vip.ql.common.consts.AppConstant;
import vip.ql.common.exception.CommonException;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class InnerFeignAuthSupportTest {

    @AfterEach
    void reset() {
        InnerFeignAuthSupport.resetForTest();
    }

    @Test
    void applyHeader_writesConfiguredToken() {
        InnerFeignAuthSupport.setTokenSourceForTest(() -> "secret-1");
        Map<String, String> headers = new LinkedHashMap<>();

        InnerFeignAuthSupport.applyHeader(headers::put);

        assertEquals("secret-1", headers.get(AppConstant.INNER_FEIGN_TOKEN_HEADER));
        assertEquals("X-QL-Inner-Token", AppConstant.INNER_FEIGN_TOKEN_HEADER);
    }

    @Test
    void applyHeader_replacesSpoofedValue() {
        InnerFeignAuthSupport.setTokenSourceForTest(() -> "secret-1");
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put(AppConstant.INNER_FEIGN_TOKEN_HEADER, "spoofed");

        InnerFeignAuthSupport.applyHeader(headers::remove, headers::put);

        assertEquals("secret-1", headers.get(AppConstant.INNER_FEIGN_TOKEN_HEADER));
    }

    @Test
    void applyHeader_stripsSpoofWhenTokenBlank() {
        InnerFeignAuthSupport.setTokenSourceForTest(() -> "");
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put(AppConstant.INNER_FEIGN_TOKEN_HEADER, "spoofed");

        InnerFeignAuthSupport.applyHeader(headers::remove, headers::put);

        assertEquals(null, headers.get(AppConstant.INNER_FEIGN_TOKEN_HEADER));
    }

    @Test
    void requireValid_acceptsMatchingToken() {
        InnerFeignAuthSupport.setTokenSourceForTest(() -> "secret-1");
        assertDoesNotThrow(() -> InnerFeignAuthSupport.requireValid("secret-1"));
    }

    @Test
    void requireValid_rejectsMissingOrWrongTokenWhenConfigured() {
        InnerFeignAuthSupport.setTokenSourceForTest(() -> "secret-1");
        CommonException missing = assertThrows(CommonException.class, () -> InnerFeignAuthSupport.requireValid(null));
        assertEquals("内部调用未授权", missing.getMessage());
        CommonException wrong = assertThrows(CommonException.class, () -> InnerFeignAuthSupport.requireValid("nope"));
        assertEquals("内部调用未授权", wrong.getMessage());
    }

    @Test
    void requireValid_allowsBlankTokenOutsideProd() {
        InnerFeignAuthSupport.setTokenSourceForTest(() -> "");
        InnerFeignAuthSupport.setProdForTest(false);
        assertDoesNotThrow(() -> InnerFeignAuthSupport.requireValid(null));
    }

    @Test
    void requireValid_rejectsBlankTokenInProd() {
        InnerFeignAuthSupport.setTokenSourceForTest(() -> "");
        InnerFeignAuthSupport.setProdForTest(true);
        CommonException ex = assertThrows(CommonException.class, () -> InnerFeignAuthSupport.requireValid(null));
        assertEquals("内部调用未授权", ex.getMessage());
    }

    @Test
    void assertConfiguredIfProd_failsWhenBlank() {
        InnerFeignAuthSupport.setTokenSourceForTest(() -> " ");
        InnerFeignAuthSupport.setProdForTest(true);
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                InnerFeignAuthSupport::assertConfiguredIfProd);
        assertEquals("生产环境必须配置 QL_INNER_FEIGN_TOKEN", ex.getMessage());
    }

    @Test
    void assertConfiguredIfProd_passesWhenTokenPresent() {
        InnerFeignAuthSupport.setTokenSourceForTest(() -> "prod-token");
        InnerFeignAuthSupport.setProdForTest(true);
        assertDoesNotThrow(InnerFeignAuthSupport::assertConfiguredIfProd);
    }
}
