/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.common.exception.CommonException;
import vip.ql.pay.modular.channel.dto.PayRouteResult;
import vip.ql.pay.modular.channel.entity.PayMerchant;
import vip.ql.pay.modular.channel.entity.PayPluginConfig;
import vip.ql.pay.modular.channel.entity.PayRouteMerchant;
import vip.ql.pay.modular.channel.entity.PayRouteMerchantCall;
import vip.ql.pay.modular.channel.entity.PayRouteRule;
import vip.ql.pay.modular.channel.mapper.PayMerchantMapper;
import vip.ql.pay.modular.channel.mapper.PayPluginConfigMapper;
import vip.ql.pay.modular.channel.mapper.PayRouteMerchantCallMapper;
import vip.ql.pay.modular.channel.mapper.PayRouteMerchantMapper;
import vip.ql.pay.modular.channel.mapper.PayRouteRuleMapper;
import vip.ql.pay.modular.channel.support.PayMerchantPicker;
import vip.ql.pay.modular.channel.support.PaySceneCallKeys;
import vip.ql.pay.modular.channel.support.PayMethodPlatformGroups;
import vip.ql.pay.modular.channel.support.PayTimeRuleMatcher;
import vip.ql.pay.modular.order.entity.PayOrder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

/**
 * 精简支付路由：按平台/金额选规则，再按权重选商户
 *
 * @author lyq
 */
@Service
public class PayChannelRoutingService {

    @Resource
    private PayRouteRuleMapper payRouteRuleMapper;

    @Resource
    private PayRouteMerchantMapper payRouteMerchantMapper;

    @Resource
    private PayRouteMerchantCallMapper payRouteMerchantCallMapper;

    @Resource
    private PayMerchantMapper payMerchantMapper;

    @Resource
    private PayPluginConfigMapper payPluginConfigMapper;

    @Resource
    private PayQuotaDayService payQuotaDayService;

    private Supplier<LocalDateTime> nowSupplier = () -> LocalDateTime.now(ZoneId.of("Asia/Shanghai"));

    public PayRouteResult route(PayOrder payOrder, String pluginCodeHint) {
        if (payOrder.getRouteRuleId() != null || payOrder.getPayMerchantId() != null) {
            return routeSnapshot(payOrder, pluginCodeHint);
        }
        String platform = payOrder.getPayPlatform();
        BigDecimal amount = new BigDecimal(payOrder.getOrderAmount());

        List<PayRouteRule> rules = payRouteRuleMapper.selectList(new LambdaQueryWrapper<PayRouteRule>()
                .eq(PayRouteRule::getPayPlatform, platform)
                .eq(PayRouteRule::getStatus, 1)
                .eq(StrUtil.isNotBlank(pluginCodeHint), PayRouteRule::getPluginCode, pluginCodeHint)
                .orderByDesc(PayRouteRule::getPriority));

        PayRouteRule matched = rules.stream()
                .filter(rule -> inAmountRange(amount, rule.getMinAmount(), rule.getMaxAmount()))
                .findFirst()
                .orElse(null);

        PayMerchant merchant;
        String pluginCode;
        BigDecimal feeRate = BigDecimal.ZERO;
        Long ruleId = null;
        if (matched != null) {
            pluginCode = matched.getPluginCode();
            feeRate = matched.getFeeRate() == null ? BigDecimal.ZERO : matched.getFeeRate();
            ruleId = matched.getId();
            merchant = pickMerchantByRule(matched.getId());
            if (merchant == null) {
                merchant = pickMerchantByPlugin(pluginCode);
            }
        } else {
            pluginCode = StrUtil.blankToDefault(pluginCodeHint, defaultPluginCode(platform));
            merchant = pickMerchantByPlugin(pluginCode);
        }
        if (merchant == null) {
            throw new CommonException("未配置可用支付商户，平台：{}", platform);
        }
        PayPluginConfig config = pickPluginConfig(pluginCode);
        if (config == null) {
            throw new CommonException("未配置支付插件参数，插件：{}", pluginCode);
        }
        return PayRouteResult.builder()
                .merchant(merchant)
                .pluginConfig(config)
                .pluginCode(pluginCode)
                .feeRate(feeRate)
                .ruleId(ruleId)
                .payPlatform(platform)
                .build();
    }

    private PayRouteResult routeSnapshot(PayOrder payOrder, String pluginCodeHint) {
        PayRouteRule rule = null;
        if (payOrder.getRouteRuleId() != null) {
            rule = payRouteRuleMapper.selectById(payOrder.getRouteRuleId());
            if (rule == null || !Integer.valueOf(1).equals(rule.getStatus())) {
                throw unavailable();
            }
        }
        if (payOrder.getPayMerchantId() == null) {
            throw unavailable();
        }
        PayMerchant merchant = payMerchantMapper.selectById(payOrder.getPayMerchantId());
        if (merchant == null || !Integer.valueOf(1).equals(merchant.getStatus())) {
            throw unavailable();
        }
        String pluginCode = rule == null
                ? StrUtil.blankToDefault(merchant.getPluginCode(),
                StrUtil.blankToDefault(pluginCodeHint, defaultPluginCode(payOrder.getPayPlatform())))
                : StrUtil.blankToDefault(rule.getPluginCode(), defaultPluginCode(rule.getPayPlatform()));
        PayPluginConfig config = pickPluginConfig(pluginCode);
        if (config == null) {
            throw unavailable();
        }
        return PayRouteResult.builder()
                .merchant(merchant)
                .pluginConfig(config)
                .pluginCode(pluginCode)
                .feeRate(rule == null || rule.getFeeRate() == null ? BigDecimal.ZERO : rule.getFeeRate())
                .ruleId(rule == null ? null : rule.getId())
                .payPlatform(StrUtil.blankToDefault(payOrder.getPayPlatform(),
                        rule == null ? null : rule.getPayPlatform()))
                .build();
    }

    public PayRouteResult routeForMethod(String payMethod, String payScene, BigDecimal amount, String explicitPlatform) {
        return routeForMethod(payMethod, payScene, amount, explicitPlatform, null, null);
    }

    public PayRouteResult routeForMethod(String payMethod, String payScene, BigDecimal amount, String explicitPlatform,
                                         String userCohort, String orderKind) {
        String sceneKey = PaySceneCallKeys.normalize(payScene);
        List<String> candidates = resolveCandidates(payMethod, explicitPlatform);
        if (candidates.isEmpty()) {
            throw unavailable();
        }
        boolean lockedPlatform = StrUtil.isNotBlank(explicitPlatform) || "BALANCE".equals(payMethod);
        List<PayRouteRule> platformRules = listEnabledRules().stream()
                .filter(rule -> candidates.contains(rule.getPayPlatform()))
                .toList();
        LocalDateTime now = nowSupplier.get();
        List<PayRouteRule> eligible = platformRules.stream()
                .filter(rule -> matchScene(rule.getSupportScenes(), payScene))
                .filter(rule -> matchTime(rule, now))
                .filter(rule -> inAmountRange(amount, rule.getMinAmount(), rule.getMaxAmount()))
                .filter(rule -> hasRuleRoom(rule, amount))
                .filter(rule -> matchToken(rule.getUserCohort(), userCohort))
                .filter(rule -> matchToken(rule.getOrderKind(), orderKind))
                .sorted(Comparator.comparing((PayRouteRule rule) -> nvlPriority(rule.getPriority())).reversed()
                        .thenComparingInt(this::specificity)
                        .thenComparing(rule -> rule.getId() == null ? 0L : rule.getId()))
                .toList();
        for (PayRouteRule rule : eligible) {
            PayRouteResult hit = tryRule(rule, amount, sceneKey);
            if (hit != null) {
                return hit;
            }
        }
        if (platformRules.isEmpty()) {
            PayRouteResult fallback = lockedPlatform
                    ? pluginFallback(candidates.get(0), amount)
                    : officialFallback(payMethod, amount);
            if (fallback != null) {
                return fallback;
            }
        }
        throw unavailable();
    }

    /**
     * 只判断这个金额能不能轮询到商户，不增加轮询次数。收银台用来决定要不要露出微信、支付宝。
     */
    public boolean hasRoutableMerchant(String payMethod, String payScene, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0 || StrUtil.isBlank(payMethod)) {
            return false;
        }
        List<String> candidates = resolveCandidates(payMethod, null);
        if (candidates.isEmpty()) {
            return false;
        }
        boolean lockedPlatform = "BALANCE".equalsIgnoreCase(payMethod);
        List<PayRouteRule> platformRules = listEnabledRules().stream()
                .filter(rule -> candidates.contains(rule.getPayPlatform()))
                .toList();
        String sceneKey = PaySceneCallKeys.normalize(payScene);
        LocalDateTime now = nowSupplier.get();
        List<PayRouteRule> eligible = platformRules.stream()
                .filter(rule -> matchScene(rule.getSupportScenes(), payScene))
                .filter(rule -> matchTime(rule, now))
                .filter(rule -> inAmountRange(amount, rule.getMinAmount(), rule.getMaxAmount()))
                .filter(rule -> hasRuleRoom(rule, amount))
                .sorted(Comparator.comparing((PayRouteRule rule) -> nvlPriority(rule.getPriority())).reversed()
                        .thenComparingInt(this::specificity)
                        .thenComparing(rule -> rule.getId() == null ? 0L : rule.getId()))
                .toList();
        for (PayRouteRule rule : eligible) {
            if (ruleHasMerchant(rule, amount, sceneKey)) {
                return true;
            }
        }
        if (!platformRules.isEmpty()) {
            return false;
        }
        return lockedPlatform
                ? pluginHasMerchant(candidates.get(0), amount)
                : officialHasMerchant(payMethod, amount);
    }

    public PayPluginConfig requireConfig(String pluginCode) {
        PayPluginConfig config = pickPluginConfig(pluginCode);
        if (config == null) {
            throw new CommonException("未配置支付插件参数，插件：{}", pluginCode);
        }
        return config;
    }

    public String configJson(PayPluginConfig config) {
        return StrUtil.blankToDefault(config.getPluginConfig(), "{}");
    }

    public JSONObject parseConfig(PayPluginConfig config) {
        return JSONUtil.parseObj(configJson(config));
    }

    private boolean inAmountRange(BigDecimal amount, BigDecimal min, BigDecimal max) {
        if (min != null && amount.compareTo(min) < 0) {
            return false;
        }
        return max == null || amount.compareTo(max) <= 0;
    }

    private PayMerchant pickMerchantByRule(Long ruleId) {
        List<PayRouteMerchant> links = payRouteMerchantMapper.selectList(new LambdaQueryWrapper<PayRouteMerchant>()
                .eq(PayRouteMerchant::getRuleId, ruleId)
                .eq(PayRouteMerchant::getStatus, 1));
        if (links.isEmpty()) {
            return null;
        }
        PayRouteMerchant picked = weightedPick(links, item -> item.getWeight() == null ? 1 : item.getWeight());
        return payMerchantMapper.selectById(picked.getMerchantId());
    }

    private PayMerchant pickMerchantByPlugin(String pluginCode) {
        List<PayMerchant> merchants = payMerchantMapper.selectList(new LambdaQueryWrapper<PayMerchant>()
                .eq(PayMerchant::getPluginCode, pluginCode)
                .eq(PayMerchant::getStatus, 1));
        if (merchants.isEmpty()) {
            return null;
        }
        merchants.sort(Comparator.comparing((PayMerchant m) -> m.getWeight() == null ? 0 : m.getWeight()).reversed());
        return weightedPick(merchants, item -> item.getWeight() == null ? 1 : item.getWeight());
    }

    private PayPluginConfig pickPluginConfig(String pluginCode) {
        List<PayPluginConfig> configs = payPluginConfigMapper.selectList(new LambdaQueryWrapper<PayPluginConfig>()
                .eq(PayPluginConfig::getPluginCode, pluginCode)
                .eq(PayPluginConfig::getStatus, 1)
                .orderByDesc(PayPluginConfig::getWeight));
        return configs.isEmpty() ? null : configs.get(0);
    }

    private String defaultPluginCode(String platform) {
        if (platform == null) {
            return "";
        }
        return switch (platform) {
            case "LESHUA_WX", "LESHUA_ALI" -> "LESHUA";
            case "SAOMAFU", "SAOMAFU_ALI" -> "SAOMAFU";
            case "FAST_MONEY", "FAST_ALIPAY", "QUICK_PAY" -> "FASTMONEY";
            case "ZJZF" -> "ZJZF";
            case "CHINAUMS", "CHINAUMS_YSF" -> "CHINAUMS";
            case "JOINPAY", "JOINPAY_WX", "JOINPAY_ALI" -> "JOINPAY";
            default -> platform;
        };
    }

    private <T> T weightedPick(List<T> list, ToIntFunction<T> weightFn) {
        int total = list.stream().mapToInt(item -> Math.max(weightFn.applyAsInt(item), 1)).sum();
        int r = ThreadLocalRandom.current().nextInt(Math.max(total, 1));
        int acc = 0;
        for (T item : list) {
            acc += Math.max(weightFn.applyAsInt(item), 1);
            if (r < acc) {
                return item;
            }
        }
        return list.get(0);
    }

    private List<String> resolveCandidates(String payMethod, String explicitPlatform) {
        if (StrUtil.isNotBlank(explicitPlatform)) {
            return List.of(explicitPlatform);
        }
        return PayMethodPlatformGroups.platformsOf(payMethod);
    }

    private List<PayRouteRule> listEnabledRules() {
        return payRouteRuleMapper.selectList(new LambdaQueryWrapper<PayRouteRule>()
                .eq(PayRouteRule::getStatus, 1));
    }

    private PayRouteResult tryRule(PayRouteRule rule, BigDecimal amount, String sceneKey) {
        List<PayRouteMerchant> links = payRouteMerchantMapper.selectList(new LambdaQueryWrapper<PayRouteMerchant>()
                .eq(PayRouteMerchant::getRuleId, rule.getId())
                .eq(PayRouteMerchant::getStatus, 1));
        List<PayRouteMerchant> eligible = links.stream()
                .filter(link -> rule.getId().equals(link.getRuleId()))
                .filter(link -> Integer.valueOf(1).equals(link.getStatus()))
                .filter(link -> merchantEligible(link, amount))
                .toList();
        overlaySceneCounts(eligible, sceneKey);
        PayRouteMerchant picked = PayMerchantPicker.pick(eligible, rule.getRouteStrategy());
        if (picked == null) {
            return null;
        }
        PayMerchant merchant = payMerchantMapper.selectById(picked.getMerchantId());
        if (merchant == null) {
            return null;
        }
        String pluginCode = StrUtil.blankToDefault(rule.getPluginCode(), defaultPluginCode(rule.getPayPlatform()));
        PayPluginConfig config = pickPluginConfig(pluginCode);
        if (config == null) {
            return null;
        }
        int rows = payRouteMerchantCallMapper.incrementSceneCall(
                IdWorker.getId(), tenantId(picked.getTenantId()), picked.getId(), sceneKey);
        if (rows <= 0) {
            throw unavailable();
        }
        return PayRouteResult.builder()
                .merchant(merchant)
                .pluginConfig(config)
                .pluginCode(pluginCode)
                .feeRate(rule.getFeeRate() == null ? BigDecimal.ZERO : rule.getFeeRate())
                .ruleId(rule.getId())
                .payPlatform(rule.getPayPlatform())
                .build();
    }

    private void overlaySceneCounts(List<PayRouteMerchant> eligible, String sceneKey) {
        for (PayRouteMerchant link : eligible) {
            link.setCallCount(0L);
        }
        List<Long> ids = eligible.stream().map(PayRouteMerchant::getId).filter(Objects::nonNull).toList();
        if (ids.isEmpty()) {
            return;
        }
        List<PayRouteMerchantCall> rows = payRouteMerchantCallMapper.selectByRouteMerchantIdsAndScene(ids, sceneKey);
        if (rows == null || rows.isEmpty()) {
            return;
        }
        Map<Long, Long> counts = new HashMap<>();
        for (PayRouteMerchantCall row : rows) {
            if (row.getRouteMerchantId() != null) {
                counts.put(row.getRouteMerchantId(), row.getCallCount() == null ? 0L : row.getCallCount());
            }
        }
        for (PayRouteMerchant link : eligible) {
            Long count = counts.get(link.getId());
            if (count != null) {
                link.setCallCount(count);
            }
        }
    }

    /** 与 tryRule 同一套商户条件，但不写轮询次数。 */
    private boolean ruleHasMerchant(PayRouteRule rule, BigDecimal amount, String sceneKey) {
        List<PayRouteMerchant> links = payRouteMerchantMapper.selectList(new LambdaQueryWrapper<PayRouteMerchant>()
                .eq(PayRouteMerchant::getRuleId, rule.getId())
                .eq(PayRouteMerchant::getStatus, 1));
        List<PayRouteMerchant> eligible = links.stream()
                .filter(link -> rule.getId().equals(link.getRuleId()))
                .filter(link -> Integer.valueOf(1).equals(link.getStatus()))
                .filter(link -> merchantEligible(link, amount))
                .toList();
        overlaySceneCounts(eligible, sceneKey);
        PayRouteMerchant picked = PayMerchantPicker.pick(eligible, rule.getRouteStrategy());
        if (picked == null) {
            return false;
        }
        PayMerchant merchant = payMerchantMapper.selectById(picked.getMerchantId());
        if (merchant == null) {
            return false;
        }
        String pluginCode = StrUtil.blankToDefault(rule.getPluginCode(), defaultPluginCode(rule.getPayPlatform()));
        return pickPluginConfig(pluginCode) != null;
    }

    private boolean officialHasMerchant(String payMethod, BigDecimal amount) {
        String platform = switch (payMethod == null ? "" : payMethod) {
            case "WECHAT" -> "WXPAY";
            case "ALIPAY" -> "ALIPAY";
            default -> null;
        };
        return platform != null && pluginHasMerchant(platform, amount);
    }

    private boolean pluginHasMerchant(String platform, BigDecimal amount) {
        String pluginCode = defaultPluginCode(platform);
        boolean any = payMerchantMapper.selectList(new LambdaQueryWrapper<PayMerchant>()
                        .eq(PayMerchant::getPluginCode, pluginCode)
                        .eq(PayMerchant::getStatus, 1))
                .stream()
                .filter(merchant -> pluginCode.equals(merchant.getPluginCode()))
                .filter(merchant -> Integer.valueOf(1).equals(merchant.getStatus()))
                .filter(merchant -> inAmountRange(amount, merchant.getMinAmount(), merchant.getMaxAmount()))
                .anyMatch(merchant -> payQuotaDayService.hasRoom(tenantId(merchant.getTenantId()),
                        PayQuotaDayService.MERCHANT, merchant.getId(), merchant.getDailyQuota(), amount));
        return any && pickPluginConfig(pluginCode) != null;
    }

    private boolean merchantEligible(PayRouteMerchant link, BigDecimal amount) {
        PayMerchant merchant = payMerchantMapper.selectById(link.getMerchantId());
        if (merchant == null || !Integer.valueOf(1).equals(merchant.getStatus())) {
            return false;
        }
        if (!inAmountRange(amount, merchant.getMinAmount(), merchant.getMaxAmount())) {
            return false;
        }
        return payQuotaDayService.hasRoom(tenantId(merchant.getTenantId()), PayQuotaDayService.MERCHANT,
                merchant.getId(), merchant.getDailyQuota(), amount);
    }

    private boolean hasRuleRoom(PayRouteRule rule, BigDecimal amount) {
        return payQuotaDayService.hasRoom(tenantId(rule.getTenantId()), PayQuotaDayService.RULE,
                rule.getId(), rule.getDailyQuota(), amount);
    }

    private boolean matchTime(PayRouteRule rule, LocalDateTime now) {
        Integer type = rule.getTimeRuleType() == null ? 1 : rule.getTimeRuleType();
        return PayTimeRuleMatcher.matches(type, rule.getStartTime(), rule.getEndTime(), rule.getWeekdays(), now);
    }

    private boolean matchToken(String ruleToken, String requestToken) {
        if (StrUtil.isBlank(ruleToken)) {
            return true;
        }
        return StrUtil.isNotBlank(requestToken) && ruleToken.equalsIgnoreCase(requestToken.trim());
    }

    /** 已填条件越少，值越大，同优先级时排在后面。 */
    private int specificity(PayRouteRule rule) {
        int blank = 0;
        if (StrUtil.isBlank(rule.getUserCohort())) {
            blank++;
        }
        if (StrUtil.isBlank(rule.getOrderKind())) {
            blank++;
        }
        return blank;
    }

    private boolean matchScene(String supportScenes, String payScene) {
        if (StrUtil.isBlank(supportScenes)) {
            return true;
        }
        JSONArray arr = JSONUtil.parseArray(supportScenes);
        if (arr == null || arr.isEmpty()) {
            return true;
        }
        return StrUtil.isNotBlank(payScene) && arr.contains(payScene);
    }

    private PayRouteResult officialFallback(String payMethod, BigDecimal amount) {
        String platform = switch (payMethod == null ? "" : payMethod) {
            case "WECHAT" -> "WXPAY";
            case "ALIPAY" -> "ALIPAY";
            default -> null;
        };
        if (platform == null) {
            return null;
        }
        return pluginFallback(platform, amount);
    }

    private PayRouteResult pluginFallback(String platform, BigDecimal amount) {
        String pluginCode = defaultPluginCode(platform);
        List<PayMerchant> eligible = payMerchantMapper.selectList(new LambdaQueryWrapper<PayMerchant>()
                        .eq(PayMerchant::getPluginCode, pluginCode)
                        .eq(PayMerchant::getStatus, 1))
                .stream()
                .filter(merchant -> pluginCode.equals(merchant.getPluginCode()))
                .filter(merchant -> Integer.valueOf(1).equals(merchant.getStatus()))
                .filter(merchant -> inAmountRange(amount, merchant.getMinAmount(), merchant.getMaxAmount()))
                .filter(merchant -> payQuotaDayService.hasRoom(tenantId(merchant.getTenantId()),
                        PayQuotaDayService.MERCHANT, merchant.getId(), merchant.getDailyQuota(), amount))
                .toList();
        if (eligible.isEmpty()) {
            return null;
        }
        PayMerchant merchant = weightedPick(eligible, item -> item.getWeight() == null ? 1 : item.getWeight());
        PayPluginConfig config = pickPluginConfig(pluginCode);
        if (config == null) {
            return null;
        }
        return PayRouteResult.builder()
                .merchant(merchant)
                .pluginConfig(config)
                .pluginCode(pluginCode)
                .feeRate(BigDecimal.ZERO)
                .payPlatform(platform)
                .build();
    }

    private int nvlPriority(Integer priority) {
        return priority == null ? 0 : priority;
    }

    private String tenantId(String tenantId) {
        return StrUtil.blankToDefault(tenantId, "-1");
    }

    private CommonException unavailable() {
        return new CommonException("当前支付通道暂不可用");
    }
}
