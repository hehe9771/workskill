/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.signin.api.SignInApi;
import vip.ql.signin.api.param.SignInPackageQueryParam;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinanceDashboardRedPacketRemainTest {

    @Mock
    private SignInApi signInApi;

    private FinanceDashboardServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new FinanceDashboardServiceImpl();
        ReflectionTestUtils.setField(service, "signInApi", signInApi);
    }

    @Test
    void sumActiveRedPacketRemainUsesTotalApi() {
        when(signInApi.sumReceivedTotal(any(SignInPackageQueryParam.class)))
                .thenReturn(new BigDecimal("12.30"));

        BigDecimal remain = ReflectionTestUtils.invokeMethod(service, "sumActiveRedPacketRemain");

        assertEquals(0, new BigDecimal("12.30").compareTo(remain));
        verify(signInApi, never()).sumReceivedByAccount(any());
    }

    @Test
    void sumActiveRedPacketRemainDegradesToZeroOnFailure() {
        when(signInApi.sumReceivedTotal(any(SignInPackageQueryParam.class)))
                .thenThrow(new RuntimeException("通讯失败"));

        BigDecimal remain = ReflectionTestUtils.invokeMethod(service, "sumActiveRedPacketRemain");

        assertEquals(0, BigDecimal.ZERO.compareTo(remain));
    }
}
