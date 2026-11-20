package vip.ql.member.modular.subsidy.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import vip.ql.member.modular.log.support.MemberLogArchiveSupport;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;
import vip.ql.member.modular.subsidy.mapper.MemberSubsidyLogMapper;
import vip.ql.member.modular.subsidy.param.MemberSubsidyLogPageParam;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberSubsidyLogClientQueryTest {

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
        when(archiveSupport.writeTables(eq("member_subsidy_log"), isNull(), isNull()))
                .thenReturn(List.of("member_subsidy_log_202610"));
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setParameter("current", "1");
        request.setParameter("size", "20");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void sumIncomeAmountReadsPositiveTotal() {
        when(mapper.sumAmountFromTable("member_subsidy_log_202610", 1L, "income"))
                .thenReturn(new BigDecimal("12.50"));
        assertEquals(0, new BigDecimal("12.50").compareTo(service.sumIncomeAmount(1L)));
    }

    @Test
    void sumExpenseAmountReturnsAbsoluteValue() {
        when(mapper.sumAmountFromTable("member_subsidy_log_202610", 1L, "expense"))
                .thenReturn(new BigDecimal("-8.00"));
        assertEquals(0, new BigDecimal("8.00").compareTo(service.sumExpenseAmount(1L)));
    }

    @Test
    void sumIncomeAmountDefaultsEmptyMapToZero() {
        when(mapper.sumAmountFromTable("member_subsidy_log_202610", 1L, "income")).thenReturn(null);
        assertEquals(0, BigDecimal.ZERO.compareTo(service.sumIncomeAmount(1L)));
    }

    @Test
    void clientPageReadsMonthTable() {
        MemberSubsidyLog row = new MemberSubsidyLog();
        row.setId(7L);
        row.setScene("LOTTERY_GRANT");
        row.setAmount(new BigDecimal("0.45"));
        when(mapper.countFromTable(eq("member_subsidy_log_202610"), eq(1L), isNull(), eq("income"),
                eq(true), isNull(), isNull())).thenReturn(1L);
        when(mapper.selectPageFromTable(eq("member_subsidy_log_202610"), eq(1L), isNull(), eq("income"),
                eq(true), isNull(), isNull(), eq(0L), eq(20L))).thenReturn(List.of(row));

        MemberSubsidyLogPageParam param = new MemberSubsidyLogPageParam();
        param.setFlowType("income");
        Page<MemberSubsidyLog> page = service.clientPage(1L, param);

        assertEquals(1, page.getTotal());
        assertEquals("LOTTERY_GRANT", page.getRecords().get(0).getScene());
    }

    @Test
    void adminPageKeepsFreezeRows() {
        MemberSubsidyLog row = new MemberSubsidyLog();
        row.setId(8L);
        row.setScene("ORDER_HOLD");
        row.setAmount(new BigDecimal("-3.00"));
        when(mapper.countFromTable(eq("member_subsidy_log_202610"), eq(1L), isNull(), isNull(),
                eq(false), isNull(), isNull())).thenReturn(1L);
        when(mapper.selectPageFromTable(eq("member_subsidy_log_202610"), eq(1L), isNull(), isNull(),
                eq(false), isNull(), isNull(), eq(0L), eq(20L))).thenReturn(List.of(row));

        MemberSubsidyLogPageParam param = new MemberSubsidyLogPageParam();
        param.setUserId(1L);
        Page<MemberSubsidyLog> page = service.page(param);

        assertEquals(1, page.getTotal());
        assertEquals("ORDER_HOLD", page.getRecords().get(0).getScene());
    }
}
