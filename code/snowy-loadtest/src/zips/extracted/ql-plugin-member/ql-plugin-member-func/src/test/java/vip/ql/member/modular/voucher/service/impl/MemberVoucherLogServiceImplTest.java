package vip.ql.member.modular.voucher.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.member.modular.voucher.entity.MemberVoucherLog;
import vip.ql.member.modular.voucher.mapper.MemberVoucherLogMapper;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberVoucherLogServiceImplTest {

    @Mock
    MemberVoucherLogMapper mapper;

    MemberVoucherLogServiceImpl service;

    @BeforeEach
    void setUp() {
        service = spy(new MemberVoucherLogServiceImpl());
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
    }

    @Test
    void appendLogPersistsCidAndNegativeAmount() {
        doReturn(true).when(service).save(any(MemberVoucherLog.class));
        ArgumentCaptor<MemberVoucherLog> cap = ArgumentCaptor.forClass(MemberVoucherLog.class);

        service.appendLog(1L, "-1", 1001, "ORDER_PAY",
                new BigDecimal("-3.00"), new BigDecimal("1.00"),
                "下单抵扣", null, 1L, "NO1", null, null, null);

        verify(service).save(cap.capture());
        assertEquals(1001, cap.getValue().getCid());
        assertEquals(0, new BigDecimal("-3.00").compareTo(cap.getValue().getAmount()));
        assertEquals(0, new BigDecimal("1.00").compareTo(cap.getValue().getAfterVoucherBalance()));
        assertEquals("ORDER_PAY", cap.getValue().getScene());
        assertEquals(1L, cap.getValue().getUserId());
        assertEquals("-1", cap.getValue().getTenantId());
        assertEquals(1L, cap.getValue().getOrderId());
        assertEquals("NO1", cap.getValue().getOrderNo());
    }

    @Test
    void appendLogDefaultsNullCidToZero() {
        doReturn(true).when(service).save(any(MemberVoucherLog.class));
        ArgumentCaptor<MemberVoucherLog> cap = ArgumentCaptor.forClass(MemberVoucherLog.class);

        service.appendLog(1L, "-1", null, "ORDER_GRANT",
                new BigDecimal("5.00"), new BigDecimal("5.00"),
                "发放", null, 1L, "NO1", 1L, null, null);

        verify(service).save(cap.capture());
        assertEquals(0, cap.getValue().getCid());
    }

    @Test
    void existsGrantTrueWhenRowPresent() {
        when(mapper.selectCount(any(Wrapper.class))).thenReturn(1L);
        assertTrue(service.existsGrant(1L, 1L));
    }
}
