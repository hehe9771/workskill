package vip.ql.member.modular.subsidy.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.member.modular.log.support.MemberLogArchiveSupport;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;
import vip.ql.member.modular.subsidy.mapper.MemberSubsidyLogMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberSubsidyLogRechargeQueryTest {

    @Mock
    MemberSubsidyLogMapper mapper;

    @Mock
    MemberLogArchiveSupport archiveSupport;

    MemberSubsidyLogServiceImpl service;

    @BeforeEach
    void setUp() {
        service = spy(new MemberSubsidyLogServiceImpl());
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "memberLogArchiveSupport", archiveSupport);
    }

    @Test
    void countForRechargeSkipsMissingMonthTable() {
        when(archiveSupport.writeTables(eq("member_subsidy_log"), isNull(), isNull()))
                .thenReturn(List.of("member_subsidy_log_202610", "member_subsidy_log"));
        when(mapper.countForRecharge(eq("member_subsidy_log_202610"), eq(List.of(7L)), eq("SO1")))
                .thenThrow(new RuntimeException("Table 'member_subsidy_log_202610' doesn't exist"));
        when(mapper.countForRecharge(eq("member_subsidy_log"), eq(List.of(7L)), eq("SO1")))
                .thenReturn(2L);

        assertEquals(2L, service.countForRecharge(List.of(7L), " SO1 "));
    }

    @Test
    void listLatestForRechargeKeepsIncreaseAndDecrease() {
        when(archiveSupport.writeTables(eq("member_subsidy_log"), isNull(), isNull()))
                .thenReturn(List.of("member_subsidy_log_202610"));
        MemberSubsidyLog decrease = new MemberSubsidyLog();
        decrease.setAmount(new BigDecimal("-3.00"));
        MemberSubsidyLog increase = new MemberSubsidyLog();
        increase.setAmount(new BigDecimal("8.00"));
        when(mapper.selectLatestForRecharge(eq("member_subsidy_log_202610"), isNull(), isNull(), eq(10)))
                .thenReturn(List.of(decrease, increase));

        List<MemberSubsidyLog> rows = service.listLatestForRecharge(null, "  ", 10);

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
