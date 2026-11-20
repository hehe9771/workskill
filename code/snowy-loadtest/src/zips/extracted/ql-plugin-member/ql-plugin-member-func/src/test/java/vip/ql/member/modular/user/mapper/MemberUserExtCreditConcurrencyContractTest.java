package vip.ql.member.modular.user.mapper;

import org.apache.ibatis.annotations.Update;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 会员余额/代金券入账须用 DB 增量，避免并发覆盖。
 */
class MemberUserExtCreditConcurrencyContractTest {

    @Test
    void memberCreditsUseDatabaseIncrements() throws Exception {
        Method balance = MemberUserExtMapper.class.getMethod("creditBalance", Long.class, BigDecimal.class);
        Method voucher = MemberUserExtMapper.class.getMethod("creditVoucherBalance", Long.class, BigDecimal.class);
        Method refund = MemberUserExtMapper.class.getMethod("creditRefundCredit", Long.class, BigDecimal.class);
        Method debitRefund = MemberUserExtMapper.class.getMethod("debitRefundCredit", Long.class, BigDecimal.class);
        String balanceSql = String.join(" ", balance.getAnnotation(Update.class).value());
        String voucherSql = String.join(" ", voucher.getAnnotation(Update.class).value());
        String refundSql = String.join(" ", refund.getAnnotation(Update.class).value());
        String debitRefundSql = String.join(" ", debitRefund.getAnnotation(Update.class).value());

        assertTrue(balanceSql.contains("balance = IFNULL(balance, 0) + #{amount}"));
        assertTrue(voucherSql.contains("voucher_balance = IFNULL(voucher_balance, 0) + #{amount}"));
        assertTrue(refundSql.contains("refund_credit = IFNULL(refund_credit, 0) + #{amount}"));
        assertTrue(debitRefundSql.contains("refund_credit = IFNULL(refund_credit, 0) - #{amount}"));
    }
}
