/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.pay.modular.channel.entity.PayMerchant;
import vip.ql.pay.modular.channel.entity.PayRouteMerchant;
import vip.ql.pay.modular.channel.entity.PayRouteRule;
import vip.ql.pay.modular.channel.enums.PayTimeRuleTypeEnum;
import vip.ql.pay.modular.channel.mapper.PayMerchantMapper;
import vip.ql.pay.modular.channel.mapper.PayRouteMerchantMapper;
import vip.ql.pay.modular.channel.mapper.PayRouteRuleMapper;
import vip.ql.pay.modular.channel.service.PayChannelConfigService;
import vip.ql.pay.modular.channel.support.PayChannelQuotaGuard;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 支付通道配置保存实现
 */
@Service
public class PayChannelConfigServiceImpl implements PayChannelConfigService {

    @Resource
    private PayMerchantMapper payMerchantMapper;

    @Resource
    private PayRouteRuleMapper payRouteRuleMapper;

    @Resource
    private PayRouteMerchantMapper payRouteMerchantMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveMerchant(PayMerchant merchant) {
        if (merchant.getId() == null) {
            merchant.setId(IdWorker.getId());
            if (merchant.getStatus() == null) {
                merchant.setStatus(1);
            }
            lockRelatedRouteRules(merchant.getId());
            payMerchantMapper.insert(merchant);
        } else {
            lockRelatedRouteRules(merchant.getId());
            payMerchantMapper.updateById(merchant);
        }
        PayMerchant persistedMerchant = payMerchantMapper.selectById(merchant.getId());
        assertMerchantQuotaForMerchant(persistedMerchant);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRoute(PayRouteRule rule) {
        if (rule.getFeeRate() == null) {
            rule.setFeeRate(BigDecimal.ZERO);
        }
        if (rule.getFeeRate().compareTo(BigDecimal.ZERO) < 0
                || rule.getFeeRate().compareTo(new BigDecimal("100")) > 0) {
            throw new CommonException("手续费率需在 0~100 之间（百分数）");
        }
        rule.setUserCohort(normalizeToken(rule.getUserCohort(), Set.of("NEW", "OLD"), "适用用户只能是新用户或老用户"));
        rule.setOrderKind(normalizeToken(rule.getOrderKind(), Set.of("EXPERIENCE", "NORMAL"), "适用订单只能是体验单或非体验单"));
        validateTimeRule(rule);
        if (rule.getId() == null) {
            rule.setId(IdWorker.getId());
            if (rule.getStatus() == null) {
                rule.setStatus(1);
            }
            payRouteRuleMapper.insert(rule);
        } else {
            lockRouteRule(rule.getId());
            payRouteRuleMapper.updateById(rule);
        }
        if (rule.getMerchantIds() != null) {
            syncRouteMerchants(rule);
        }
        assertMerchantQuotaForRule(rule.getId(), null, null, false);
    }

    /** 按勾选结果启用规则商户。未勾选的已有关联改为禁用，避免选通道时还命中。 */
    private void syncRouteMerchants(PayRouteRule rule) {
        List<Long> wanted = rule.getMerchantIds().stream().filter(id -> id != null).distinct().toList();
        List<PayMerchant> merchants = wanted.isEmpty() ? List.of() : payMerchantMapper.selectBatchIds(wanted);
        if (merchants.size() != wanted.size()) {
            throw new CommonException("选择的商户不存在");
        }
        for (PayMerchant merchant : merchants) {
            if (!StrUtil.equals(merchant.getPluginCode(), rule.getPluginCode())) {
                throw new CommonException("商户与支付插件不一致：{}", merchant.getMchName());
            }
        }
        Map<Long, PayMerchant> merchantMap = merchants.stream()
                .collect(Collectors.toMap(PayMerchant::getId, Function.identity()));
        List<PayRouteMerchant> existing = payRouteMerchantMapper.selectList(new LambdaQueryWrapper<PayRouteMerchant>()
                .eq(PayRouteMerchant::getRuleId, rule.getId()));
        Map<Long, PayRouteMerchant> byMerchant = existing.stream()
                .filter(link -> link.getMerchantId() != null)
                .collect(Collectors.toMap(PayRouteMerchant::getMerchantId, Function.identity(), (left, right) -> left));
        Set<Long> wantedSet = new HashSet<>(wanted);
        for (Long merchantId : wanted) {
            PayRouteMerchant link = byMerchant.get(merchantId);
            if (link == null) {
                PayMerchant merchant = merchantMap.get(merchantId);
                PayRouteMerchant created = new PayRouteMerchant();
                created.setId(IdWorker.getId());
                created.setTenantId(StrUtil.blankToDefault(rule.getTenantId(), "-1"));
                created.setRuleId(rule.getId());
                created.setMerchantId(merchantId);
                created.setWeight(merchant.getWeight() == null ? 100 : merchant.getWeight());
                created.setStatus(1);
                created.setCallCount(0L);
                payRouteMerchantMapper.insert(created);
                continue;
            }
            if (!Integer.valueOf(1).equals(link.getStatus())) {
                link.setStatus(1);
                payRouteMerchantMapper.updateById(link);
            }
        }
        for (PayRouteMerchant link : existing) {
            if (link.getMerchantId() != null && !wantedSet.contains(link.getMerchantId())
                    && Integer.valueOf(1).equals(link.getStatus())) {
                link.setStatus(0);
                payRouteMerchantMapper.updateById(link);
            }
        }
    }

    private String normalizeToken(String raw, Set<String> allowed, String message) {
        if (StrUtil.isBlank(raw)) {
            return null;
        }
        String token = raw.trim().toUpperCase();
        if (!allowed.contains(token)) {
            throw new CommonException(message);
        }
        return token;
    }

    private void lockRelatedRouteRules(Long merchantId) {
        List<Long> ruleIds = payRouteMerchantMapper.selectList(new LambdaQueryWrapper<PayRouteMerchant>()
                        .eq(PayRouteMerchant::getMerchantId, merchantId))
                .stream()
                .map(PayRouteMerchant::getRuleId)
                .distinct()
                .sorted()
                .toList();
        if (ruleIds.isEmpty()) {
            return;
        }
        payRouteRuleMapper.selectList(new LambdaQueryWrapper<PayRouteRule>()
                .in(PayRouteRule::getId, ruleIds)
                .orderByAsc(PayRouteRule::getId)
                .last("FOR UPDATE"));
    }

    private PayRouteRule lockRouteRule(Long ruleId) {
        return payRouteRuleMapper.selectOne(new LambdaQueryWrapper<PayRouteRule>()
                .eq(PayRouteRule::getId, ruleId)
                .last("FOR UPDATE"));
    }

    private void assertMerchantQuotaForMerchant(PayMerchant savedMerchant) {
        List<PayRouteMerchant> links = payRouteMerchantMapper.selectList(new LambdaQueryWrapper<PayRouteMerchant>()
                .eq(PayRouteMerchant::getMerchantId, savedMerchant.getId())
                .eq(PayRouteMerchant::getStatus, 1));
        for (PayRouteMerchant link : links) {
            assertMerchantQuotaForRule(link.getRuleId(), savedMerchant.getId(), savedMerchant, true);
        }
    }

    private void assertMerchantQuotaForRule(Long ruleId, Long overrideMerchantId,
                                            PayMerchant overrideMerchant, boolean enabledOnly) {
        PayRouteRule savedRule = lockRouteRule(ruleId);
        if (savedRule == null || (enabledOnly && !Integer.valueOf(1).equals(savedRule.getStatus()))) {
            return;
        }
        List<PayRouteMerchant> links = payRouteMerchantMapper.selectList(new LambdaQueryWrapper<PayRouteMerchant>()
                .eq(PayRouteMerchant::getRuleId, savedRule.getId())
                .eq(PayRouteMerchant::getStatus, 1));
        List<BigDecimal> quotas = new ArrayList<>();
        for (PayRouteMerchant link : links) {
            PayMerchant merchant = resolveMerchant(link.getMerchantId(), overrideMerchantId, overrideMerchant);
            if (merchant != null && Integer.valueOf(1).equals(merchant.getStatus())) {
                quotas.add(merchant.getDailyQuota());
            }
        }
        PayChannelQuotaGuard.assertMerchantSum(savedRule.getDailyQuota(), quotas);
    }

    private PayMerchant resolveMerchant(Long merchantId, Long overrideMerchantId, PayMerchant overrideMerchant) {
        if (overrideMerchantId != null && overrideMerchantId.equals(merchantId)) {
            return overrideMerchant;
        }
        return payMerchantMapper.selectById(merchantId);
    }

    private void validateTimeRule(PayRouteRule rule) {
        PayTimeRuleTypeEnum type = PayTimeRuleTypeEnum.of(rule.getTimeRuleType());
        if (type == null) {
            type = PayTimeRuleTypeEnum.FULL_DAY;
        }
        if (type == PayTimeRuleTypeEnum.SPECIFIC_TIME || type == PayTimeRuleTypeEnum.WORK_DAY_SPECIFIC) {
            if (rule.getStartTime() == null) {
                throw new CommonException("指定时段规则需填写开始时间");
            }
            if (rule.getEndTime() == null) {
                throw new CommonException("指定时段规则需填写结束时间");
            }
        }
        if (type == PayTimeRuleTypeEnum.WORK_DAY || type == PayTimeRuleTypeEnum.WORK_DAY_SPECIFIC) {
            if (StrUtil.isBlank(rule.getWeekdays())) {
                throw new CommonException("工作日规则需至少选择一个工作日");
            }
        }
    }

    static PayMerchant mergeMerchantForQuotaValidation(PayMerchant persisted, PayMerchant request) {
        if (persisted == null) {
            return request;
        }
        if (request.getStatus() != null) {
            persisted.setStatus(request.getStatus());
        }
        if (request.getDailyQuota() != null) {
            persisted.setDailyQuota(request.getDailyQuota());
        }
        return persisted;
    }
}
