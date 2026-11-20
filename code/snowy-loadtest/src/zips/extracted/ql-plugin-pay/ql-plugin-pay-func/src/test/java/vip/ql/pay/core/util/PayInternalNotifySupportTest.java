package vip.ql.pay.core.util;

import org.junit.jupiter.api.Test;
import vip.ql.pay.api.pojo.PayPrepareParam;
import vip.ql.pay.core.channel.PayChannelNotifyResult;
import vip.ql.pay.core.channel.PayChannelPayResult;
import vip.ql.pay.modular.order.entity.PayOrder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PayInternalNotifySupportTest {

    @Test
    void syncPaidNotifyPassesTimestampSkew() {
        PayOrder order = new PayOrder();
        order.setOutTradeNo("NO-15000");
        order.setOrderAmount("15000.00");
        order.setPayPlatform("BALANCE");
        order.setMerchantId("M1");
        order.setChannelCode("BALANCE");
        PayChannelPayResult paid = PayChannelPayResult.builder()
                .paid(true)
                .thirdTradeNo("BALNO-15000")
                .rawBody("BALANCE_PAID")
                .build();

        PayChannelNotifyResult notify = PayInternalNotifySupport.syncPaid(order, paid, null);

        assertTrue(notify.isSuccess());
        assertTrue(notify.isVerified());
        assertEquals("NO-15000", notify.getOutTradeNo());
        assertEquals("NO-15000:SYNC_PAID", notify.getNotifyEventId());
        assertEquals("15000.00", notify.getPayAmount());
        assertTrue(PayNotifySecurityUtils.timestampWithinSkew(notify.getNotifyTimestamp()));
    }

    @Test
    void syncPaidNotifyUsesPrepareParamPayer() {
        PayOrder order = new PayOrder();
        order.setOutTradeNo("NO-1");
        order.setOrderAmount("1.00");
        order.setPayPlatform("BALANCE");
        order.setPayUserId("old");
        PayPrepareParam param = new PayPrepareParam();
        param.setPayUserId("payer-2");
        PayChannelPayResult paid = PayChannelPayResult.builder().paid(true).build();

        PayChannelNotifyResult notify = PayInternalNotifySupport.syncPaid(order, paid, param);

        assertEquals("payer-2", notify.getPayUserId());
    }

    @Test
    void resolveApplyTimestampStampsSyncPaidWhenMissing() {
        PayChannelNotifyResult notify = PayChannelNotifyResult.builder()
                .outTradeNo("NO-1")
                .notifyEventId("NO-1:SYNC_PAID")
                .build();

        Long ts = PayInternalNotifySupport.resolveApplyTimestamp(notify);

        assertTrue(PayNotifySecurityUtils.timestampWithinSkew(ts));
    }

    @Test
    void resolveApplyTimestampStillRejectsExternalNotifyWithoutTimestamp() {
        PayChannelNotifyResult notify = PayChannelNotifyResult.builder()
                .outTradeNo("NO-1")
                .notifyEventId("NO-1:SUCCESS")
                .build();

        assertFalse(PayNotifySecurityUtils.timestampWithinSkew(
                PayInternalNotifySupport.resolveApplyTimestamp(notify)));
    }

    @Test
    void isInternalSync_syncPaidTrue_channelFalse_nullFalse() {
        assertTrue(PayInternalNotifySupport.isInternalSync(PayChannelNotifyResult.builder()
                .notifyEventId("NO-1:SYNC_PAID").build()));
        assertFalse(PayInternalNotifySupport.isInternalSync(PayChannelNotifyResult.builder()
                .notifyEventId("NO-1:SUCCESS").build()));
        assertFalse(PayInternalNotifySupport.isInternalSync(null));
    }
}
