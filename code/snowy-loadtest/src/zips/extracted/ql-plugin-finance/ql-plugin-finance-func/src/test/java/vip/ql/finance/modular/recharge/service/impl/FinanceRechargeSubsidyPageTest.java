package vip.ql.finance.modular.recharge.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import vip.ql.finance.modular.recharge.entity.FinanceRechargeOrder;
import vip.ql.finance.modular.recharge.mapper.FinanceRechargeOrderMapper;
import vip.ql.finance.modular.recharge.param.FinanceRechargeOrderPageParam;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.MemberRefundFundQueryApi;
import vip.ql.member.api.MemberSubsidyQueryApi;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FinanceRechargeSubsidyPageTest {

    private FinanceRechargeOrderMapper rechargeMapper;
    private MemberRefundFundQueryApi refundFundQueryApi;
    private MemberSubsidyQueryApi subsidyQueryApi;
    private FinanceRechargeOrderServiceImpl service;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                FinanceRechargeOrder.class);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setParameter("current", "1");
        request.setParameter("size", "20");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        rechargeMapper = mock(FinanceRechargeOrderMapper.class);
        refundFundQueryApi = mock(MemberRefundFundQueryApi.class);
        subsidyQueryApi = mock(MemberSubsidyQueryApi.class);
        service = new FinanceRechargeOrderServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", rechargeMapper);
        ReflectionTestUtils.setField(service, "memberRefundFundQueryApi", refundFundQueryApi);
        ReflectionTestUtils.setField(service, "memberSubsidyQueryApi", subsidyQueryApi);
        ReflectionTestUtils.setField(service, "memberProfileApi", mock(MemberProfileApi.class));
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void pageMergesSubsidyAdjustWithRechargeOrders() {
        FinanceRechargeOrder balance = new FinanceRechargeOrder();
        balance.setId(2L);
        balance.setUserId(8L);
        balance.setAmount(new BigDecimal("10.00"));
        balance.setAssetType("BALANCE");
        balance.setCreateTime(new Date(2_000L));
        when(rechargeMapper.selectCount(any())).thenReturn(1L);
        when(rechargeMapper.selectList(any())).thenReturn(List.of(balance));
        when(refundFundQueryApi.countForRecharge(isNull(), isNull())).thenReturn(0L);

        MemberSubsidyLog increase = subsidyLog(5L, 7L, "6.00", "9.00", "补贴代充", "管理员调整", "WECHAT", 4_000L);
        MemberSubsidyLog decrease = subsidyLog(1L, 7L, "-1.50", "7.50", null, "管理员调整", null, 1_000L);
        when(subsidyQueryApi.countForRecharge(isNull(), isNull())).thenReturn(2L);
        when(subsidyQueryApi.listLatestForRecharge(isNull(), isNull(), eq(20)))
                .thenReturn(List.of(increase, decrease));

        Page<FinanceRechargeOrder> page = service.page(new FinanceRechargeOrderPageParam());

        assertEquals(3L, page.getTotal());
        assertEquals(List.of(5L, 2L, 1L), page.getRecords().stream().map(FinanceRechargeOrder::getId).toList());
        FinanceRechargeOrder increaseRow = page.getRecords().get(0);
        assertEquals("SUBSIDY", increaseRow.getAssetType());
        assertEquals("INCREASE", increaseRow.getDirection());
        assertEquals(0, new BigDecimal("6.00").compareTo(increaseRow.getAmount()));
        assertEquals(0, new BigDecimal("9.00").compareTo(increaseRow.getBalanceAfter()));
        assertEquals("补贴代充", increaseRow.getRemark());
        assertEquals("WECHAT", increaseRow.getPayMethod());
        assertEquals("20", increaseRow.getPayStatus());
        FinanceRechargeOrder decreaseRow = page.getRecords().get(2);
        assertEquals("SUBSIDY", decreaseRow.getAssetType());
        assertEquals("DECREASE", decreaseRow.getDirection());
        assertEquals("管理员调整", decreaseRow.getRemark());
    }

    @Test
    void subsidyAssetFilterListsOnlySubsidyLogs() {
        MemberSubsidyLog increase = subsidyLog(9L, 7L, "1.50", "4.00", "代充", "管理员调整", "CASH", 5_000L);
        when(subsidyQueryApi.countForRecharge(isNull(), isNull())).thenReturn(1L);
        when(subsidyQueryApi.listLatestForRecharge(isNull(), isNull(), eq(20)))
                .thenReturn(List.of(increase));
        FinanceRechargeOrderPageParam param = new FinanceRechargeOrderPageParam();
        param.setAssetType("SUBSIDY");

        Page<FinanceRechargeOrder> page = service.page(param);

        assertEquals(1L, page.getTotal());
        assertEquals("SUBSIDY", page.getRecords().get(0).getAssetType());
        assertEquals("代充", page.getRecords().get(0).getRemark());
        verify(rechargeMapper, never()).selectCount(any());
        verify(rechargeMapper, never()).selectList(any());
        verify(refundFundQueryApi, never()).countForRecharge(any(), any());
    }

    @Test
    void balanceFilterDoesNotQuerySubsidyLogs() {
        when(rechargeMapper.selectPage(any(), any())).thenAnswer(invocation -> {
            Page<FinanceRechargeOrder> page = invocation.getArgument(0);
            page.setRecords(List.of());
            page.setTotal(0);
            return page;
        });
        FinanceRechargeOrderPageParam param = new FinanceRechargeOrderPageParam();
        param.setAssetType("BALANCE");

        service.page(param);

        verify(subsidyQueryApi, never()).countForRecharge(any(), any());
        verify(refundFundQueryApi, never()).countForRecharge(any(), any());
    }

    @Test
    void decreaseUsesDescriptionWhenRemarkBlank() {
        MemberSubsidyLog log = subsidyLog(4L, 7L, "-1.00", "2.00", null, "管理员调整", null, 9L);
        FinanceRechargeOrder row = FinanceRechargeOrderServiceImpl.toSubsidyRow(log);
        assertEquals("DECREASE", row.getDirection());
        assertEquals("管理员调整", row.getRemark());
        assertEquals("SUBSIDY", row.getAssetType());
        assertNull(FinanceRechargeOrderServiceImpl.toSubsidyRow(null));
    }

    private static MemberSubsidyLog subsidyLog(Long id, Long userId, String amount, String after, String remark,
                                                String description, String payMethod, long time) {
        MemberSubsidyLog log = new MemberSubsidyLog();
        log.setId(id);
        log.setUserId(userId);
        log.setAmount(new BigDecimal(amount));
        log.setAfterSubsidyBalance(new BigDecimal(after));
        log.setRemark(remark);
        log.setDescription(description);
        log.setPayMethod(payMethod);
        log.setCreateTime(new Date(time));
        return log;
    }
}
