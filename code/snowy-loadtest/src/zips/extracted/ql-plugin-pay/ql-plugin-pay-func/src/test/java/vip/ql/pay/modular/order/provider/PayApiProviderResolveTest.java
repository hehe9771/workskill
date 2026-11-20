package vip.ql.pay.modular.order.provider;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.pay.api.pojo.PayResolveParam;
import vip.ql.pay.api.pojo.PayResolveResult;
import vip.ql.pay.modular.channel.dto.PayRouteResult;
import vip.ql.pay.modular.channel.entity.PayMerchant;
import vip.ql.pay.modular.channel.service.PayChannelRoutingService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PayApiProviderResolveTest {

    @Test
    void resolvesPlatformAndMapsRouteResult() {
        PayChannelRoutingService routingService = mock(PayChannelRoutingService.class);
        PayApiProvider provider = new PayApiProvider();
        ReflectionTestUtils.setField(provider, "routingService", routingService);

        PayMerchant merchant = new PayMerchant();
        merchant.setId(1001L);
        merchant.setMchId("mch-1001");
        PayRouteResult route = PayRouteResult.builder()
                .ruleId(2001L)
                .payPlatform("LESHUA_WX")
                .merchant(merchant)
                .pluginCode("LESHUA")
                .feeRate(new BigDecimal("0.38"))
                .build();
        when(routingService.routeForMethod("WECHAT", "H5", new BigDecimal("12.34"), null, "NEW", "EXPERIENCE"))
                .thenReturn(route);

        PayResolveParam param = new PayResolveParam();
        param.setPayMethod("WECHAT");
        param.setPayScene("H5");
        param.setOrderAmount("12.34");
        param.setUserCohort("NEW");
        param.setOrderKind("EXPERIENCE");

        PayResolveResult result = provider.resolvePayPlatform(param);

        assertEquals("LESHUA_WX", result.getPayPlatform());
        assertEquals("LESHUA", result.getPluginCode());
        assertEquals(2001L, result.getRouteRuleId());
        assertEquals(1001L, result.getPayMerchantId());
        assertEquals("mch-1001", result.getMchId());
        assertEquals(new BigDecimal("0.38"), result.getFeeRate());
        verify(routingService).routeForMethod("WECHAT", "H5", new BigDecimal("12.34"), null, "NEW", "EXPERIENCE");
    }
}
