package vip.ql.member.modular.visit.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import vip.ql.common.tdengine.TdengineLogClient;
import vip.ql.common.tdengine.TdengineOutboxService;
import vip.ql.common.tdengine.TdengineProperties;
import vip.ql.member.modular.visit.param.MemberVisitParam;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class MemberVisitServiceTest {

    @Test
    void loginFootprintUsesMemberChild() {
        TdengineOutboxService outbox = mock(TdengineOutboxService.class);
        MemberVisitService service = service(outbox);
        MemberVisitParam param = new MemberVisitParam();
        param.setVisitKind("FOOTPRINT");
        param.setTargetId(88L);
        param.setContent("商品");

        service.record(7L, param);

        org.mockito.ArgumentCaptor<String> sql = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(outbox).enqueue(eq("user_visit_log"), eq("vs_10021_7"), eq("client_visit"), anyLong(), sql.capture());
        assertTrue(sql.getValue().contains("vs_10021_7"));
        assertTrue(sql.getValue().contains("'FOOTPRINT'"));
    }

    @Test
    void anonymousKeyIsAcceptedOncePerMinute() {
        TdengineOutboxService outbox = mock(TdengineOutboxService.class);
        MemberVisitService service = service(outbox);
        MemberVisitParam param = new MemberVisitParam();
        param.setVisitKind("VISIT");
        param.setTargetId(0L);
        param.setAnonymousKey("anon-1");
        param.setContent("/pages/home/index");

        service.record(0L, param);
        service.record(0L, param);

        verify(outbox, times(1)).enqueue(eq("user_visit_log"), eq("vs_10021_0"), eq("client_visit"), anyLong(),
                org.mockito.ArgumentMatchers.anyString());
        assertFalse(service.allowAnonymous("anon-1|VISIT|0", System.currentTimeMillis()));
    }

    private static MemberVisitService service(TdengineOutboxService outbox) {
        TdengineProperties properties = new TdengineProperties();
        properties.setAppId(10021);
        ObjectProvider<TdengineLogClient> clients = new ObjectProvider<>() {
            @Override
            public TdengineLogClient getObject() {
                return null;
            }

            @Override
            public TdengineLogClient getObject(Object... args) {
                return null;
            }

            @Override
            public TdengineLogClient getIfAvailable() {
                return null;
            }

            @Override
            public TdengineLogClient getIfUnique() {
                return null;
            }
        };
        return new MemberVisitService(outbox, properties, clients);
    }
}
