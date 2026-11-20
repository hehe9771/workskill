/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import cn.hutool.core.util.StrUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.user.util.LotteryAccountResolver;
import vip.ql.shop.modular.product.entity.ShopProductFirstSignRule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 商城商品首次签到规则支撑
 *
 * @author lyq
 */
public final class ShopProductFirstSignRuleSupport {

    private ShopProductFirstSignRuleSupport() {}

    /**
     * 未开体验或未参与分佣时强制关掉首单红包，即使前端还带着 Y 和档位行。
     * 空的 firstOrderRedPacket 不当成 N，避免误清档位。
     */
    public static String resolveFirstOrderRedPacket(String firstExperienceEnabled,
                                                    String participateCommission,
                                                    String firstOrderRedPacket) {
        boolean experienceOn = "Y".equalsIgnoreCase(StrUtil.blankToDefault(firstExperienceEnabled, "N"));
        boolean participating = "Y".equalsIgnoreCase(StrUtil.blankToDefault(participateCommission, "N"));
        if (!experienceOn || !participating) {
            return "N";
        }
        // 没传开关则保持原值，由调用方决定是否覆盖
        if (StrUtil.isBlank(firstOrderRedPacket)) {
            return null;
        }
        return "Y".equalsIgnoreCase(firstOrderRedPacket.trim()) ? "Y" : "N";
    }

    /** 体验/分佣关闭，或调用方明确传了 N 时，才清掉签到档位。 */
    public static boolean shouldClearFirstSignSlots(String firstExperienceEnabled,
                                                    String participateCommission,
                                                    String firstOrderRedPacket) {
        boolean experienceOn = "Y".equalsIgnoreCase(StrUtil.blankToDefault(firstExperienceEnabled, "N"));
        boolean participating = "Y".equalsIgnoreCase(StrUtil.blankToDefault(participateCommission, "N"));
        if (!experienceOn || !participating) {
            return true;
        }
        return StrUtil.isNotBlank(firstOrderRedPacket)
                && !"Y".equalsIgnoreCase(firstOrderRedPacket.trim());
    }

    /** 红包关掉时跳过校验，避免残留档位行数把保存卡死。 */
    public static List<ShopProductFirstSignRule> prepareReplaceRowsIfRedOn(
            String firstExperienceEnabled, String participateCommission, String firstOrderRedPacket,
            Long productId, String unified, int times, List<ShopProductFirstSignRule> rows) {
        if (!"Y".equals(resolveFirstOrderRedPacket(firstExperienceEnabled, participateCommission,
                firstOrderRedPacket))) {
            return Collections.emptyList();
        }
        return prepareReplaceRows(productId, unified, times, rows);
    }

    /**
     * 校验档位后重排体验序号；抽奖账户缺省：服务商/团长走佣金，会员走余额。
     * 会员显式选佣金时保留，普通用户也可以入账到佣金。
     */
    public static List<ShopProductFirstSignRule> prepareReplaceRows(Long productId, String unified,
                                                                     int times, List<ShopProductFirstSignRule> rows) {
        List<ShopProductFirstSignRule> source = rows == null ? Collections.emptyList() : rows;
        // 空值当统一规则，避免旧数据没填就按分档校验挂掉
        boolean isUnified = !"N".equalsIgnoreCase(unified);
        List<FirstSignRuleValidator.Row> check = source.stream()
                .map(r -> new FirstSignRuleValidator.Row(
                        r.getExperienceSeq() == null ? 0 : r.getExperienceSeq(),
                        r.getSignTimes(), r.getSubsidyRatio(),
                        r.getLotteryAccount(), r.getFallbackAccount(),
                        r.getVoucherRatio(), r.getDailySignTimes()))
                .toList();
        try {
            FirstSignRuleValidator.validate(isUnified, times, check);
        } catch (IllegalArgumentException e) {
            throw new CommonException(e.getMessage());
        }
        List<ShopProductFirstSignRule> prepared = new ArrayList<>(source.size());
        for (int i = 0; i < source.size(); i++) {
            ShopProductFirstSignRule src = source.get(i);
            ShopProductFirstSignRule row = new ShopProductFirstSignRule();
            row.setProductId(productId);
            row.setExperienceSeq(i + 1);
            row.setSignTimes(src.getSignTimes());
            row.setDailySignTimes(FirstSignRuleValidator.normalizeDailySignTimes(src.getDailySignTimes()));
            row.setSubsidyRatio(src.getSubsidyRatio());
            row.setVoucherRatio(src.getVoucherRatio());
            String provider = StrUtil.blankToDefault(src.getLotteryAccountProvider(), LotteryAccountResolver.COMMISSION);
            String leader = StrUtil.blankToDefault(src.getLotteryAccountLeader(), LotteryAccountResolver.COMMISSION);
            String member = StrUtil.blankToDefault(src.getLotteryAccountMember(), LotteryAccountResolver.BALANCE);
            row.setLotteryAccountProvider(provider);
            row.setLotteryAccountLeader(leader);
            row.setLotteryAccountMember(member);
            row.setLotteryAccount(StrUtil.blankToDefault(src.getLotteryAccount(), member));
            row.setFallbackAccount(src.getFallbackAccount());
            row.setSortCode(i + 1);
            prepared.add(row);
        }
        return prepared;
    }

    /** 档位没填的角色账户用商品级默认值顶上。 */
    public static LotteryAccountResolver.RoleAccounts roleAccountsOf(
            ShopProductFirstSignRule slot, LotteryAccountResolver.RoleAccounts fallback) {
        LotteryAccountResolver.RoleAccounts safeFallback = fallback == null
                ? new LotteryAccountResolver.RoleAccounts(null, null, null)
                : fallback;
        if (slot == null) {
            return safeFallback;
        }
        return new LotteryAccountResolver.RoleAccounts(
                StrUtil.blankToDefault(slot.getLotteryAccountProvider(), safeFallback.provider()),
                StrUtil.blankToDefault(slot.getLotteryAccountLeader(), safeFallback.leader()),
                StrUtil.blankToDefault(slot.getLotteryAccountMember(), safeFallback.member()));
    }

    /** 统一规则始终取 seq=1；非统一按体验序号匹配。 */
    public static ShopProductFirstSignRule resolveSlot(String unified, int seq,
                                                       List<ShopProductFirstSignRule> slots) {
        if (slots == null || slots.isEmpty()) {
            return null;
        }
        boolean isUnified = !"N".equalsIgnoreCase(unified);
        int target = isUnified ? 1 : seq;
        for (ShopProductFirstSignRule slot : slots) {
            if (slot != null && Integer.valueOf(target).equals(slot.getExperienceSeq())) {
                return slot;
            }
        }
        // 统一规则对不上 seq 时退化用第一条
        return isUnified ? slots.get(0) : null;
    }
}
