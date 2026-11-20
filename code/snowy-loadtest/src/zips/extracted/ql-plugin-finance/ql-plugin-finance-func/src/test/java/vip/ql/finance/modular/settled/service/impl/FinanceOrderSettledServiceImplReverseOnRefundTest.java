/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.settled.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.finance.modular.settled.entity.FinanceOrderSettled;
import vip.ql.finance.modular.settled.entity.FinanceOrderSettledItem;
import vip.ql.finance.modular.settled.mapper.FinanceOrderSettledItemMapper;
import vip.ql.finance.modular.settled.mapper.FinanceOrderSettledMapper;
import vip.ql.supplier.modular.capital.entity.SupplierCapitalLog;
import vip.ql.supplier.modular.capital.service.SupplierCapitalLogService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 售后退款回冲供应商结算单单测：待结算作废/冲减、已结算负流水扣回、幂等与跳过分支。
 *
 * @author lyq
 */
class FinanceOrderSettledServiceImplReverseOnRefundTest {

    private static final Long ORDER_ID = 9001L;
    private static final Long SETTLED_ID = 66L;
    private static final String REFUND_KEY = "refund:9";

    private FinanceOrderSettledMapper settledMapper;
    private FinanceOrderSettledItemMapper itemMapper;
    private SupplierCapitalLogService capitalLogService;
    private FinanceOrderSettledServiceImpl service;

    @BeforeEach
    void setUp() {
        MybatisConfiguration configuration = new MybatisConfiguration();
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""), FinanceOrderSettled.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""), FinanceOrderSettledItem.class);
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(configuration, ""), SupplierCapitalLog.class);

        settledMapper = mock(FinanceOrderSettledMapper.class);
        itemMapper = mock(FinanceOrderSettledItemMapper.class);
        capitalLogService = mock(SupplierCapitalLogService.class);
        service = new FinanceOrderSettledServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", settledMapper);
        ReflectionTestUtils.setField(service, "financeOrderSettledItemMapper", itemMapper);
        ReflectionTestUtils.setField(service, "supplierCapitalLogService", capitalLogService);
    }

    /** 待结算全额退款：整单作废（PENDING→REFUNDED），供应商未入账无需负流水。 */
    @Test
    void pendingFullRefundMarksRefundedWithoutCapitalLog() {
        when(settledMapper.selectOne(any(), anyBoolean())).thenReturn(settled("PENDING"));
        when(itemMapper.selectList(any())).thenReturn(List.of(item(5L, "100.00")));

        service.reverseOnRefund(ORDER_ID, true, null, REFUND_KEY);

        verify(settledMapper).markRefunded(SETTLED_ID, "PENDING");
        verify(capitalLogService, never()).appendReverseIncome(any(), any(), any(), any(), any(), any());
        verify(itemMapper, never()).updateById(any());
    }

    /** 已结算全额退款：先按拆分逐供应商负流水扣回，再整单冲销（SETTLED→REFUNDED）。 */
    @Test
    void settledFullRefundAppendsReverseIncomeThenMarksRefunded() {
        when(settledMapper.selectOne(any(), anyBoolean())).thenReturn(settled("SETTLED"));
        when(itemMapper.selectList(any())).thenReturn(List.of(item(5L, "100.00")));
        when(capitalLogService.count(any())).thenReturn(0L);

        service.reverseOnRefund(ORDER_ID, true, null, REFUND_KEY);

        verify(capitalLogService).appendReverseIncome(eq(5L), eq("-1"),
                eq(new BigDecimal("100.00")), eq(ORDER_ID), eq("SO9001"), contains(REFUND_KEY));
        verify(settledMapper).markRefunded(SETTLED_ID, "SETTLED");
    }

    /** 同一退款单重复回冲：流水已存在（count>0）不再重复扣回，但状态冲销仍执行。 */
    @Test
    void sameRefundSkipsDuplicateReverseIncome() {
        when(settledMapper.selectOne(any(), anyBoolean())).thenReturn(settled("SETTLED"));
        when(itemMapper.selectList(any())).thenReturn(List.of(item(5L, "100.00")));
        when(capitalLogService.count(any())).thenReturn(1L);

        service.reverseOnRefund(ORDER_ID, true, null, REFUND_KEY);

        verify(capitalLogService, never()).appendReverseIncome(any(), any(), any(), any(), any(), any());
        verify(settledMapper).markRefunded(SETTLED_ID, "SETTLED");
    }

    /** 待结算按件部分退款：拆分与主表供应商应结按比例冲减，平台应结重算，不作废不产生流水。 */
    @Test
    void pendingPartialRefundReducesItemAndSummary() {
        FinanceOrderSettled settled = settled("PENDING");
        when(settledMapper.selectOne(any(), anyBoolean())).thenReturn(settled);
        when(itemMapper.selectList(any())).thenReturn(List.of(item(5L, "100.00")));

        service.reverseOnRefund(ORDER_ID, false, new BigDecimal("0.25"), REFUND_KEY);

        ArgumentCaptor<FinanceOrderSettledItem> itemCaptor = ArgumentCaptor.forClass(FinanceOrderSettledItem.class);
        verify(itemMapper).updateById(itemCaptor.capture());
        assertTrue(itemCaptor.getValue().getAmount().compareTo(new BigDecimal("75.00")) == 0);

        ArgumentCaptor<FinanceOrderSettled> settledCaptor = ArgumentCaptor.forClass(FinanceOrderSettled.class);
        verify(settledMapper).updateById(settledCaptor.capture());
        assertTrue(settledCaptor.getValue().getSupplierMoney().compareTo(new BigDecimal("75.00")) == 0);
        // 平台应结 = 实付200 - 分销20 - 供应商75 = 105
        assertTrue(settledCaptor.getValue().getSysMoney().compareTo(new BigDecimal("105.00")) == 0);

        verify(settledMapper, never()).markRefunded(any(), any());
        verify(capitalLogService, never()).appendReverseIncome(any(), any(), any(), any(), any(), any());
    }

    /** 已结算按件部分退款：先按比例负流水扣回，再同步冲减拆分与主表。 */
    @Test
    void settledPartialRefundAppendsRatioReverseIncome() {
        when(settledMapper.selectOne(any(), anyBoolean())).thenReturn(settled("SETTLED"));
        when(itemMapper.selectList(any())).thenReturn(List.of(item(5L, "100.00")));
        when(capitalLogService.count(any())).thenReturn(0L);

        service.reverseOnRefund(ORDER_ID, false, new BigDecimal("0.25"), REFUND_KEY);

        verify(capitalLogService).appendReverseIncome(eq(5L), eq("-1"),
                eq(new BigDecimal("25.00")), eq(ORDER_ID), eq("SO9001"), contains(REFUND_KEY));
        verify(itemMapper).updateById(any());
        verify(settledMapper).updateById(any());
        verify(settledMapper, never()).markRefunded(any(), any());
    }

    /** 已冲销（REFUNDED）的结算单：直接跳过，不重复处理。 */
    @Test
    void refundedSettledIsSkipped() {
        when(settledMapper.selectOne(any(), anyBoolean())).thenReturn(settled("REFUNDED"));

        service.reverseOnRefund(ORDER_ID, true, null, REFUND_KEY);

        verify(itemMapper, never()).selectList(any());
        verify(settledMapper, never()).markRefunded(any(), any());
        verify(capitalLogService, never()).appendReverseIncome(any(), any(), any(), any(), any(), any());
    }

    /** 非全额且比例无效（null/0）：不产生冲减动作。 */
    @Test
    void invalidRatioWithoutFullRefundIsSkipped() {
        when(settledMapper.selectOne(any(), anyBoolean())).thenReturn(settled("PENDING"));

        service.reverseOnRefund(ORDER_ID, false, null, REFUND_KEY);

        verify(itemMapper, never()).selectList(any());
        verify(settledMapper, never()).markRefunded(any(), any());
        verify(settledMapper, never()).updateById(any());
    }

    private static FinanceOrderSettled settled(String status) {
        FinanceOrderSettled settled = new FinanceOrderSettled();
        settled.setId(SETTLED_ID);
        settled.setOrderId(ORDER_ID);
        settled.setOrderNo("SO9001");
        settled.setTenantId("-1");
        settled.setPayMoney(new BigDecimal("200.00"));
        settled.setAgentMoney(new BigDecimal("20.00"));
        settled.setSupplierMoney(new BigDecimal("100.00"));
        settled.setSysMoney(new BigDecimal("80.00"));
        settled.setSettleStatus(status);
        return settled;
    }

    private static FinanceOrderSettledItem item(Long supplierId, String amount) {
        FinanceOrderSettledItem item = new FinanceOrderSettledItem();
        item.setId(1L);
        item.setSettledId(SETTLED_ID);
        item.setOrderId(ORDER_ID);
        item.setSupplierId(supplierId);
        item.setAmount(new BigDecimal(amount));
        return item;
    }
}
