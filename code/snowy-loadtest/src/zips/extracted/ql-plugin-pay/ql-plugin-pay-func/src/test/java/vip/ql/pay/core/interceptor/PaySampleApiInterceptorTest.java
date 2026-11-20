/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import vip.ql.pay.core.config.QlPayProperties;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PaySampleApiInterceptorTest {

    private static final String[] SAMPLE_PATHS = {
            "/pay/wx/codePay",
            "/pay/wx/qrPay",
            "/pay/wx/jsPay",
            "/pay/wx/h5Pay",
            "/pay/wx/authUrl",
            "/pay/wx/accountQuery",
            "/pay/ali/codePay",
            "/pay/ali/qrPay",
            "/pay/ali/pcPay",
            "/pay/ali/wapPay",
            "/pay/ali/accountQuery"
    };

    private static final String[] NOTIFY_PATHS = {
            "/pay/wx/notifyUrl",
            "/pay/wx/refundNotifyUrl",
            "/pay/wx/authNotifyUrl",
            "/pay/ali/notifyUrl",
            "/pay/notify/LESHUA_WX",
            "/pay/notify/JOINPAY_ALI"
    };

    @Test
    void returns404ForSamplePayEndpointsWhenDisabled() throws Exception {
        PaySampleApiInterceptor interceptor = interceptor(false);
        for (String path : SAMPLE_PATHS) {
            HttpServletRequest request = request(path, path);
            HttpServletResponse response = mock(HttpServletResponse.class);

            boolean proceed = interceptor.preHandle(request, response, new Object());

            assertFalse(proceed, path);
            verify(response).setStatus(404);
        }
    }

    @Test
    void returns404WhenContextPathPrefixesSampleUri() throws Exception {
        PaySampleApiInterceptor interceptor = interceptor(false);
        HttpServletRequest request = request("/api/pay/wx/codePay", "/pay/wx/codePay");
        HttpServletResponse response = mock(HttpServletResponse.class);

        boolean proceed = interceptor.preHandle(request, response, new Object());

        assertFalse(proceed);
        verify(response).setStatus(404);
    }

    @Test
    void returns404WhenOnlyRequestUriContainsSamplePath() throws Exception {
        PaySampleApiInterceptor interceptor = interceptor(false);
        HttpServletRequest request = request("/biz-app/pay/wx/qrPay", "/other");
        HttpServletResponse response = mock(HttpServletResponse.class);

        boolean proceed = interceptor.preHandle(request, response, new Object());

        assertFalse(proceed);
        verify(response).setStatus(404);
    }

    @Test
    void returns404WhenOnlyServletPathContainsSamplePath() throws Exception {
        PaySampleApiInterceptor interceptor = interceptor(false);
        HttpServletRequest request = request("/gateway/forward", "/pay/ali/pcPay");
        HttpServletResponse response = mock(HttpServletResponse.class);

        boolean proceed = interceptor.preHandle(request, response, new Object());

        assertFalse(proceed);
        verify(response).setStatus(404);
    }

    @Test
    void passesThroughNotifyUrlsWhenDisabled() throws Exception {
        PaySampleApiInterceptor interceptor = interceptor(false);
        for (String path : NOTIFY_PATHS) {
            HttpServletRequest request = request(path, path);
            HttpServletResponse response = mock(HttpServletResponse.class);

            boolean proceed = interceptor.preHandle(request, response, new Object());

            assertTrue(proceed, path);
            verify(response, never()).setStatus(404);
        }
    }

    @Test
    void passesThroughNotifyUrlsWithContextPathWhenDisabled() throws Exception {
        PaySampleApiInterceptor interceptor = interceptor(false);
        HttpServletRequest request = request("/api/pay/wx/notifyUrl", "/pay/wx/notifyUrl");
        HttpServletResponse response = mock(HttpServletResponse.class);

        boolean proceed = interceptor.preHandle(request, response, new Object());

        assertTrue(proceed);
        verify(response, never()).setStatus(404);
    }

    @Test
    void passesThroughSamplePayEndpointsWhenEnabled() throws Exception {
        PaySampleApiInterceptor interceptor = interceptor(true);
        for (String path : SAMPLE_PATHS) {
            HttpServletRequest request = request(path, path);
            HttpServletResponse response = mock(HttpServletResponse.class);

            boolean proceed = interceptor.preHandle(request, response, new Object());

            assertTrue(proceed, path);
            verify(response, never()).setStatus(404);
        }
    }

    @Test
    void passesThroughUnrelatedPayPathsWhenDisabled() throws Exception {
        PaySampleApiInterceptor interceptor = interceptor(false);
        HttpServletRequest request = request("/pay/order/page", "/pay/order/page");
        HttpServletResponse response = mock(HttpServletResponse.class);

        boolean proceed = interceptor.preHandle(request, response, new Object());

        assertTrue(proceed);
        verify(response, never()).setStatus(404);
    }

    private static PaySampleApiInterceptor interceptor(boolean sampleApiEnabled) {
        QlPayProperties properties = new QlPayProperties();
        properties.setSampleApiEnabled(sampleApiEnabled);
        return new PaySampleApiInterceptor(properties);
    }

    private static HttpServletRequest request(String requestUri, String servletPath) {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn(requestUri);
        when(request.getServletPath()).thenReturn(servletPath);
        return request;
    }
}
