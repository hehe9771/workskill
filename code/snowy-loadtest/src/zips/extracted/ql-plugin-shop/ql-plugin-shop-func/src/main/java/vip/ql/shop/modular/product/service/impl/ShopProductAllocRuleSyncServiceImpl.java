/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.biz.modular.investment.api.MallSyncRoleApi;
import vip.ql.biz.modular.investment.entity.BizAllocationRule;
import vip.ql.biz.modular.investment.entity.BizAllocationRuleItem;
import vip.ql.biz.modular.investment.mapper.BizAllocationRuleItemMapper;
import vip.ql.biz.modular.investment.mapper.BizAllocationRuleMapper;
import vip.ql.biz.modular.investment.dto.MallSyncRoleSpec;
import vip.ql.biz.modular.investment.support.AllocationRuleQuerySupport;
import vip.ql.biz.modular.investment.support.PercentDiffSupport;
import vip.ql.common.exception.CommonException;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.business.entity.ShopProductAllocRule;
import vip.ql.shop.modular.product.entity.ShopProduct;
import vip.ql.shop.modular.product.service.ShopProductAllocRuleSyncService;
import vip.ql.shop.modular.product.util.ShopProductPurchaseSceneHelper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 招商中心 biz_allocation_rule_item → shop_product_alloc_rule 同步
 *
 * @author lyq
 */
@Slf4j
@Service
public class ShopProductAllocRuleSyncServiceImpl implements ShopProductAllocRuleSyncService {

    private static final String ORDER_FIRST = "FIRST";
    private static final String ORDER_REPURCHASE = "REPURCHASE";
    private static final String ORDER_ANY = "ANY";

    @Resource
    private BizAllocationRuleItemMapper bizAllocationRuleItemMapper;

    @Resource
    private MallSyncRoleApi mallSyncRoleApi;

    @Resource
    private BizAllocationRuleMapper bizAllocationRuleMapper;

    @Resource
    private OrderApi orderApi;

    /**
     * 参与分佣才校验：首单要首单规则，仅复购已由 helper 保证，其余走默认规则。
     */
    @Override
    public void validateAllocConfig(ShopProduct product) {
        if (ObjectUtil.isEmpty(product)) {
            return;
        }
        // 不参与分佣时跳过所有分配规则校验
        if (!"Y".equalsIgnoreCase(product.getParticipateCommission())) {
            return;
        }
        if (ShopProductPurchaseSceneHelper.isFirstExperienceEnabled(product)) {
            if (product.getFirstAllocRuleId() == null) {
                throw new CommonException("参与首单体验时，请选择首单分配原则");
            }
            return;
        }
        if (ShopProductPurchaseSceneHelper.isRepurchaseOnly(product)) {
            // 仅复购：复购规则已由 isRepurchaseOnly 保证非空
            return;
        }
        if (product.getDefaultAllocRuleId() == null) {
            throw new CommonException("未参与首单体验时，请选择商品佣金分配原则");
        }
    }

    /**
     * 按首单/复购/默认场景把招商模板摊成商品分配行，经 order 服务整表替换。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void syncFromProduct(ShopProduct product) {
        validateAllocConfig(product);
        // 先删除已有分配规则，再写入新规则（由 order 服务统一处理）
        List<ShopProductAllocRule> toSave = new ArrayList<>();
        if (!"Y".equalsIgnoreCase(product.getParticipateCommission())) {
            orderApi.replaceProductAllocRules(product.getId(), Collections.emptyList());
            return;
        }

        if (ShopProductPurchaseSceneHelper.isFirstPlusRepurchase(product)) {
            toSave.addAll(convertRuleTemplate(product.getId(), product.getFirstAllocRuleId(), ORDER_FIRST));
            toSave.addAll(convertRuleTemplate(product.getId(), product.getRepurchaseAllocRuleId(), ORDER_REPURCHASE));
        } else if (ShopProductPurchaseSceneHelper.isFirstOnly(product)) {
            toSave.addAll(convertRuleTemplate(product.getId(), product.getFirstAllocRuleId(), ORDER_FIRST));
        } else if (ShopProductPurchaseSceneHelper.isRepurchaseOnly(product)) {
            toSave.addAll(convertRuleTemplate(product.getId(), product.getRepurchaseAllocRuleId(), ORDER_REPURCHASE));
        } else {
            toSave.addAll(convertRuleTemplate(product.getId(), product.getDefaultAllocRuleId(), ORDER_ANY));
        }

        List<ShopProductAllocRule> deduped = dedupeRules(toSave);
        orderApi.replaceProductAllocRules(product.getId(), deduped);
        if ("Y".equalsIgnoreCase(product.getFirstExperienceEnabled())) {
            product.setFirstOrderLimit("Y");
        }
    }

    /** 取当前生效模板；itemScenario=biz 是招商内部行，不同步到商城。 */
    private List<ShopProductAllocRule> convertRuleTemplate(Long productId, Long ruleId, String orderType) {
        List<ShopProductAllocRule> result = new ArrayList<>();
        if (ruleId == null) {
            return result;
        }
        BizAllocationRule effectiveRule = new AllocationRuleQuerySupport(bizAllocationRuleMapper)
                .resolveEffectiveRule(ruleId, new Date());
        if (effectiveRule == null) {
            return result;
        }
        List<BizAllocationRuleItem> items = bizAllocationRuleItemMapper.selectList(
                new LambdaQueryWrapper<BizAllocationRuleItem>()
                        .eq(BizAllocationRuleItem::getRuleId, effectiveRule.getId())
                        .orderByAsc(BizAllocationRuleItem::getSortCode));
        for (BizAllocationRuleItem item : items) {
            if ("biz".equalsIgnoreCase(item.getItemScenario())) {
                continue;
            }
            result.addAll(convertItem(productId, orderType, item));
        }
        return result;
    }

    /** 一个 targetKey 可能拆成多个商城角色（如股东/分公司），disabled 直接跳过。 */
    private List<ShopProductAllocRule> convertItem(Long productId, String orderType, BizAllocationRuleItem item) {
        List<ShopProductAllocRule> result = new ArrayList<>();
        if (item == null || !"YES".equalsIgnoreCase(item.getEnabled())) {
            return result;
        }
        String allocType = ObjectUtil.defaultIfNull(item.getAllocType(), "disabled");
        if ("disabled".equalsIgnoreCase(allocType)) {
            return result;
        }
        BigDecimal value = ObjectUtil.defaultIfNull(item.getAllocValue(), BigDecimal.ZERO);

        List<MallSyncRoleSpec> specs = mallSyncRoleApi.resolveMallSyncRoles(item.getTargetKey());
        if (specs.isEmpty()) {
            log.warn("角色未配置商城分佣 roleCode 或跳过分佣同步，targetKey={}", item.getTargetKey());
            return result;
        }
        for (MallSyncRoleSpec spec : specs) {
            ShopProductAllocRule rule = buildRule(productId, orderType, spec.getRoleCode(), spec.getSceneType(), allocType, value, item);
            if (rule != null) {
                result.add(rule);
            }
        }
        return result;
    }

    /**
     * 招商 allocType 映射到订单侧：percent_of_A 写 referRate，其它百分比写 allocValue。
     */
    private ShopProductAllocRule buildRule(Long productId, String orderType, String roleCode, String sceneType,
                                           String allocType, BigDecimal value, BizAllocationRuleItem item) {
        ShopProductAllocRule rule = new ShopProductAllocRule();
        rule.setProductId(productId);
        rule.setOrderType(orderType);
        rule.setRoleCode(roleCode);
        rule.setSceneType(sceneType);
        rule.setConditionType("NONE");
        switch (allocType) {
            case "fixed" -> {
                rule.setAllocType("FIXED");
                rule.setFixedAmount(value);
            }
            case "per_unit" -> {
                rule.setAllocType("PER_UNIT");
                rule.setFixedAmount(value);
            }
            case "per_box" -> {
                rule.setAllocType("PER_BOX");
                rule.setFixedAmount(value);
            }
            case "percent" -> {
                rule.setAllocType("PERCENT");
                rule.setAllocValue(value);
            }
            case "percent_of_A" -> {
                rule.setAllocType("PERCENT");
                rule.setReferRate(value);
            }
            case "percent_diff" -> {
                if (item == null) {
                    return null;
                }
                List<MallSyncRoleSpec> referSpecs = mallSyncRoleApi.resolveMallSyncRoles(item.getReferTargetKey());
                if (referSpecs == null || referSpecs.isEmpty() || StrUtil.isBlank(referSpecs.get(0).getRoleCode())) {
                    log.warn("按极差参照角色未配置商城 roleCode，跳过同步 targetKey={} refer={}",
                            item.getTargetKey(), item.getReferTargetKey());
                    return null;
                }
                rule.setReferRoleCode(referSpecs.get(0).getRoleCode());
                if (PercentDiffSupport.isFixedUnit(item.getAllocUnit())) {
                    rule.setAllocType("FIXED_DIFF");
                    rule.setFixedAmount(value);
                    rule.setAllocValue(value);
                } else {
                    rule.setAllocType("PERCENT_DIFF");
                    rule.setAllocValue(value);
                }
            }
            default -> {
                return null;
            }
        }
        return rule;
    }

    /** 同商品同订单类型下去重，避免 shareholder/branch 等与主规则重复 */
    private List<ShopProductAllocRule> dedupeRules(List<ShopProductAllocRule> rules) {
        Map<String, ShopProductAllocRule> unique = new LinkedHashMap<>();
        for (ShopProductAllocRule rule : rules) {
            String key = StrUtil.join("|",
                    rule.getOrderType(),
                    rule.getRoleCode(),
                    StrUtil.blankToDefault(rule.getSceneType(), ""),
                    rule.getAllocType(),
                    ObjectUtil.defaultIfNull(rule.getFixedAmount(), ""),
                    ObjectUtil.defaultIfNull(rule.getAllocValue(), ""),
                    ObjectUtil.defaultIfNull(rule.getReferRate(), ""),
                    ObjectUtil.defaultIfNull(rule.getReferRoleCode(), ""));
            unique.putIfAbsent(key, rule);
        }
        return new ArrayList<>(unique.values());
    }
}
