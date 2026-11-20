package vip.ql.finance.modular.dashboard.service.support;

import org.junit.jupiter.api.Test;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FinanceRedPacketAccountSupportTest {

    @Test
    void splitsConfiguredPoolBySnapshotAccount() {
        MemberFirstOrderSign balance = sign("BALANCE", "37.03");
        MemberFirstOrderSign subsidy = sign("SUBSIDY", "2.79");
        MemberFirstOrderSign commission = sign(null, "13.18");
        commission.setLotteryAccount("COMMISSION");
        List<MemberFirstOrderSign> signs = List.of(balance, subsidy, commission);

        assertEquals(new BigDecimal("37.03"), FinanceRedPacketAccountSupport.sum(signs, "BALANCE"));
        assertEquals(new BigDecimal("2.79"), FinanceRedPacketAccountSupport.sum(signs, "SUBSIDY"));
        assertEquals(new BigDecimal("13.18"), FinanceRedPacketAccountSupport.sum(signs, "COMMISSION"));
        assertEquals(new BigDecimal("53.00"), FinanceRedPacketAccountSupport.total(signs));
        assertEquals("进入补贴券", FinanceRedPacketAccountSupport.labelOf("SUBSIDY"));
    }

    private static MemberFirstOrderSign sign(String actualAccount, String amount) {
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setActualAccount(actualAccount);
        sign.setTotalBalanceAmount(new BigDecimal(amount));
        return sign;
    }
}
