/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.service.support;

import cn.hutool.core.util.StrUtil;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 平台收入支付方式现金类归一化（纯函数）。
 * <p>
 * 现金类 = 真实外部资金渠道（微信/支付宝/第三方/银行卡/现金）；
 * 余额、优惠赠送、积分、券等平台内部资金一律不计。
 *
 * @author lyq
 */
public final class FinancePayMethodCashSupport {

    public static final String WECHAT = "WECHAT";
    public static final String ALIPAY = "ALIPAY";
    public static final String THIRD_PARTY = "THIRD_PARTY";
    public static final String BANK = "BANK";
    public static final String CASH = "CASH";

    /** 非现金内部资金方式 */
    public static final String BALANCE = "BALANCE";
    public static final String GIFT = "GIFT";
    public static final String POINTS = "POINTS";
    public static final String RANDOM_REDUCE = "RANDOM_REDUCE";

    /** 付款侧特殊归类（非支付渠道） */
    public static final String INTERNAL = "INTERNAL";
    public static final String MARKETING = "MARKETING";
    public static final String OFFLINE = "OFFLINE";

    /** 无法识别支付方式的笔目归类（保证方式汇总合计=收支合计） */
    public static final String UNCLASSIFIED = "UNCLASSIFIED";

    /** 现金类展示顺序 */
    public static final List<String> CASH_ORDER = List.of(WECHAT, ALIPAY, THIRD_PARTY, BANK, CASH);

    private static final Set<String> CASH_CODES = Set.of(WECHAT, ALIPAY, THIRD_PARTY, BANK, CASH);

    private FinancePayMethodCashSupport() {
    }

    /**
     * 归一化支付方式原始值（订单 pay_type 数字编码/新 code、角色与充值支付方式码、支付平台码）。
     * 非现金方式返回其原始大写值（如 BALANCE/GIFT/POINTS），由 {@link #isCash} 判定。
     */
    public static String normalize(String raw) {
        if (StrUtil.isBlank(raw)) {
            return null;
        }
        String code = raw.trim().toUpperCase(Locale.ROOT);
        return switch (code) {
            // 余额：历史数字编码 10 与 code
            case "10", "BALANCE" -> "BALANCE";
            // 微信：历史数字编码 20、code、平台码
            case "20", "WECHAT", "WXPAY", "WX", "LESHUA_WX", "LS_QUICK_PAY" -> WECHAT;
            // 支付宝：历史数字编码 30、code、平台码
            case "30", "ALIPAY", "ALI", "LESHUA_ALI", "FAST_ALIPAY", "SAOMAFU_ALI" -> ALIPAY;
            // 第三方聚合：历史数字编码 40（云闪付/易宝/中银等旧渠道归并）及各类平台码
            case "40", "THIRD_PARTY", "UNIONPAY", "YEEPAY", "YEESPAY", "BOC", "CHINAUMS",
                 "JOINPAY", "ZJZF", "SAOMAFU", "FAST_MONEY", "FAST_PAY", "QUICK_PAY" -> THIRD_PARTY;
            case "BANK" -> BANK;
            case "CASH" -> CASH;
            default -> code;
        };
    }

    /** 归一化后是否为现金类支付方式 */
    public static boolean isCash(String normalized) {
        return isCash(normalized, Set.of());
    }

    /**
     * 固定现金渠道，以及货币配置里标成现金的编码，都算现金收入。
     */
    public static boolean isCash(String normalized, Set<String> configuredCashCodes) {
        if (normalized == null) {
            return false;
        }
        if (CASH_CODES.contains(normalized)) {
            return true;
        }
        return configuredCashCodes != null && configuredCashCodes.contains(normalized);
    }

    /** 明细上带了现金标记就用标记；旧快照没有标记时退回固定渠道。 */
    public static boolean countsAsCashIncome(Boolean cashFlag, String payMethod) {
        if (cashFlag != null) {
            return cashFlag;
        }
        return isCash(payMethod);
    }

    /** 现金类支付方式展示名 */
    public static String label(String normalized) {
        if (normalized == null) {
            return null;
        }
        return switch (normalized) {
            case WECHAT -> "微信";
            case ALIPAY -> "支付宝";
            case THIRD_PARTY -> "第三方（云闪付/易宝/中银等）";
            case BANK -> "银行卡";
            case CASH -> "现金";
            case BALANCE -> "余额";
            case GIFT -> "赠送";
            case POINTS -> "积分";
            case INTERNAL -> "平台内部";
            case MARKETING -> "营销成本";
            case OFFLINE -> "线下结算";
            case RANDOM_REDUCE -> "随机立减";
            case UNCLASSIFIED -> "未归类";
            default -> normalized;
        };
    }

    /** 展示排序序号：现金类按 CASH_ORDER 固定顺序在前，非现金及特殊归类返回尾序由调用方按金额降序 */
    public static int order(String code) {
        int idx = CASH_ORDER.indexOf(code);
        return idx >= 0 ? idx : CASH_ORDER.size();
    }
}
