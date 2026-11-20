/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.packagesign.support;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.finance.modular.rule.result.FinanceRedPacketRulesResult;
import vip.ql.member.api.param.MemberSignInCreditParam;
import vip.ql.member.api.param.MemberSignInRewardQueryParam;
import vip.ql.member.api.result.MemberSignInRewardLogResult;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.manage.entity.ShopOrder;
import vip.ql.signin.api.SignInSupport;
import vip.ql.signin.api.result.SignInChanceDrawRecordResult;
import vip.ql.signin.api.result.SignInRules;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;
import vip.ql.signin.modular.packagesign.service.MemberFirstOrderSignService;
import vip.ql.signin.modular.packagesign.support.feign.FinanceSignInSupportFeign;
import vip.ql.signin.modular.packagesign.support.feign.MemberSignInSupportFeign;
import vip.ql.signin.modular.userdraw.service.MemberSignInUserDrawService;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 签到红包对会员/财务/订单的依赖适配（会员/财务经 Feign 调 biz；订单号经 OrderApi）。
 *
 * @author lyq
 */
@Service
public class SignInSupportImpl implements SignInSupport {

    @Resource
    private FinanceSignInSupportFeign financeSignInSupportFeign;

    @Resource
    private MemberFirstOrderSignService memberFirstOrderSignService;
    @Resource
    private MemberSignInSupportFeign memberSignInSupportFeign;
    @Resource
    private OrderApi orderApi;
    @Resource
    private MemberSignInUserDrawService memberSignInUserDrawService;

    /**
     * 财务红包规则转签到规则；财务没配则返回空对象，发放侧走默认 93%/24 次。
     */
    @Override
    public SignInRules getRules() {
        FinanceRedPacketRulesResult src = financeSignInSupportFeign.getRedPacketRules();
        SignInRules rules = new SignInRules();
        if (src == null) {
            return rules;
        }
        rules.setDailySignLimit(src.getDailySignLimit());
        rules.setDefaultBalanceRatio(src.getDefaultBalanceRatio());
        rules.setDefaultVoucherRatio(src.getDefaultVoucherRatio());
        rules.setDefaultSignTimes(src.getDefaultSignTimes());
        rules.setLastDayPayoutRemain(src.getLastDayPayoutRemain());
        rules.setOneClickButtonText(src.getOneClickButtonText());
        rules.setOneClickUseTodayRemaining(src.getOneClickUseTodayRemaining());
        rules.setOneClickBatchCount(src.getOneClickBatchCount());
        rules.setOneClickMember(src.getOneClickMember());
        rules.setOneClickPromoter(src.getOneClickPromoter());
        rules.setOneClickStation(src.getOneClickStation());
        if (src.getLotteryTiers() != null) {
            rules.setLotteryTiers(src.getLotteryTiers().stream().map(t -> {
                SignInRules.LotteryTier tier = new SignInRules.LotteryTier();
                tier.setMultiplier(t.getMultiplier());
                tier.setWeight(t.getWeight());
                return tier;
            }).collect(Collectors.toList()));
        }
        if (src.getDynamicRules() != null) {
            rules.setDynamicRules(src.getDynamicRules().stream().map(r -> {
                SignInRules.DynamicRule rule = new SignInRules.DynamicRule();
                rule.setType(r.getType());
                rule.setDays(r.getDays());
                rule.setExtraSignTimes(r.getExtraSignTimes());
                rule.setEnabled(r.getEnabled());
                return rule;
            }).collect(Collectors.toList()));
        }
        return rules;
    }

    @Override
    public long countRewardLogs(Long userId, Long orderId, Date fromInclusive, Date toInclusive) {
        MemberSignInRewardQueryParam param = new MemberSignInRewardQueryParam();
        param.setUserId(userId);
        param.setOrderId(orderId);
        param.setFromInclusive(fromInclusive);
        param.setToInclusive(toInclusive);
        return memberSignInSupportFeign.countRewardLogs(param);
    }

    @Override
    public Map<Long, Long> countRewardLogsByOrderIds(
            Long userId, Collection<Long> orderIds, Date fromInclusive, Date toInclusive) {
        if (CollUtil.isEmpty(orderIds)) {
            return Map.of();
        }
        MemberSignInRewardQueryParam param = new MemberSignInRewardQueryParam();
        param.setUserId(userId);
        param.setOrderIds(orderIds.stream().filter(Objects::nonNull).toList());
        param.setFromInclusive(fromInclusive);
        param.setToInclusive(toInclusive);
        Map<Long, Long> result = memberSignInSupportFeign.countRewardLogsByOrderIds(param);
        if (result == null) {
            return Map.of();
        }
        return result;
    }

    @Override
    public long countRewardLogsByPackageId(Long userId, Long signPackageId, Date fromInclusive, Date toInclusive) {
        MemberSignInRewardQueryParam param = new MemberSignInRewardQueryParam();
        param.setUserId(userId);
        param.setSignPackageId(signPackageId);
        param.setFromInclusive(fromInclusive);
        param.setToInclusive(toInclusive);
        return memberSignInSupportFeign.countRewardLogsByPackageId(param);
    }

    @Override
    public Map<Long, Long> countRewardLogsByPackageIds(
            Long userId, Collection<Long> signPackageIds, Date fromInclusive, Date toInclusive) {
        if (CollUtil.isEmpty(signPackageIds)) {
            return Map.of();
        }
        MemberSignInRewardQueryParam param = new MemberSignInRewardQueryParam();
        param.setUserId(userId);
        param.setSignPackageIds(signPackageIds.stream().filter(Objects::nonNull).toList());
        param.setFromInclusive(fromInclusive);
        param.setToInclusive(toInclusive);
        Map<Long, Long> result = memberSignInSupportFeign.countRewardLogsByPackageIds(param);
        if (result == null) {
            return Map.of();
        }
        return result;
    }

    @Override
    public List<SignInChanceDrawRecordResult> listRewardLogs(Long userId, Long orderId) {
        return listRewardLogs(userId, orderId, null);
    }

    @Override
    public List<SignInChanceDrawRecordResult> listRewardLogs(Long userId, Long orderId, Long signPackageId) {
        MemberSignInRewardQueryParam param = new MemberSignInRewardQueryParam();
        param.setUserId(userId);
        param.setOrderId(orderId);
        param.setSignPackageId(signPackageId);
        return CollUtil.emptyIfNull(memberSignInSupportFeign.listRewardLogs(param)).stream()
                .map(this::toDrawRecord)
                .collect(Collectors.toList());
    }

    /** 抽奖入余额账户。 */
    @Override
    public void creditBalance(Long userId, BigDecimal amount, Long orderId, String orderNo, Long signPackageId) {
        MemberSignInCreditParam param = new MemberSignInCreditParam();
        param.setUserId(userId);
        param.setAmount(amount);
        param.setOrderId(orderId);
        param.setOrderNo(orderNo);
        param.setSignPackageId(signPackageId);
        param.setBizId(signInBalanceBizId(userId, signPackageId));
        memberSignInSupportFeign.creditRewardBalance(param);
    }

    /** 第 N 次抽取对应一个键。超时重放命中同一 signedTimes，不再加钱。 */
    private String signInBalanceBizId(Long userId, Long signPackageId) {
        if (userId == null || signPackageId == null || memberFirstOrderSignService == null) {
            return null;
        }
        MemberFirstOrderSign sign = memberFirstOrderSignService.getById(signPackageId);
        int seq = sign == null || sign.getSignedTimes() == null ? 0 : sign.getSignedTimes();
        return "signin:" + userId + ":" + signPackageId + ":" + seq;
    }

    @Override
    public void creditRewardSubsidy(Long userId, BigDecimal amount, Long orderId, String orderNo, Long signPackageId) {
        MemberSignInCreditParam param = new MemberSignInCreditParam();
        param.setUserId(userId);
        param.setAmount(amount);
        param.setOrderId(orderId);
        param.setOrderNo(orderNo);
        param.setSignPackageId(signPackageId);
        param.setBizId(signInBalanceBizId(userId, signPackageId));
        memberSignInSupportFeign.creditRewardSubsidy(param);
    }

    @Override
    public void creditRewardCommission(Long userId, BigDecimal amount, Long orderId, String orderNo,
                                       Long signPackageId, Long productId, String identityTagSnapshot,
                                       Integer experienceSeq) {
        MemberSignInCreditParam param = new MemberSignInCreditParam();
        param.setUserId(userId);
        param.setAmount(amount);
        param.setOrderId(orderId);
        param.setOrderNo(orderNo);
        param.setSignPackageId(signPackageId);
        param.setProductId(productId);
        param.setIdentityTagSnapshot(identityTagSnapshot);
        param.setExperienceSeq(experienceSeq);
        param.setBizId(signInBalanceBizId(userId, signPackageId));
        memberSignInSupportFeign.creditRewardCommission(param);
    }

    /**
     * @deprecated 签到不再入账抵扣券；保留空实现避免误调。
     */
    @Deprecated
    @Override
    public void creditVoucher(Long userId, BigDecimal amount) {
        // no-op：抵扣券改由订单 timeBasis 一次性发放
    }

    @Override
    public String findRoleCodesJson(Long userId) {
        return memberSignInSupportFeign.findRoleCodesJson(userId);
    }

    @Override
    public String findOneClickOverride(Long userId) {
        return memberSignInUserDrawService.findOneClickOverride(userId);
    }

    @Override
    public String findOrderNo(Long orderId) {
        ShopOrder order = orderApi.getById(orderId);
        return order == null ? null : order.getOrderNo();
    }

    @Override
    public Map<Long, String> findOrderNos(Collection<Long> orderIds) {
        if (CollUtil.isEmpty(orderIds)) {
            return Map.of();
        }
        Map<Long, String> result = new HashMap<>();
        for (ShopOrder order : CollUtil.emptyIfNull(orderApi.listByIds(orderIds.stream().filter(Objects::nonNull).toList()))) {
            if (order != null && order.getId() != null) {
                result.put(order.getId(), order.getOrderNo());
            }
        }
        return result;
    }

    private SignInChanceDrawRecordResult toDrawRecord(MemberSignInRewardLogResult log) {
        SignInChanceDrawRecordResult result = new SignInChanceDrawRecordResult();
        if (log == null) {
            return result;
        }
        result.setId(log.getId());
        result.setAmount(log.getAmount());
        result.setCreateTime(log.getCreateTime());
        result.setDescription(log.getDescription());
        result.setAccount(log.getAccount());
        result.setSignedTimes(log.getSignedTimes());
        result.setTotalSignTimes(log.getTotalSignTimes());
        return result;
    }

    private Long parseLong(String value) {
        if (StrUtil.isBlank(value)) {
            return null;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
