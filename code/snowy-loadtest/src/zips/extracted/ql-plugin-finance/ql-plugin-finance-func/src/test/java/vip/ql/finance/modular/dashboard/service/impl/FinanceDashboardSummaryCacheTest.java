/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.degrade.QlDegradeProperties;
import vip.ql.finance.modular.dashboard.result.FinanceDashboardSummaryResult;
import vip.ql.finance.modular.dashboard.support.FinanceDashboardSnapshotSupport;
import vip.ql.finance.modular.stats.service.FinanceStatsService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinanceDashboardSummaryCacheTest {

    @Mock
    private FinanceDashboardSnapshotSupport snapshotSupport;
    @Mock
    private FinanceStatsService financeStatsService;
    @Mock
    private QlDegradeProperties degradeProperties;

    private FinanceDashboardServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new FinanceDashboardServiceImpl();
        ReflectionTestUtils.setField(service, "financeDashboardSnapshotSupport", snapshotSupport);
        ReflectionTestUtils.setField(service, "financeStatsService", financeStatsService);
        ReflectionTestUtils.setField(service, "degradeProperties", degradeProperties);
    }

    @Test
    void summaryPrefersRedisOrStaleWithoutLive() {
        when(degradeProperties.isDashboardPreferSnapshot()).thenReturn(true);
        FinanceDashboardSummaryResult cached = new FinanceDashboardSummaryResult();
        cached.setTotalFund(new BigDecimal("100"));
        when(snapshotSupport.readSummaryCacheOrStale()).thenReturn(cached);

        FinanceDashboardSummaryResult result = service.summary();

        assertSame(cached, result);
        verify(financeStatsService, never()).getFreshPayload(anyString());
        verify(snapshotSupport, never()).writeSummarySnapshot(any());
    }

    @Test
    void summaryLiveSuccessWritesRedisWhenCacheMiss() {
        when(degradeProperties.isDashboardPreferSnapshot()).thenReturn(true);
        when(snapshotSupport.readSummaryCacheOrStale()).thenReturn(null);
        FinanceDashboardSummaryResult live = new FinanceDashboardSummaryResult();
        live.setTotalFund(new BigDecimal("88"));
        when(financeStatsService.getFreshPayload("DASHBOARD_SUMMARY")).thenReturn(null);
        // bypass real summaryLive by stubbing fresh payload miss then using spy would be heavy;
        // instead put a ready payload into getFresh after first miss via cachedResult path:
        // cachedResult calls getFreshPayload then loader — we cannot easily stub private summaryLive.
        // Use JSON cache hit on second layer: getFresh returns null, so we need a subclass.
        FinanceDashboardServiceImpl stub = new FinanceDashboardServiceImpl() {
            @Override
            public FinanceDashboardSummaryResult summaryLive() {
                return live;
            }
        };
        ReflectionTestUtils.setField(stub, "financeDashboardSnapshotSupport", snapshotSupport);
        ReflectionTestUtils.setField(stub, "financeStatsService", financeStatsService);
        ReflectionTestUtils.setField(stub, "degradeProperties", degradeProperties);

        FinanceDashboardSummaryResult result = stub.summary();

        assertEquals(0, new BigDecimal("88").compareTo(result.getTotalFund()));
        verify(snapshotSupport).writeSummarySnapshot(live);
        verify(financeStatsService).savePayload(eq("DASHBOARD_SUMMARY"), anyString(), anyLong(), anyString());
    }
}
