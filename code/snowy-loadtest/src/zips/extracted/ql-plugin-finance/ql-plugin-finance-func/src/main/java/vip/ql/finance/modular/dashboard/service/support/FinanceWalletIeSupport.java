/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.service.support;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import vip.ql.member.api.result.MemberWalletFlowAggregateView;
import vip.ql.member.api.result.MemberWalletFlowView;
import vip.ql.member.modular.rechargefund.enums.MemberRechargeFundSceneEnum;
import vip.ql.member.modular.refundfund.enums.MemberRefundFundSceneEnum;
import vip.ql.member.modular.subsidy.enums.MemberSubsidySceneEnum;
import vip.ql.member.modular.voucher.enums.MemberVoucherSceneEnum;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 四本钱包流水到平台收支行的归类，无 IO。
 */
public final class FinanceWalletIeSupport {

    public static final String ASSET_VOUCHER = "VOUCHER";
    public static final String ASSET_SUBSIDY = "SUBSIDY";
    public static final String ASSET_REFUND_CREDIT = "REFUND_CREDIT";
    public static final String ASSET_RECHARGE_CREDIT = "RECHARGE_CREDIT";

    private static final List<String> INCOME_ORDER = List.of(
            key(ASSET_VOUCHER, "ORDER_GRANT"),
            key(ASSET_VOUCHER, "ORDER_REFUND"),
            key(ASSET_VOUCHER, "ADJUST"),
            key(ASSET_SUBSIDY, "LOTTERY_GRANT"),
            key(ASSET_SUBSIDY, "ORDER_REFUND"),
            key(ASSET_SUBSIDY, "ADJUST"),
            key(ASSET_REFUND_CREDIT, "AFTER_SALE"),
            key(ASSET_REFUND_CREDIT, "DEPOSIT_REFUND"),
            key(ASSET_REFUND_CREDIT, "WITHDRAW_REJECT"),
            key(ASSET_REFUND_CREDIT, "ADJUST"),
            key(ASSET_RECHARGE_CREDIT, "RECHARGE"),
            key(ASSET_RECHARGE_CREDIT, "CONSUME_RESTORE"),
            key(ASSET_RECHARGE_CREDIT, "ORDER_REFUND"),
            key(ASSET_RECHARGE_CREDIT, "TRANSFER_IN"),
            key(ASSET_RECHARGE_CREDIT, "WITHDRAW_REJECT"),
            key(ASSET_RECHARGE_CREDIT, "ADJUST"));

    private static final List<String> EXPENSE_ORDER = List.of(
            key(ASSET_VOUCHER, "ORDER_PAY"),
            key(ASSET_VOUCHER, "REFUND_CLAWBACK"),
            key(ASSET_VOUCHER, "LOTTERY_CLAWBACK"),
            key(ASSET_VOUCHER, "ADJUST"),
            key(ASSET_SUBSIDY, "ORDER_PAY"),
            key(ASSET_SUBSIDY, "LOTTERY_CLAWBACK"),
            key(ASSET_SUBSIDY, "ADJUST"),
            key(ASSET_REFUND_CREDIT, "CONVERT_OUT"),
            key(ASSET_REFUND_CREDIT, "WITHDRAW"),
            key(ASSET_REFUND_CREDIT, "ADJUST"),
            key(ASSET_RECHARGE_CREDIT, "CONSUME"),
            key(ASSET_RECHARGE_CREDIT, "TRANSFER_OUT"),
            key(ASSET_RECHARGE_CREDIT, "WITHDRAW"),
            key(ASSET_RECHARGE_CREDIT, "ADJUST"));

    private static final Set<String> MARKETING = Set.of(
            key(ASSET_VOUCHER, "ORDER_PAY"),
            key(ASSET_VOUCHER, "REFUND_CLAWBACK"),
            key(ASSET_VOUCHER, "LOTTERY_CLAWBACK"),
            key(ASSET_SUBSIDY, "ORDER_PAY"),
            key(ASSET_SUBSIDY, "LOTTERY_CLAWBACK"));

    private FinanceWalletIeSupport() {
    }

    public record Item(String type, BigDecimal amount) {
    }

    public record PayLeg(String method, BigDecimal amount, long count) {
    }

    public record Detail(Date bizTime, String type, String orderNo, Long userId, BigDecimal amount) {
    }

    public static BigDecimal marketingCouponCost(BigDecimal couponAmount, BigDecimal voucherAmount) {
        return nvl(couponAmount);
    }

    public static boolean includeInUserRecharge(String assetType) {
        if (StrUtil.isBlank(assetType)) {
            return true;
        }
        return "BALANCE".equalsIgnoreCase(assetType.trim());
    }

    public static List<Item> incomeItems(List<MemberWalletFlowAggregateView> rows) {
        return items(rows, true);
    }

    public static List<Item> expenseItems(List<MemberWalletFlowAggregateView> rows) {
        return items(rows, false);
    }

    public static List<PayLeg> incomePayLegs(List<MemberWalletFlowAggregateView> rows) {
        return incomePayLegs(rows, Set.of());
    }

    public static List<PayLeg> incomePayLegs(List<MemberWalletFlowAggregateView> rows, Set<String> cashCurrencyCodes) {
        return payLegs(rows, true, cashCurrencyCodes);
    }

    public static List<PayLeg> expensePayLegs(List<MemberWalletFlowAggregateView> rows) {
        return expensePayLegs(rows, Set.of());
    }

    public static List<PayLeg> expensePayLegs(List<MemberWalletFlowAggregateView> rows, Set<String> cashCurrencyCodes) {
        return payLegs(rows, false, cashCurrencyCodes);
    }

    public static List<Detail> incomeDetails(List<MemberWalletFlowView> rows) {
        return details(rows, true);
    }

    public static List<Detail> expenseDetails(List<MemberWalletFlowView> rows) {
        return details(rows, false);
    }

    private static List<Item> items(List<MemberWalletFlowAggregateView> rows, boolean income) {
        Map<String, BigDecimal> sums = new HashMap<>();
        if (rows != null) {
            for (MemberWalletFlowAggregateView row : rows) {
                if (row == null || excluded(row.getAsset(), row.getScene())) {
                    continue;
                }
                BigDecimal amount = income ? nvl(row.getIncomeAmount()) : nvl(row.getExpenseAmount());
                if (amount.signum() == 0) {
                    continue;
                }
                sums.merge(key(row.getAsset(), row.getScene()), amount, BigDecimal::add);
            }
        }
        List<String> order = income ? INCOME_ORDER : EXPENSE_ORDER;
        List<Item> out = new ArrayList<>();
        for (String ordered : order) {
            BigDecimal amount = sums.get(ordered);
            if (amount != null && amount.signum() > 0) {
                out.add(new Item(typeName(assetOf(ordered), sceneOf(ordered)), amount));
            }
        }
        List<String> unknown = sums.keySet().stream().filter(item -> !order.contains(item)).sorted().toList();
        for (String extra : unknown) {
            out.add(new Item(typeName(assetOf(extra), sceneOf(extra)), sums.get(extra)));
        }
        return out;
    }

    private static List<PayLeg> payLegs(List<MemberWalletFlowAggregateView> rows, boolean income, Set<String> cashCurrencyCodes) {
        Map<String, PayLeg> merged = new LinkedHashMap<>();
        if (rows == null) {
            return List.of();
        }
        for (MemberWalletFlowAggregateView row : rows) {
            if (row == null || excluded(row.getAsset(), row.getScene())) {
                continue;
            }
            BigDecimal amount = income ? nvl(row.getIncomeAmount()) : nvl(row.getExpenseAmount());
            long count = income ? row.getIncomeCount() : row.getExpenseCount();
            if (amount.signum() <= 0 || count <= 0) {
                continue;
            }
            String method = payMethod(row.getAsset(), row.getScene(), row.getPayMethod(), income, cashCurrencyCodes);
            merged.merge(method, new PayLeg(method, amount, count),
                    (left, right) -> new PayLeg(left.method(), left.amount().add(right.amount()), left.count() + right.count()));
        }
        return List.copyOf(merged.values());
    }

    private static List<Detail> details(List<MemberWalletFlowView> rows, boolean income) {
        if (rows == null) {
            return List.of();
        }
        List<Detail> out = new ArrayList<>();
        for (MemberWalletFlowView row : rows) {
            if (row == null || row.getAmount() == null || row.getAmount().signum() == 0
                    || excluded(row.getAsset(), row.getScene())) {
                continue;
            }
            if (income != (row.getAmount().signum() > 0)) {
                continue;
            }
            String orderNo = StrUtil.isNotBlank(row.getOrderNo()) ? row.getOrderNo() : blankToNull(row.getBizId());
            out.add(new Detail(row.getCreateTime(), typeName(row.getAsset(), row.getScene()),
                    orderNo, row.getUserId(), row.getAmount().abs()));
        }
        return out;
    }

    private static String payMethod(String asset, String scene, String raw, boolean income, Set<String> cashCurrencyCodes) {
        String normalized = FinancePayMethodCashSupport.normalize(raw);
        if (FinancePayMethodCashSupport.isCash(normalized, cashCurrencyCodes)) {
            return normalized;
        }
        if (!income && MARKETING.contains(key(asset, scene))) {
            return FinancePayMethodCashSupport.MARKETING;
        }
        return FinancePayMethodCashSupport.INTERNAL;
    }

    private static boolean excluded(String asset, String scene) {
        return ASSET_RECHARGE_CREDIT.equals(asset) && "HISTORY".equals(scene);
    }

    private static String typeName(String asset, String scene) {
        return assetLabel(asset) + "·" + sceneLabel(asset, scene);
    }

    private static String assetLabel(String asset) {
        return switch (StrUtil.blankToDefault(asset, "")) {
            case ASSET_VOUCHER -> "复购券";
            case ASSET_SUBSIDY -> "补贴券";
            case ASSET_REFUND_CREDIT -> "退款金";
            case ASSET_RECHARGE_CREDIT -> "充值金";
            default -> StrUtil.blankToDefault(asset, "未知资产");
        };
    }

    private static String sceneLabel(String asset, String scene) {
        if (StrUtil.isBlank(scene)) {
            return "UNKNOWN";
        }
        String label = switch (StrUtil.blankToDefault(asset, "")) {
            case ASSET_VOUCHER -> match(scene, MemberVoucherSceneEnum.values());
            case ASSET_SUBSIDY -> match(scene, MemberSubsidySceneEnum.values());
            case ASSET_REFUND_CREDIT -> match(scene, MemberRefundFundSceneEnum.values());
            case ASSET_RECHARGE_CREDIT -> match(scene, MemberRechargeFundSceneEnum.values());
            default -> null;
        };
        return label == null ? scene : label;
    }

    private static String match(String scene, MemberVoucherSceneEnum[] values) {
        for (MemberVoucherSceneEnum item : values) {
            if (item.getValue().equals(scene)) {
                return item.getLabel();
            }
        }
        return null;
    }

    private static String match(String scene, MemberSubsidySceneEnum[] values) {
        for (MemberSubsidySceneEnum item : values) {
            if (item.getValue().equals(scene)) {
                return item.getLabel();
            }
        }
        return null;
    }

    private static String match(String scene, MemberRefundFundSceneEnum[] values) {
        for (MemberRefundFundSceneEnum item : values) {
            if (item.getValue().equals(scene)) {
                return item.getLabel();
            }
        }
        return null;
    }

    private static String match(String scene, MemberRechargeFundSceneEnum[] values) {
        for (MemberRechargeFundSceneEnum item : values) {
            if (item.getValue().equals(scene)) {
                return item.getLabel();
            }
        }
        return null;
    }

    private static String key(String asset, String scene) {
        return StrUtil.blankToDefault(asset, "") + "|" + StrUtil.blankToDefault(scene, "");
    }

    private static String assetOf(String key) {
        int split = key.indexOf('|');
        return split < 0 ? key : key.substring(0, split);
    }

    private static String sceneOf(String key) {
        int split = key.indexOf('|');
        return split < 0 ? "" : key.substring(split + 1);
    }

    private static BigDecimal nvl(BigDecimal value) {
        return ObjectUtil.defaultIfNull(value, BigDecimal.ZERO);
    }

    private static String blankToNull(String value) {
        return StrUtil.isBlank(value) ? null : value;
    }
}
