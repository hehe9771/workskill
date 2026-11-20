package vip.ql.member.modular.balance.result;

import org.junit.jupiter.api.Test;
import vip.ql.member.modular.balance.entity.MemberBalanceTransfer;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MemberBalanceTransferClientResultTest {

    @Test
    void entityExchangeTransferRebuildsArrivalFromPersistedSnapshot() {
        MemberBalanceTransfer transfer = transfer("10", "0", "EXCHANGE");
        transfer.setExchangeRate(new BigDecimal("0.994"));
        transfer.setExchangeScale(2);
        transfer.setArriveAmount(null);

        MemberBalanceTransferClientResult result = MemberBalanceTransferClientResult.from(transfer, 1L);

        assertEquals(0, new BigDecimal("9.94").compareTo(result.getArriveAmount()));
    }

    @Test
    void entityNonExchangeTransferKeepsAmountMinusFeeFallback() {
        MemberBalanceTransfer transfer = transfer("10", "1.25", "RATE");
        transfer.setArriveAmount(null);

        MemberBalanceTransferClientResult result = MemberBalanceTransferClientResult.from(transfer, 1L);

        assertEquals(0, new BigDecimal("8.75").compareTo(result.getArriveAmount()));
    }

    private MemberBalanceTransfer transfer(String amount, String serviceFee, String feeMode) {
        MemberBalanceTransfer transfer = new MemberBalanceTransfer();
        transfer.setId(1L);
        transfer.setFromUserId(1L);
        transfer.setAmount(new BigDecimal(amount));
        transfer.setServiceFee(new BigDecimal(serviceFee));
        transfer.setFeeMode(feeMode);
        return transfer;
    }
}
