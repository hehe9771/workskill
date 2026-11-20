/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.github.xiaoymin.knife4j.annotations.ApiSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import vip.ql.common.annotation.CommonLog;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.pojo.CommonResult;
import vip.ql.pay.modular.channel.dto.PayChannelQuotaTodayResult;
import vip.ql.pay.modular.channel.dto.PayRouteMerchantQuotaResult;
import vip.ql.pay.modular.channel.entity.PayMerchant;
import vip.ql.pay.modular.channel.entity.PayPlugin;
import vip.ql.pay.modular.channel.entity.PayPluginConfig;
import vip.ql.pay.modular.channel.entity.PayQuotaDay;
import vip.ql.pay.modular.channel.entity.PayRouteMerchant;
import vip.ql.pay.modular.channel.entity.PayRouteRule;
import vip.ql.pay.modular.channel.mapper.PayMerchantMapper;
import vip.ql.pay.modular.channel.mapper.PayPluginConfigMapper;
import vip.ql.pay.modular.channel.mapper.PayPluginMapper;
import vip.ql.pay.modular.channel.mapper.PayRouteMerchantMapper;
import vip.ql.pay.modular.channel.mapper.PayRouteRuleMapper;
import vip.ql.pay.modular.channel.support.PayPluginConfigMask;
import vip.ql.pay.modular.channel.service.PayChannelConfigService;
import vip.ql.pay.modular.channel.service.PayQuotaDayService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 聚合通道配置管理
 *
 * @author lyq
 */
@Tag(name = "支付通道配置")
@ApiSupport(author = "QL", order = 20)
@RestController
@Validated
@RequestMapping("/pay/channel")
public class PayChannelConfigController {

    @Resource
    private PayPluginMapper payPluginMapper;
    @Resource
    private PayPluginConfigMapper payPluginConfigMapper;
    @Resource
    private PayMerchantMapper payMerchantMapper;
    @Resource
    private PayRouteRuleMapper payRouteRuleMapper;
    @Resource
    private PayRouteMerchantMapper payRouteMerchantMapper;
    @Resource
    private PayChannelConfigService payChannelConfigService;
    @Resource
    private PayQuotaDayService payQuotaDayService;

    @ApiOperationSupport(order = 1)
    @Operation(summary = "插件列表")
    @GetMapping("/plugin/list")
    public CommonResult<List<PayPlugin>> pluginList() {
        return CommonResult.data(payPluginMapper.selectList(new LambdaQueryWrapper<PayPlugin>()
                .orderByAsc(PayPlugin::getPluginCode)));
    }

    @ApiOperationSupport(order = 2)
    @Operation(summary = "插件配置分页")
    @GetMapping("/pluginConfig/page")
    public CommonResult<Page<PayPluginConfig>> pluginConfigPage(
            @RequestParam(required = false) String pluginCode) {
        Page<PayPluginConfig> page = payPluginConfigMapper.selectPage(CommonPageRequest.defaultPage(),
                new LambdaQueryWrapper<PayPluginConfig>()
                        .eq(StrUtil.isNotBlank(pluginCode), PayPluginConfig::getPluginCode, pluginCode)
                        .orderByDesc(PayPluginConfig::getCreateTime));
        page.getRecords().forEach(row -> row.setPluginConfig(PayPluginConfigMask.mask(row.getPluginConfig())));
        return CommonResult.data(page);
    }

    @ApiOperationSupport(order = 3)
    @CommonLog("保存插件配置")
    @Operation(summary = "保存插件配置")
    @PostMapping("/pluginConfig/save")
    public CommonResult<String> savePluginConfig(@RequestBody PayPluginConfig config) {
        if (config.getId() == null) {
            config.setId(IdWorker.getId());
            if (config.getStatus() == null) {
                config.setStatus(1);
            }
            payPluginConfigMapper.insert(config);
        } else {
            PayPluginConfig existing = payPluginConfigMapper.selectById(config.getId());
            if (existing != null) {
                config.setPluginConfig(PayPluginConfigMask.mergeSecrets(config.getPluginConfig(), existing.getPluginConfig()));
            }
            payPluginConfigMapper.updateById(config);
        }
        return CommonResult.ok();
    }

    @ApiOperationSupport(order = 4)
    @Operation(summary = "商户分页")
    @GetMapping("/merchant/page")
    public CommonResult<Page<PayMerchant>> merchantPage(@RequestParam(required = false) String pluginCode) {
        return CommonResult.data(payMerchantMapper.selectPage(CommonPageRequest.defaultPage(),
                new LambdaQueryWrapper<PayMerchant>()
                        .eq(StrUtil.isNotBlank(pluginCode), PayMerchant::getPluginCode, pluginCode)
                        .orderByDesc(PayMerchant::getCreateTime)));
    }

    @ApiOperationSupport(order = 5)
    @CommonLog("保存商户")
    @Operation(summary = "保存商户")
    @PostMapping("/merchant/save")
    public CommonResult<String> saveMerchant(@RequestBody PayMerchant merchant) {
        payChannelConfigService.saveMerchant(merchant);
        return CommonResult.ok();
    }

    @ApiOperationSupport(order = 6)
    @Operation(summary = "路由规则分页")
    @GetMapping("/route/page")
    public CommonResult<Page<PayRouteRule>> routePage(@RequestParam(required = false) String payPlatform) {
        return CommonResult.data(payRouteRuleMapper.selectPage(CommonPageRequest.defaultPage(),
                new LambdaQueryWrapper<PayRouteRule>()
                        .eq(StrUtil.isNotBlank(payPlatform), PayRouteRule::getPayPlatform, payPlatform)
                        .orderByDesc(PayRouteRule::getPriority)));
    }

    @ApiOperationSupport(order = 7)
    @CommonLog("保存路由规则")
    @Operation(summary = "保存路由规则")
    @PostMapping("/route/save")
    public CommonResult<String> saveRoute(@RequestBody PayRouteRule rule) {
        payChannelConfigService.saveRoute(rule);
        return CommonResult.ok();
    }

    @ApiOperationSupport(order = 8)
    @Operation(summary = "当日额度")
    @GetMapping("/quota/today")
    public CommonResult<PayChannelQuotaTodayResult> quotaToday(
            @RequestParam(required = false) Long ruleId,
            @RequestParam(required = false) Long merchantId) {
        if (ruleId == null && merchantId == null) {
            throw new CommonException("ruleId与merchantId至少传一个");
        }
        PayChannelQuotaTodayResult result = new PayChannelQuotaTodayResult();
        if (ruleId != null) {
            PayRouteRule rule = payRouteRuleMapper.selectById(ruleId);
            if (rule == null) {
                throw new CommonException("路由规则不存在，id值为：{}", ruleId);
            }
            result.setRule(buildQuotaItem(PayQuotaDayService.RULE, ruleId,
                    tenantId(rule.getTenantId()), rule.getDailyQuota()));
        }
        if (merchantId != null) {
            PayMerchant merchant = payMerchantMapper.selectById(merchantId);
            if (merchant == null) {
                throw new CommonException("支付商户不存在，id值为：{}", merchantId);
            }
            result.setMerchant(buildQuotaItem(PayQuotaDayService.MERCHANT, merchantId,
                    tenantId(merchant.getTenantId()), merchant.getDailyQuota()));
        }
        return CommonResult.data(result);
    }

    @ApiOperationSupport(order = 9)
    @Operation(summary = "规则绑定商户额度")
    @GetMapping("/route/merchants")
    public CommonResult<List<PayRouteMerchantQuotaResult>> routeMerchants(
            @RequestParam(required = false) Long ruleId,
            @RequestParam(required = false) Long merchantId) {
        if (ruleId == null && merchantId == null) {
            throw new CommonException("ruleId与merchantId至少传一个");
        }
        List<Long> ruleIds = new ArrayList<>();
        if (ruleId != null) {
            ruleIds.add(ruleId);
        } else {
            ruleIds = payRouteMerchantMapper.selectList(new LambdaQueryWrapper<PayRouteMerchant>()
                            .eq(PayRouteMerchant::getMerchantId, merchantId))
                    .stream()
                    .map(PayRouteMerchant::getRuleId)
                    .distinct()
                    .toList();
        }
        List<PayRouteMerchantQuotaResult> result = new ArrayList<>();
        for (Long rid : ruleIds) {
            PayRouteRule rule = payRouteRuleMapper.selectById(rid);
            List<PayRouteMerchant> links = payRouteMerchantMapper.selectList(
                    new LambdaQueryWrapper<PayRouteMerchant>().eq(PayRouteMerchant::getRuleId, rid));
            for (PayRouteMerchant link : links) {
                PayMerchant merchant = payMerchantMapper.selectById(link.getMerchantId());
                PayRouteMerchantQuotaResult item = new PayRouteMerchantQuotaResult();
                item.setRuleId(rid);
                item.setRuleDailyQuota(rule == null ? null : rule.getDailyQuota());
                item.setMerchantId(link.getMerchantId());
                item.setMerchantDailyQuota(merchant == null ? null : merchant.getDailyQuota());
                item.setMerchantStatus(merchant == null ? null : merchant.getStatus());
                item.setBindStatus(link.getStatus());
                result.add(item);
            }
        }
        return CommonResult.data(result);
    }

    private PayChannelQuotaTodayResult.Item buildQuotaItem(String scopeType, Long scopeId,
                                                           String tenantId, BigDecimal dailyQuota) {
        PayQuotaDay ledger = payQuotaDayService.getToday(tenantId, scopeType, scopeId);
        PayChannelQuotaTodayResult.Item item = new PayChannelQuotaTodayResult.Item();
        item.setScopeType(scopeType);
        item.setScopeId(scopeId);
        item.setDailyQuota(dailyQuota);
        item.setReservedAmount(ledger == null || ledger.getReservedAmount() == null
                ? BigDecimal.ZERO : ledger.getReservedAmount());
        item.setConfirmedAmount(ledger == null || ledger.getConfirmedAmount() == null
                ? BigDecimal.ZERO : ledger.getConfirmedAmount());
        return item;
    }

    private static String tenantId(String tenantId) {
        return StrUtil.isBlank(tenantId) ? "-1" : tenantId;
    }
}
