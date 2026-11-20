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
import vip.ql.member.modular.refundfund.entity.MemberRefundFundLog;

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

class FinanceRechargeRefundPageTest {

    private FinanceRechargeOrderMapper rechargeMapper;
    private MemberRefundFundQueryApi refundFundQueryApi;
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
        service = new FinanceRechargeOrderServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", rechargeMapper);
        ReflectionTestUtils.setField(service, "memberRefundFundQueryApi", refundFundQueryApi);
        ReflectionTestUtils.setField(service, "memberProfileApi", mock(MemberProfileApi.class));
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void pageMergesRefundIncreaseAndDecreaseWithRechargeOrders() {
        FinanceRechargeOrder balance = new FinanceRechargeOrder();
        balance.setId(2L);
        balance.setUserId(8L);
        balance.setAmount(new BigDecimal("10.00"));
        balance.setAssetType("BALANCE");
        balance.setCreateTime(new Date(2_000L));
        when(rechargeMapper.selectCount(any())).thenReturn(1L);
        when(rechargeMapper.selectList(any())).thenReturn(List.of(balance));

        MemberRefundFundLog decrease = refundLog(3L, 7L, "-3.00", "7.00", null, "转余额", 3_000L);
        MemberRefundFundLog increase = refundLog(1L, 7L, "8.00", "8.00", "售后退款", "售后退款", 1_000L);
        when(refundFundQueryApi.countForRecharge(isNull(), isNull())).thenReturn(2L);
        when(refundFundQueryApi.listLatestForRecharge(isNull(), isNull(), eq(20)))
                .thenReturn(List.of(decrease, increase));

        Page<FinanceRechargeOrder> page = service.page(new FinanceRechargeOrderPageParam());

        assertEquals(3L, page.getTotal());
        assertEquals(List.of(3L, 2L, 1L), page.getRecords().stream().map(FinanceRechargeOrder::getId).toList());
        FinanceRechargeOrder decreaseRow = page.getRecords().get(0);
        assertEquals("REFUND_CREDIT", decreaseRow.getAssetType());
        assertEquals("DECREASE", decreaseRow.getDirection());
        assertEquals(0, new BigDecimal("3.00").compareTo(decreaseRow.getAmount()));
        assertEquals(0, new BigDecimal("7.00").compareTo(decreaseRow.getBalanceAfter()));
        assertEquals("转余额", decreaseRow.getRemark());
        assertEquals("20", decreaseRow.getPayStatus());
        FinanceRechargeOrder increaseRow = page.getRecords().get(2);
        assertEquals("INCREASE", increaseRow.getDirection());
        assertEquals("REFUND_CREDIT", increaseRow.getAssetType());
        assertEquals(0, new BigDecimal("8.00").compareTo(increaseRow.getAmount()));
        assertEquals("售后退款", increaseRow.getRemark());
    }

    @Test
    void refundAssetFilterListsOnlyRefundLogs() {
        MemberRefundFundLog increase = refundLog(9L, 7L, "1.50", "4.00", "代充", "管理员调整", 5_000L);
        when(refundFundQueryApi.countForRecharge(isNull(), isNull())).thenReturn(1L);
        when(refundFundQueryApi.listLatestForRecharge(isNull(), isNull(), eq(20)))
                .thenReturn(List.of(increase));
        FinanceRechargeOrderPageParam param = new FinanceRechargeOrderPageParam();
        param.setAssetType("REFUND_CREDIT");

        Page<FinanceRechargeOrder> page = service.page(param);

        assertEquals(1L, page.getTotal());
        assertEquals("INCREASE", page.getRecords().get(0).getDirection());
        assertEquals("代充", page.getRecords().get(0).getRemark());
        verify(rechargeMapper, never()).selectCount(any());
        verify(rechargeMapper, never()).selectList(any());
    }

    @Test
    @SuppressWarnings("unchecked")
    void balanceFilterDoesNotQueryRefundLogs() {
        when(rechargeMapper.selectPage(any(), any())).thenAnswer(invocation -> {
            Page<FinanceRechargeOrder> page = invocation.getArgument(0);
            page.setRecords(List.of());
            page.setTotal(0);
            return page;
        });
        FinanceRechargeOrderPageParam param = new FinanceRechargeOrderPageParam();
        param.setAssetType("BALANCE");

        service.page(param);

        verify(refundFundQueryApi, never()).countForRecharge(any(), any());
    }

    @Test
    void decreaseUsesRemarkWhenPresent() {
        MemberRefundFundLog log = refundLog(4L, 7L, "-1.00", "2.00", "扣退款金", "管理员调整", 9L);
        FinanceRechargeOrder row = FinanceRechargeOrderServiceImpl.toRefundRow(log);
        assertEquals("DECREASE", row.getDirection());
        assertEquals("扣退款金", row.getRemark());
        assertNull(FinanceRechargeOrderServiceImpl.toRefundRow(null));
    }

    private static MemberRefundFundLog refundLog(Long id, Long userId, String amount, String after, String remark,
                                                  String description, long time) {
        MemberRefundFundLog log = new MemberRefundFundLog();
        log.setId(id);
        log.setUserId(userId);
        log.setAmount(new BigDecimal(amount));
        log.setAfterRefundCredit(new BigDecimal(after));
        log.setRemark(remark);
        log.setDescription(description);
        log.setCreateTime(new Date(time));
        return log;
    }
}
