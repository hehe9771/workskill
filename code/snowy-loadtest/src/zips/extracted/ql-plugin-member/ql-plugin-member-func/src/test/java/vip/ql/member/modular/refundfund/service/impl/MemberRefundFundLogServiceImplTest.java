package vip.ql.member.modular.refundfund.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.member.modular.log.support.MemberLogArchiveSupport;
import vip.ql.member.modular.refundfund.entity.MemberRefundFundLog;
import vip.ql.member.modular.refundfund.mapper.MemberRefundFundLogMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberRefundFundLogServiceImplTest {

    @Mock
    MemberRefundFundLogMapper mapper;

    @Mock
    MemberLogArchiveSupport archiveSupport;

    MemberRefundFundLogServiceImpl service;

    @BeforeEach
    void setUp() {
        service = spy(new MemberRefundFundLogServiceImpl());
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "memberLogArchiveSupport", archiveSupport);
    }

    @Test
    void existsReturnsFalseWhenSceneOrBizIdBlank() {
        assertFalse(service.exists(null, "biz-1"));
        assertFalse(service.exists("", "biz-1"));
        assertFalse(service.exists("AFTER_SALE", null));
        assertFalse(service.exists("AFTER_SALE", ""));
        assertFalse(service.exists("  ", "biz-1"));
        verify(mapper, never()).selectCount(any());
    }

    @Test
    void existsTrueWhenRowPresent() {
        when(mapper.selectCount(any(Wrapper.class))).thenReturn(1L);
        assertTrue(service.exists("AFTER_SALE", "refund-1"));
    }

    @Test
    void appendLogPersistsCidAndBizId() {
        doReturn(true).when(service).save(any(MemberRefundFundLog.class));
        ArgumentCaptor<MemberRefundFundLog> cap = ArgumentCaptor.forClass(MemberRefundFundLog.class);

        service.appendLog(1L, "-1", 1001, "AFTER_SALE",
                new BigDecimal("3.00"), new BigDecimal("13.00"),
                "售后退款", null, 1L, "NO1", "refund-1", null);

        verify(service).save(cap.capture());
        assertEquals(1001, cap.getValue().getCid());
        assertEquals(0, new BigDecimal("3.00").compareTo(cap.getValue().getAmount()));
        assertEquals(0, new BigDecimal("13.00").compareTo(cap.getValue().getAfterRefundCredit()));
        assertEquals("AFTER_SALE", cap.getValue().getScene());
        assertEquals(1L, cap.getValue().getUserId());
        assertEquals("refund-1", cap.getValue().getBizId());
    }

    @Test
    void appendLogDefaultsNullCidToZero() {
        doReturn(true).when(service).save(any(MemberRefundFundLog.class));
        ArgumentCaptor<MemberRefundFundLog> cap = ArgumentCaptor.forClass(MemberRefundFundLog.class);

        service.appendLog(1L, "-1", null, "CONVERT_OUT",
                new BigDecimal("-5.00"), new BigDecimal("1.00"),
                "转余额", null, null, null, "req-1", null);

        verify(service).save(cap.capture());
        assertEquals(0, cap.getValue().getCid());
    }

    @Test
    void countForRechargeSkipsMissingMonthTable() {
        when(archiveSupport.writeTables(eq("member_refund_fund_log"), isNull(), isNull()))
                .thenReturn(List.of("member_refund_fund_log_202610", "member_refund_fund_log"));
        when(mapper.countForRecharge(eq("member_refund_fund_log_202610"), eq(List.of(7L)), eq("SO1")))
                .thenThrow(new RuntimeException("Table 'member_refund_fund_log_202610' doesn't exist"));
        when(mapper.countForRecharge(eq("member_refund_fund_log"), eq(List.of(7L)), eq("SO1")))
                .thenReturn(2L);

        assertEquals(2L, service.countForRecharge(List.of(7L), " SO1 "));
    }

    @Test
    void listLatestForRechargeKeepsIncreaseAndDecrease() {
        when(archiveSupport.writeTables(eq("member_refund_fund_log"), isNull(), isNull()))
                .thenReturn(List.of("member_refund_fund_log_202610"));
        MemberRefundFundLog decrease = new MemberRefundFundLog();
        decrease.setAmount(new BigDecimal("-3.00"));
        MemberRefundFundLog increase = new MemberRefundFundLog();
        increase.setAmount(new BigDecimal("8.00"));
        when(mapper.selectLatestForRecharge(eq("member_refund_fund_log_202610"), isNull(), isNull(), eq(10)))
                .thenReturn(List.of(decrease, increase));

        List<MemberRefundFundLog> rows = service.listLatestForRecharge(null, "  ", 10);

        assertEquals(2, rows.size());
        assertEquals(0, new BigDecimal("-3.00").compareTo(rows.get(0).getAmount()));
        assertEquals(0, new BigDecimal("8.00").compareTo(rows.get(1).getAmount()));
    }

    @Test
    void rechargeQuerySkipsWhenNoUserMatched() {
        assertEquals(0L, service.countForRecharge(List.of(), null));
        assertTrue(service.listLatestForRecharge(List.of(), null, 10).isEmpty());
        verifyNoInteractions(mapper);
    }
}
