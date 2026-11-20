/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.paymethod.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vip.ql.biz.modular.paymethod.mapper.PayMethodReceiptMapper;
import vip.ql.biz.modular.paymethod.param.PayMethodReceiptQueryParam;
import vip.ql.biz.modular.paymethod.result.PayMethodOptionResult;
import vip.ql.biz.modular.paymethod.result.PayMethodReceiptAggRow;
import vip.ql.biz.modular.paymethod.result.PayMethodReceiptSummaryResult;
import vip.ql.biz.modular.paymethod.service.PayMethodMetaService;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PayMethodReceiptSummaryServiceImplTest {

    @Mock
    private PayMethodMetaService payMethodMetaService;

    @Mock
    private PayMethodReceiptMapper payMethodReceiptMapper;

    @InjectMocks
    private PayMethodReceiptSummaryServiceImpl payMethodReceiptSummaryService;

    @BeforeEach
    void setUp() {
        when(payMethodMetaService.options("FINANCE_SUMMARY")).thenReturn(financeOptions());
        when(payMethodMetaService.normalize(org.mockito.ArgumentMatchers.anyString()))
                .thenAnswer(invocation -> {
                    String code = invocation.getArgument(0);
                    if ("20".equals(code) || "wechat".equalsIgnoreCase(code)) {
                        return "WECHAT";
                    }
                    if ("bank".equalsIgnoreCase(code)) {
                        return "BANK";
                    }
                    if ("LESHUA_WX".equals(code)) {
                        return "LESHUA";
                    }
                    return code == null ? null : code.toUpperCase();
                });
        when(payMethodMetaService.resolveRollup("LESHUA")).thenReturn("third_party");
    }

    @Test
    void summary_groupsByRollupAndMethod() {
        when(payMethodReceiptMapper.sumShopOrderByPayType(any(Date.class), any(Date.class)))
                .thenReturn(List.of(
                        aggRow("20", "100.00", 2L),
                        aggRow("LESHUA_WX", "50.00", 1L)
                ));
        when(payMethodReceiptMapper.sumRolePaymentByPayMethod(any(Date.class), any(Date.class)))
                .thenReturn(List.of(
                        aggRow("bank", "30.00", 1L)
                ));

        PayMethodReceiptQueryParam param = new PayMethodReceiptQueryParam();
        param.setPeriodType("daily");
        param.setStartDate("2026-08-01");

        PayMethodReceiptSummaryResult result = payMethodReceiptSummaryService.summary(param);

        assertEquals(new BigDecimal("180.00"), result.getTotalAmount());
        assertEquals(4L, result.getTotalCount());
        assertEquals(3, result.getMethodItems().size());
        assertTrue(result.getRollupItems().stream().anyMatch(item ->
                "wechat".equals(item.getRollup()) && item.getAmount().compareTo(new BigDecimal("100.00")) == 0));
        assertTrue(result.getRollupItems().stream().anyMatch(item ->
                "third_party".equals(item.getRollup()) && item.getAmount().compareTo(new BigDecimal("50.00")) == 0));
        assertTrue(result.getRollupItems().stream().anyMatch(item ->
                "bank".equals(item.getRollup()) && item.getAmount().compareTo(new BigDecimal("30.00")) == 0));
    }

    @Test
    void summary_includeEmpty_returnsAllEnabledMethods() {
        when(payMethodReceiptMapper.sumShopOrderByPayType(any(Date.class), any(Date.class)))
                .thenReturn(List.of(aggRow("20", "100.00", 2L)));
        when(payMethodReceiptMapper.sumRolePaymentByPayMethod(any(Date.class), any(Date.class)))
                .thenReturn(List.of());

        PayMethodReceiptQueryParam param = new PayMethodReceiptQueryParam();
        param.setPeriodType("daily");
        param.setStartDate("2026-08-01");
        param.setIncludeEmpty(true);

        PayMethodReceiptSummaryResult result = payMethodReceiptSummaryService.summary(param);

        // 所有启用支付方式均返回，无数据的金额为 0
        assertEquals(3, result.getMethodItems().size());
        assertTrue(result.getMethodItems().stream().anyMatch(item ->
                "LESHUA".equals(item.getPayMethod()) && item.getTotalAmount().compareTo(BigDecimal.ZERO) == 0));
        assertTrue(result.getMethodItems().stream().anyMatch(item ->
                "BANK".equals(item.getPayMethod()) && item.getTotalAmount().compareTo(BigDecimal.ZERO) == 0));
        // 总额与笔数仍只统计有数据的支付方式
        assertEquals(new BigDecimal("100.00"), result.getTotalAmount());
        assertEquals(2L, result.getTotalCount());
        // rollup 汇总不受 includeEmpty 影响，仍只含 count>0 的分组
        assertEquals(1, result.getRollupItems().size());
    }

    private static PayMethodReceiptAggRow aggRow(String code, String amount, Long count) {
        PayMethodReceiptAggRow row = new PayMethodReceiptAggRow();
        row.setCode(code);
        row.setAmount(new BigDecimal(amount));
        row.setCount(count);
        return row;
    }

    private static List<PayMethodOptionResult> financeOptions() {
        return List.of(
                option("WECHAT", "微信", "wechat", 0),
                option("LESHUA", "乐刷", "third_party", 1),
                option("BANK", "银行卡", "bank", 2)
        );
    }

    private static PayMethodOptionResult option(String value, String label, String rollup, int sort) {
        PayMethodOptionResult item = new PayMethodOptionResult();
        item.setValue(value);
        item.setLabel(label);
        item.setRollup(rollup);
        return item;
    }
}
