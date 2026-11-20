/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import vip.ql.member.modular.user.util.LotteryAccountResolver;
import vip.ql.shop.modular.product.entity.ShopProductFirstSignRule;
import vip.ql.shop.modular.product.result.ShopProductClientResult.FirstExperienceTip;
import vip.ql.shop.modular.product.result.ShopProductClientResult.FirstExperienceTipItem;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 组装 C 端首单体验提示。remaining = times - used，不依赖 order-func。
 *
 * @author lyq
 */
public final class FirstExperienceTipAssembler {

    private FirstExperienceTipAssembler() {}

    public static int remainTimes(int firstExperienceTimes, long usedCount) {
        int times = firstExperienceTimes < 1 ? 1 : firstExperienceTimes;
        long remain = times - Math.max(0L, usedCount);
        return remain < 0 ? 0 : (int) remain;
    }

    public static int quantityOrDefault(Integer quantity) {
        return quantity == null || quantity < 1 ? 1 : quantity;
    }

    public static FirstExperienceTip assemble(boolean firstMode, int experienceTimes, boolean unified,
                                              List<ShopProductFirstSignRule> slots, long usedCount,
                                              Integer qty, boolean loggedIn,
                                              LotteryAccountResolver.RoleAccounts accounts,
                                              Collection<String> codes,
                                              BigDecimal unitPrice) {
        if (!firstMode) {
            return null;
        }
        // remaining = 体验次数 - 已用次数，登录态只影响账户提示
        FirstExperienceTip tip = new FirstExperienceTip();
        int remain = remainTimes(experienceTimes, usedCount);
        tip.setRemainingTimes(remain);
        tip.setUnified(unified);
        int buyQty = Math.min(quantityOrDefault(qty), Math.max(remain, 1));
        List<FirstExperienceTipItem> items = new ArrayList<>();
        boolean loginRequiredHint = false;
        LotteryAccountResolver.RoleAccounts safeAccounts = accounts == null
                ? new LotteryAccountResolver.RoleAccounts(null, null, null)
                : accounts;
        if (remain > 0) {
            int used = Math.max(0, (int) Math.min(Integer.MAX_VALUE, usedCount));
            if (unified) {
                ShopProductFirstSignRule slot = ShopProductFirstSignRuleSupport.resolveSlot("Y", 1, slots);
                if (slot != null) {
                    LotteryAccountResolver.Resolved resolved = resolveSlotAccount(slot, safeAccounts, codes);
                    items.add(toItem(slot, resolved, unitPrice));
                    loginRequiredHint = !loggedIn
                            && LotteryAccountResolver.COMMISSION.equals(resolved.account());
                }
            } else {
                int from = used + 1;
                int to = used + Math.min(buyQty, remain);
                for (int seq = from; seq <= to; seq++) {
                    ShopProductFirstSignRule slot = ShopProductFirstSignRuleSupport.resolveSlot("N", seq, slots);
                    if (slot == null) {
                        continue;
                    }
                    LotteryAccountResolver.Resolved resolved = resolveSlotAccount(slot, safeAccounts, codes);
                    items.add(toItem(slot, resolved, unitPrice));
                    if (!loggedIn && LotteryAccountResolver.COMMISSION.equals(resolved.account())) {
                        loginRequiredHint = true;
                    }
                }
            }
        }
        tip.setItems(items);
        tip.setLoginRequiredHint(loginRequiredHint);
        return tip;
    }

    /**
     * 商品配了首单弹窗说明时整段替换自动文案；留空仍按体验次数和补贴比例生成。
     */
    public static List<String> resolvePopupLines(String popupDesc, FirstExperienceTip tip,
                                                 int experienceTimes, Integer fallbackRatio) {
        List<String> custom = customPopupLines(popupDesc);
        if (!custom.isEmpty()) {
            return custom;
        }
        return popupLines(tip, experienceTimes, fallbackRatio);
    }

    public static List<String> customPopupLines(String popupDesc) {
        if (StrUtil.isBlank(popupDesc)) {
            return Collections.emptyList();
        }
        List<String> lines = new ArrayList<>();
        for (String line : popupDesc.split("\\r?\\n")) {
            String trimmed = StrUtil.trim(line);
            if (StrUtil.isNotBlank(trimmed)) {
                lines.add(trimmed);
            }
        }
        return lines;
    }

    public static List<String> popupLines(FirstExperienceTip tip, int experienceTimes, Integer fallbackRatio) {
        if (tip == null) {
            return Collections.emptyList();
        }
        List<String> lines = new ArrayList<>();
        List<FirstExperienceTipItem> items = tip.getItems() == null ? List.of() : tip.getItems();
        if (CollUtil.isEmpty(items)) {
            int times = experienceTimes < 1 ? 1 : experienceTimes;
            int ratio = fallbackRatio == null ? 0 : fallbackRatio;
            lines.add("首单获得" + times + "次厂家补贴，每天1次");
            lines.add("不支持退货退款，总计体验最低补贴" + ratio + "%，复购不参与补贴。");
            return lines;
        }
        lines.add(formatItemLine(items.get(0)));
        if (Boolean.TRUE.equals(tip.getUnified()) && tip.getRemainingTimes() != null && tip.getRemainingTimes() > 1) {
            lines.add("剩余可体验" + tip.getRemainingTimes() + "次，买多件将获得多份抽奖");
        }
        if (Boolean.TRUE.equals(tip.getLoginRequiredHint())) {
            lines.add("未登录按普通用户档展示，登录后按角色匹配入账账户");
        }
        lines.add("不支持退货退款，复购不参与补贴。");
        return lines;
    }

    public static String accountLabel(String account) {
        if (LotteryAccountResolver.SUBSIDY.equals(account)) {
            return "补贴券";
        }
        if (LotteryAccountResolver.COMMISSION.equals(account)) {
            return "佣金";
        }
        return "余额";
    }

    static LotteryAccountResolver.Resolved resolveSlotAccount(ShopProductFirstSignRule slot,
                                                               LotteryAccountResolver.RoleAccounts fallback,
                                                               Collection<String> codes) {
        return LotteryAccountResolver.resolve(codes,
                ShopProductFirstSignRuleSupport.roleAccountsOf(slot, fallback));
    }

    static FirstExperienceTipItem toItem(ShopProductFirstSignRule slot,
                                         LotteryAccountResolver.Resolved resolved,
                                         BigDecimal unitPrice) {
        FirstExperienceTipItem item = new FirstExperienceTipItem();
        item.setSeq(slot.getExperienceSeq());
        item.setLotteryAccount(resolved.account());
        item.setActualAccount(resolved.account());
        item.setSubsidyRatio(slot.getSubsidyRatio());
        item.setSignTimes(slot.getSignTimes());
        int daily = slot.getDailySignTimes() == null || slot.getDailySignTimes() < 1 ? 1 : slot.getDailySignTimes();
        item.setDailySignTimes(daily);
        item.setPoolAmount(poolAmount(unitPrice, slot.getSubsidyRatio()));
        return item;
    }

    static BigDecimal poolAmount(BigDecimal unitPrice, Integer subsidyRatio) {
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        int ratio = subsidyRatio == null ? 0 : subsidyRatio;
        return unitPrice.multiply(BigDecimal.valueOf(ratio))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
    }

    private static String formatItemLine(FirstExperienceTipItem item) {
        int ratio = item.getSubsidyRatio() == null ? 0 : item.getSubsidyRatio();
        int signTimes = item.getSignTimes() == null ? 0 : item.getSignTimes();
        int daily = item.getDailySignTimes() == null || item.getDailySignTimes() < 1 ? 1 : item.getDailySignTimes();
        return "可获得" + signTimes + "次厂家补贴，每日签到" + daily + "次，补贴最高" + ratio + "%";
    }
}
