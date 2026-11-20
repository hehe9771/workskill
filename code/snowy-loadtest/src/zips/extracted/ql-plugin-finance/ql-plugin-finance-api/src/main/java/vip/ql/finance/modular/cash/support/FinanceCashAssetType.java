package vip.ql.finance.modular.cash.support;

import java.util.Locale;

/** 历史角色提现未写类型（数据库默认 BALANCE），按角色佣金归属识别。 */
public final class FinanceCashAssetType {

    public static final String COMMISSION = "COMMISSION";

    private FinanceCashAssetType() {
    }

    public static String resolve(String assetType, Long roleId) {
        String code = assetType == null || assetType.isBlank()
                ? "BALANCE" : assetType.trim().toUpperCase(Locale.ROOT);
        return roleId != null && "BALANCE".equals(code) ? COMMISSION : code;
    }

    public static String label(String assetType, Long roleId) {
        return switch (resolve(assetType, roleId)) {
            case "BALANCE" -> "余额";
            case COMMISSION -> "佣金";
            case "REFUND_CREDIT" -> "退款金";
            case "RECHARGE_CREDIT" -> "充值金";
            case "CASH_EARNINGS" -> "现金收益";
            default -> "未知";
        };
    }
}
