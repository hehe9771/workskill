package vip.ql.finance.modular.currency.support;

import java.math.BigDecimal;

/**
 * 签到佣金（补贴金）。历史流水场景号是 6，新入账也记这个号，迁移后还能对上。
 */
public final class SubsidyGoldSupport {

    /** 历史佣金流水里，签到佣金的场景。 */
    public static final int LEGACY_SCENE = 6;

    /** 没有角色账户的普通会员，补贴金记在这个币种。 */
    public static final String CURRENCY = "SUBSIDY_GOLD";

    private SubsidyGoldSupport() {
    }

    /**
     * 能从佣金余额划进补贴金的金额：场景 6 的净额和当前余额里较小的那个，不为负。
     */
    public static BigDecimal movable(BigDecimal balance, BigDecimal sceneNet) {
        BigDecimal safeBalance = balance == null || balance.signum() < 0 ? BigDecimal.ZERO : balance;
        BigDecimal net = sceneNet == null || sceneNet.signum() < 0 ? BigDecimal.ZERO : sceneNet;
        return safeBalance.min(net);
    }

    /**
     * 提现先动其他佣金。扣完后补贴金不能超过剩余可提现余额。
     */
    public static BigDecimal subsidyAfterBalanceDebit(BigDecimal balanceAfter, BigDecimal subsidyBefore) {
        BigDecimal balance = balanceAfter == null || balanceAfter.signum() < 0 ? BigDecimal.ZERO : balanceAfter;
        BigDecimal subsidy = subsidyBefore == null || subsidyBefore.signum() < 0 ? BigDecimal.ZERO : subsidyBefore;
        return subsidy.min(balance);
    }
}
