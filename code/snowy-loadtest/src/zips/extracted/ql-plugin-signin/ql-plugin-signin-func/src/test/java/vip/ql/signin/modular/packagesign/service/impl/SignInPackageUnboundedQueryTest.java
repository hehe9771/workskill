package vip.ql.signin.modular.packagesign.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.signin.api.param.SignInPackageQueryParam;
import vip.ql.signin.api.result.SignInPoolAggResult;
import vip.ql.signin.api.result.SignInReceivedAccountStat;
import vip.ql.signin.modular.packagesign.mapper.MemberFirstOrderSignMapper;
import vip.ql.signin.modular.packagesign.service.MemberFirstOrderSignService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SignInPackageUnboundedQueryTest {

    private SignInPackageServiceImpl service;
    private MemberFirstOrderSignService signService;

    @BeforeEach
    void setUp() {
        service = new SignInPackageServiceImpl();
        signService = mock(MemberFirstOrderSignService.class);
        ReflectionTestUtils.setField(service, "firstOrderSignService", signService);
    }

    @Test
    void listPackagesWithoutUserOrOrderDoesNotScanTable() {
        assertThrows(CommonException.class, () -> service.listPackages(new SignInPackageQueryParam()));
        assertThrows(CommonException.class, () -> service.listPackages(null));
        verify(signService, never()).list(any(Wrapper.class));
    }

    @Test
    void poolAggregateSumsInDatabase() {
        when(signService.getMap(any())).thenReturn(Map.of(
                "poolTotal", new BigDecimal("10.00"),
                "drawn", new BigDecimal("3.00"),
                "totalTimes", 8L,
                "drawnTimes", 2L));

        SignInPoolAggResult result = service.poolAggregate();

        verify(signService, never()).list();
        verify(signService, never()).list(any(Wrapper.class));
        assertEquals(new BigDecimal("10.00"), result.getPoolTotal());
        assertEquals(new BigDecimal("3.00"), result.getDrawn());
        assertEquals(8L, result.getTotalTimes());
        assertEquals(2L, result.getDrawnTimes());
    }

    @Test
    void receivedAccountSummaryDoesNotLoadRows() {
        MemberFirstOrderSignMapper mapper = mock(MemberFirstOrderSignMapper.class);
        SignInReceivedAccountStat stat = new SignInReceivedAccountStat();
        stat.setAccount("BALANCE");
        stat.setAmount(new BigDecimal("4.00"));
        stat.setUserCount(2L);
        when(mapper.sumReceivedByAccount(any())).thenReturn(List.of(stat));
        ReflectionTestUtils.setField(service, "memberFirstOrderSignMapper", mapper);

        List<SignInReceivedAccountStat> rows = service.sumReceivedByAccount(null);

        verify(signService, never()).list();
        verify(signService, never()).list(any(Wrapper.class));
        assertEquals(1, rows.size());
        assertEquals(new BigDecimal("4.00"), rows.get(0).getAmount());
    }

    @Test
    void receivedTotalUsesSingleSumWithoutLoadingRows() {
        MemberFirstOrderSignMapper mapper = mock(MemberFirstOrderSignMapper.class);
        when(mapper.sumReceivedTotal(any())).thenReturn(new BigDecimal("9.50"));
        ReflectionTestUtils.setField(service, "memberFirstOrderSignMapper", mapper);

        BigDecimal total = service.sumReceivedTotal(null);

        verify(signService, never()).list();
        verify(signService, never()).list(any(Wrapper.class));
        verify(mapper, never()).sumReceivedByAccount(any());
        assertEquals(0, new BigDecimal("9.50").compareTo(total));
    }
}
