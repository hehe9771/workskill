package vip.ql.member.modular.log.support;

import java.math.BigDecimal;

/**
 * 资金流水快照：变动前 = 变动后 - 本次变动。金额是带符号的差额。
 */
public final class AssetFlowSnapshot {

    private AssetFlowSnapshot() {
    }

    public static BigDecimal before(BigDecimal after, BigDecimal amount) {
        if (after == null || amount == null) {
            return null;
        }
        return after.subtract(amount);
    }
}
