package vip.ql.member.modular.provider;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import vip.ql.member.api.param.MemberWalletFlowQueryParam;
import vip.ql.member.api.result.MemberWalletFlowAggregateView;
import vip.ql.member.api.result.MemberWalletFlowView;
import vip.ql.member.modular.rechargefund.entity.MemberRechargeFundLog;
import vip.ql.member.modular.rechargefund.service.MemberRechargeFundLogService;
import vip.ql.member.modular.refundfund.entity.MemberRefundFundLog;
import vip.ql.member.modular.refundfund.service.MemberRefundFundLogService;
import vip.ql.member.modular.subsidy.service.MemberSubsidyLogService;
import vip.ql.member.modular.voucher.entity.MemberVoucherLog;
import vip.ql.member.modular.voucher.service.MemberVoucherLogService;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class MemberWalletFlowQueryTest {

    @Test
    void blankRangeDoesNotQuery() {
        MemberVoucherLogService voucher = mock(MemberVoucherLogService.class);
        MemberSubsidyLogService subsidy = mock(MemberSubsidyLogService.class);
        MemberRefundFundLogService refund = mock(MemberRefundFundLogService.class);
        MemberRechargeFundLogService recharge = mock(MemberRechargeFundLogService.class);
        assertTrue(MemberWalletFlowQuery.aggregate(null, voucher, subsidy, refund, recharge).isEmpty());
        MemberWalletFlowQueryParam open = new MemberWalletFlowQueryParam();
        open.setStart(new Date());
        assertTrue(MemberWalletFlowQuery.list(open, voucher, subsidy, refund, recharge).isEmpty());
        verifyNoInteractions(voucher, subsidy, refund, recharge);
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void aggregateReadsGroupedRowAndKeepsDeleteFlag() {
        MemberVoucherLogService voucher = mock(MemberVoucherLogService.class);
        MemberSubsidyLogService subsidy = mock(MemberSubsidyLogService.class);
        MemberRefundFundLogService refund = mock(MemberRefundFundLogService.class);
        MemberRechargeFundLogService recharge = mock(MemberRechargeFundLogService.class);
        when(voucher.listMaps(any(Wrapper.class))).thenReturn(List.of(Map.of(
                "scene", "ORDER_PAY",
                "payMethod", "WECHAT",
                "incomeAmount", BigDecimal.ZERO,
                "incomeCount", 0,
                "expenseAmount", new BigDecimal("5"),
                "expenseCount", 2)));
        when(subsidy.listMaps(any(Wrapper.class))).thenReturn(List.of());
        when(refund.listMaps(any(Wrapper.class))).thenReturn(List.of());
        when(recharge.listMaps(any(Wrapper.class))).thenReturn(List.of());

        List<MemberWalletFlowAggregateView> rows = MemberWalletFlowQuery.aggregate(
                range(), voucher, subsidy, refund, recharge);
        assertEquals(1, rows.size());
        assertEquals("VOUCHER", rows.get(0).getAsset());
        assertEquals("ORDER_PAY", rows.get(0).getScene());
        assertEquals(new BigDecimal("5"), rows.get(0).getExpenseAmount());
        assertEquals(2L, rows.get(0).getExpenseCount());

        ArgumentCaptor<QueryWrapper> captor = ArgumentCaptor.forClass(QueryWrapper.class);
        verify(voucher).listMaps(captor.capture());
        assertTrue(captor.getValue().getSqlSelect().contains("incomeAmount"));
        assertTrue(captor.getValue().getSqlSelect().contains("expenseAmount"));
        assertTrue(captor.getValue().getCustomSqlSegment().contains("delete_flag"));
        assertTrue(captor.getValue().getCustomSqlSegment().contains("NOT_DELETE"));
    }

    @Test
    void listCopiesBizIdOnlyForRefundAndRecharge() {
        MemberVoucherLogService voucher = mock(MemberVoucherLogService.class);
        MemberSubsidyLogService subsidy = mock(MemberSubsidyLogService.class);
        MemberRefundFundLogService refund = mock(MemberRefundFundLogService.class);
        MemberRechargeFundLogService recharge = mock(MemberRechargeFundLogService.class);
        MemberVoucherLog voucherLog = new MemberVoucherLog();
        voucherLog.setUserId(7L);
        voucherLog.setScene("ORDER_PAY");
        voucherLog.setAmount(new BigDecimal("-5"));
        voucherLog.setOrderNo(" ");
        voucherLog.setCreateTime(new Date());
        when(voucher.list(any(Wrapper.class))).thenReturn(List.of(voucherLog));
        when(subsidy.list(any(Wrapper.class))).thenReturn(List.of());
        MemberRefundFundLog refundLog = new MemberRefundFundLog();
        refundLog.setUserId(8L);
        refundLog.setScene("WITHDRAW");
        refundLog.setAmount(new BigDecimal("-3"));
        refundLog.setBizId("CASH1");
        refundLog.setCreateTime(new Date());
        when(refund.list(any(Wrapper.class))).thenReturn(List.of(refundLog));
        when(recharge.list(any(Wrapper.class))).thenReturn(List.of());

        List<MemberWalletFlowView> rows = MemberWalletFlowQuery.list(range(), voucher, subsidy, refund, recharge);
        assertEquals("VOUCHER", rows.get(0).getAsset());
        assertEquals(new BigDecimal("-5"), rows.get(0).getAmount());
        assertNull(rows.get(0).getBizId());
        assertEquals("REFUND_CREDIT", rows.get(1).getAsset());
        assertEquals("CASH1", rows.get(1).getBizId());
    }

    private static MemberWalletFlowQueryParam range() {
        MemberWalletFlowQueryParam param = new MemberWalletFlowQueryParam();
        param.setStart(new Date(1));
        param.setEnd(new Date(2));
        return param;
    }
}
