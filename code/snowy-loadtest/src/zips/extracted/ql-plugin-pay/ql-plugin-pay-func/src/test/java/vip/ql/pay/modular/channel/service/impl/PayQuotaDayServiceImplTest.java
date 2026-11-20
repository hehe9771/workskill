/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.service.impl;

import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.pay.modular.channel.entity.PayQuotaDay;
import vip.ql.pay.modular.channel.mapper.PayQuotaDayMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PayQuotaDayServiceImplTest {

    private PayQuotaDayMapper mapper;
    private PayQuotaDayServiceImpl service;

    @BeforeEach
    void setUp() {
        mapper = mock(PayQuotaDayMapper.class);
        service = new PayQuotaDayServiceImpl();
        ReflectionTestUtils.setField(service, "payQuotaDayMapper", mapper);
    }

    @Test
    void unlimitedQuotaAlwaysHasRoom() {
        assertTrue(service.hasRoom("-1", "RULE", 1L, null, new BigDecimal("100")));
        assertTrue(service.hasRoom("-1", "RULE", 1L, BigDecimal.ZERO, new BigDecimal("100")));
        verify(mapper, never()).selectOne(any());
    }

    @Test
    void hasRoomUsesReservedAndConfirmedAmounts() {
        PayQuotaDay row = row("80", "10");
        when(mapper.selectOne(any())).thenReturn(row);

        assertFalse(service.hasRoom("-1", "RULE", 1L,
                new BigDecimal("100"), new BigDecimal("15")));
    }

    @Test
    void tryReserveFailsWhenUsedPlusAmountExceedsQuota() {
        PayQuotaDay row = row("80", "10");
        when(mapper.selectOne(any())).thenReturn(row);
        when(mapper.update(any(), any())).thenReturn(0);

        assertFalse(service.tryReserve("-1", "RULE", 1L,
                new BigDecimal("100"), new BigDecimal("15")));
    }

    @Test
    void tryReserveAtomicallyUpdatesExistingLedger() {
        when(mapper.selectOne(any())).thenReturn(row("20", "10"));
        when(mapper.update(any(), any())).thenReturn(1);

        assertTrue(service.tryReserve("-1", "RULE", 1L,
                new BigDecimal("100"), new BigDecimal("15")));

        UpdateWrapper<PayQuotaDay> wrapper = capturedUpdate();
        assertTrue(wrapper.getSqlSet().contains("RESERVED_AMOUNT = COALESCE(RESERVED_AMOUNT, 0) +"));
        assertTrue(wrapper.getSqlSegment().contains("RESERVED_AMOUNT"));
        assertTrue(wrapper.getSqlSegment().contains("CONFIRMED_AMOUNT"));
    }

    @Test
    void tryReserveCreatesTodayLedgerWhenMissing() {
        when(mapper.selectOne(any())).thenReturn(null);
        when(mapper.insert(any())).thenReturn(1);

        assertTrue(service.tryReserve(null, "MERCHANT", 2L,
                new BigDecimal("100"), new BigDecimal("15")));

        ArgumentCaptor<PayQuotaDay> captor = ArgumentCaptor.forClass(PayQuotaDay.class);
        verify(mapper).insert(captor.capture());
        PayQuotaDay inserted = captor.getValue();
        assertEquals("-1", inserted.getTenantId());
        assertEquals(LocalDate.now(ZoneId.of("Asia/Shanghai")), inserted.getStatDate());
        assertEquals("MERCHANT", inserted.getScopeType());
        assertEquals(2L, inserted.getScopeId());
        assertEquals(0, new BigDecimal("15").compareTo(inserted.getReservedAmount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(inserted.getConfirmedAmount()));
        assertNotNull(inserted.getId());
    }

    @Test
    void missingLedgerCannotReserveMoreThanQuota() {
        when(mapper.selectOne(any())).thenReturn(null);

        assertFalse(service.tryReserve("-1", "RULE", 1L,
                new BigDecimal("10"), new BigDecimal("15")));

        verify(mapper, never()).insert(any());
    }

    @Test
    void confirmMovesReservedToConfirmed() {
        when(mapper.selectOne(any())).thenReturn(row("10", "0"));
        when(mapper.update(any(), any())).thenReturn(1);

        service.confirm("-1", "MERCHANT", 2L, new BigDecimal("10"));

        verify(mapper).update(isNull(), any());
        UpdateWrapper<PayQuotaDay> wrapper = capturedUpdate();
        assertTrue(wrapper.getSqlSet().contains("GREATEST(COALESCE(RESERVED_AMOUNT, 0) -"));
        assertTrue(wrapper.getSqlSet().contains("CONFIRMED_AMOUNT = COALESCE(CONFIRMED_AMOUNT, 0) +"));
    }

    @Test
    void releaseNeverMakesReservedAmountNegative() {
        when(mapper.selectOne(any())).thenReturn(row("5", "0"));
        when(mapper.update(any(), any())).thenReturn(1);

        service.release("-1", "RULE", 1L, new BigDecimal("10"));

        UpdateWrapper<PayQuotaDay> wrapper = capturedUpdate();
        assertTrue(wrapper.getSqlSet().contains("GREATEST(COALESCE(RESERVED_AMOUNT, 0) -"));
    }

    @Test
    void confirmAndReleaseHonorNonTodayStatDate() {
        LocalDate yesterday = LocalDate.now(ZoneId.of("Asia/Shanghai")).minusDays(1);
        when(mapper.selectOne(any())).thenReturn(row("10", "0"));
        when(mapper.update(any(), any())).thenReturn(1);

        service.confirm("-1", "RULE", 1L, new BigDecimal("10"), yesterday);

        assertUsesStatDate(capturedSelect(), yesterday);
        UpdateWrapper<PayQuotaDay> confirmWrapper = capturedUpdate();
        assertUsesStatDate(confirmWrapper, yesterday);
        assertTrue(confirmWrapper.getSqlSet().contains("CONFIRMED_AMOUNT = COALESCE(CONFIRMED_AMOUNT, 0) +"));

        reset(mapper);
        when(mapper.selectOne(any())).thenReturn(row("10", "0"));
        when(mapper.update(any(), any())).thenReturn(1);

        service.release("-1", "RULE", 1L, new BigDecimal("10"), yesterday);

        assertUsesStatDate(capturedSelect(), yesterday);
        UpdateWrapper<PayQuotaDay> releaseWrapper = capturedUpdate();
        assertUsesStatDate(releaseWrapper, yesterday);
        assertTrue(releaseWrapper.getSqlSet().contains("GREATEST(COALESCE(RESERVED_AMOUNT, 0) -"));
    }

    @SuppressWarnings("unchecked")
    private Wrapper<PayQuotaDay> capturedSelect() {
        ArgumentCaptor<Wrapper<PayQuotaDay>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectOne(captor.capture());
        return captor.getValue();
    }

    private static void assertUsesStatDate(Wrapper<?> wrapper, LocalDate expected) {
        AbstractWrapper<?, ?, ?> abstractWrapper = (AbstractWrapper<?, ?, ?>) wrapper;
        abstractWrapper.getSqlSegment();
        assertTrue(containsStatDate(abstractWrapper, expected),
                () -> "sql=" + abstractWrapper.getSqlSegment()
                        + " params=" + abstractWrapper.getParamNameValuePairs());
    }

    private static boolean containsStatDate(AbstractWrapper<?, ?, ?> wrapper, LocalDate expected) {
        if (wrapper.getParamNameValuePairs().containsValue(expected)) {
            return true;
        }
        for (Object value : wrapper.getParamNameValuePairs().values()) {
            if (value != null && String.valueOf(value).contains(expected.toString())) {
                return true;
            }
        }
        return String.valueOf(wrapper.getSqlSegment()).contains(expected.toString());
    }

    @SuppressWarnings("unchecked")
    private UpdateWrapper<PayQuotaDay> capturedUpdate() {
        ArgumentCaptor<Wrapper<PayQuotaDay>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).update(isNull(), captor.capture());
        return (UpdateWrapper<PayQuotaDay>) captor.getValue();
    }

    private static PayQuotaDay row(String reserved, String confirmed) {
        PayQuotaDay row = new PayQuotaDay();
        row.setReservedAmount(new BigDecimal(reserved));
        row.setConfirmedAmount(new BigDecimal(confirmed));
        return row;
    }
}
