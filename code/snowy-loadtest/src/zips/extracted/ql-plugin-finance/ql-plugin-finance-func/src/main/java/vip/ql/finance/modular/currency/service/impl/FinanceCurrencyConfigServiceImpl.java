/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollStreamUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.dev.api.DevDictApi;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.finance.core.FinanceSerialIdUtil;
import vip.ql.finance.modular.currency.entity.FinanceCurrencyConfig;
import vip.ql.finance.modular.currency.mapper.FinanceCurrencyConfigMapper;
import vip.ql.finance.modular.currency.param.*;
import vip.ql.finance.modular.currency.result.FinanceCurrencyAssetOptionResult;
import vip.ql.finance.modular.currency.service.FinanceCurrencyConvertService;
import vip.ql.finance.modular.currency.service.FinanceCurrencyConfigService;

import jakarta.annotation.Resource;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 财务Currency配置服务实现
 *
 * @author lyq
 */
@Service
public class FinanceCurrencyConfigServiceImpl extends ServiceImpl<FinanceCurrencyConfigMapper, FinanceCurrencyConfig>
        implements FinanceCurrencyConfigService {

    @Resource
    private DevDictApi devDictApi;

    @Resource
    private FinanceCurrencyConvertService financeCurrencyConvertService;

    @Override
    public Page<FinanceCurrencyConfig> page(FinanceCurrencyConfigPageParam pageParam) {
        QueryWrapper<FinanceCurrencyConfig> queryWrapper = new QueryWrapper<FinanceCurrencyConfig>().checkSqlInjection();
        if (ObjectUtil.isNotEmpty(pageParam.getCurrencyCode())) {
            queryWrapper.lambda().like(FinanceCurrencyConfig::getCurrencyCode, pageParam.getCurrencyCode());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getCurrencyName())) {
            queryWrapper.lambda().like(FinanceCurrencyConfig::getCurrencyName, pageParam.getCurrencyName());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getStatus())) {
            queryWrapper.lambda().eq(FinanceCurrencyConfig::getStatus, pageParam.getStatus());
        }
        queryWrapper.lambda().orderByAsc(FinanceCurrencyConfig::getSortCode);
        return this.page(CommonPageRequest.defaultPage(), queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(FinanceCurrencyConfigAddParam addParam) {
        String rawCode = addParam.getCurrencyCode();
        if ("CNY".equalsIgnoreCase(StrUtil.trim(rawCode))) {
            throw new CommonException("不允许新增CNY货币配置");
        }
        String normalizedCode = validateCodeAndRate(rawCode, addParam.getConversionRate());
        assertAssetPayMethod(normalizedCode);
        LambdaQueryWrapper<FinanceCurrencyConfig> duplicateWrapper = new LambdaQueryWrapper<FinanceCurrencyConfig>()
                .eq(FinanceCurrencyConfig::getCurrencyCode, normalizedCode);
        if ("BALANCE".equals(normalizedCode)) {
            duplicateWrapper.or(wrapper -> wrapper
                    .eq(FinanceCurrencyConfig::getCurrencyCode, "CNY")
                    .eq(FinanceCurrencyConfig::getStatus, "ENABLE"));
        }
        long count = this.count(duplicateWrapper);
        if (count > 0) {
            throw new CommonException("货币编码已存在：{}", normalizedCode);
        }
        FinanceCurrencyConfig entity = BeanUtil.toBean(addParam, FinanceCurrencyConfig.class);
        entity.setCurrencyCode(normalizedCode);
        entity.setId(FinanceSerialIdUtil.nextSerialId(this));
        if (ObjectUtil.isEmpty(entity.getStatus())) {
            entity.setStatus("ENABLE");
        }
        entity.setIsCash(normalizeCashFlag(entity.getIsCash()));
        this.save(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(FinanceCurrencyConfigEditParam editParam) {
        validateRate(editParam.getConversionRate());
        FinanceCurrencyConfig entity = this.queryEntity(editParam.getId());
        String existingCode = entity.getCurrencyCode();
        BeanUtil.copyProperties(editParam, entity);
        entity.setCurrencyCode(existingCode);
        entity.setIsCash(normalizeCashFlag(entity.getIsCash()));
        this.updateById(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<FinanceCurrencyConfigIdParam> idParamList) {
        this.removeByIds(CollStreamUtil.toList(idParamList, FinanceCurrencyConfigIdParam::getId));
    }

    @Override
    public FinanceCurrencyConfig detail(FinanceCurrencyConfigIdParam idParam) {
        return this.queryEntity(idParam.getId());
    }

    @Override
    public FinanceCurrencyConfig queryByCode(String currencyCode) {
        String normalizedCode = financeCurrencyConvertService.normalizeCode(currencyCode);
        FinanceCurrencyConfig config = this.getOne(new LambdaQueryWrapper<FinanceCurrencyConfig>()
                .eq(FinanceCurrencyConfig::getCurrencyCode, normalizedCode), false);
        if (ObjectUtil.isEmpty(config) && "BALANCE".equals(normalizedCode)) {
            config = this.getOne(new LambdaQueryWrapper<FinanceCurrencyConfig>()
                    .eq(FinanceCurrencyConfig::getCurrencyCode, "CNY"), false);
        }
        if (ObjectUtil.isEmpty(config)) {
            throw new CommonException("货币配置不存在，currencyCode值为：{}", normalizedCode);
        }
        return config;
    }

    @Override
    public List<FinanceCurrencyAssetOptionResult> listAssetOptions() {
        List<JSONObject> dictList = ObjectUtil.defaultIfNull(
                devDictApi.getDictListByParentDictValue("PAY_METHOD"), List.of());
        Set<String> occupied = list(new LambdaQueryWrapper<FinanceCurrencyConfig>()
                .select(FinanceCurrencyConfig::getCurrencyCode)).stream()
                .map(FinanceCurrencyConfig::getCurrencyCode)
                .map(financeCurrencyConvertService::normalizeCode)
                .filter(StrUtil::isNotBlank)
                .map(code -> code.trim().toUpperCase(Locale.ROOT))
                .collect(Collectors.toSet());
        List<FinanceCurrencyAssetOptionResult> options = new ArrayList<>();
        for (JSONObject row : dictList) {
            String value = row.getStr("dictValue");
            String label = row.getStr("dictLabel");
            JSONObject ext = JSONUtil.parseObj(ObjectUtil.defaultIfBlank(row.getStr("extJson"), "{}"));
            if (!"asset".equalsIgnoreCase(ext.getStr("group"))
                    || !ext.getBool("enabled", true)
                    || StrUtil.isBlank(value)) {
                continue;
            }
            String normalizedValue = value.trim().toUpperCase(Locale.ROOT);
            if (occupied.contains(normalizedValue)) {
                continue;
            }
            FinanceCurrencyAssetOptionResult item = new FinanceCurrencyAssetOptionResult();
            item.setValue(normalizedValue);
            item.setLabel(label);
            options.add(item);
        }
        return options;
    }

    @Override
    public Set<String> listCashCodes() {
        return list(new LambdaQueryWrapper<FinanceCurrencyConfig>()
                .eq(FinanceCurrencyConfig::getIsCash, "Y")
                .select(FinanceCurrencyConfig::getCurrencyCode)).stream()
                .map(FinanceCurrencyConfig::getCurrencyCode)
                .filter(StrUtil::isNotBlank)
                .map(code -> code.trim().toUpperCase(Locale.ROOT))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private String validateCodeAndRate(String currencyCode, BigDecimal conversionRate) {
        String normalizedCode = financeCurrencyConvertService.normalizeCode(currencyCode);
        if (StrUtil.isBlank(normalizedCode)) {
            throw new CommonException("货币编码不能为空");
        }
        validateRate(conversionRate);
        return normalizedCode.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizeCashFlag(String isCash) {
        if (StrUtil.isBlank(isCash)) {
            return "N";
        }
        String flag = isCash.trim().toUpperCase(Locale.ROOT);
        if (!"Y".equals(flag) && !"N".equals(flag)) {
            throw new CommonException("是否现金只能为是或否");
        }
        return flag;
    }

    private void validateRate(BigDecimal conversionRate) {
        if (conversionRate == null || conversionRate.compareTo(new BigDecimal("0.0001")) < 0) {
            throw new CommonException("货币兑换比例必须大于等于0.0001");
        }
    }

    private void assertAssetPayMethod(String currencyCode) {
        List<JSONObject> dictList = ObjectUtil.defaultIfNull(
                devDictApi.getDictListByParentDictValue("PAY_METHOD"), List.of());
        boolean asset = dictList.stream()
                .filter(row -> currencyCode.equalsIgnoreCase(row.getStr("dictValue")))
                .anyMatch(row -> {
                    JSONObject ext = JSONUtil.parseObj(ObjectUtil.defaultIfBlank(row.getStr("extJson"), "{}"));
                    return "asset".equalsIgnoreCase(ext.getStr("group")) && ext.getBool("enabled", true);
                });
        if (!asset) {
            throw new CommonException("货币编码必须对应启用的资产支付方式：{}", currencyCode);
        }
    }

    @Override
    public FinanceCurrencyConfig queryEntity(Serializable id) {
        FinanceCurrencyConfig entity = this.getById(id);
        if (ObjectUtil.isEmpty(entity)) {
            throw new CommonException("货币配置不存在，id值为：{}", id);
        }
        return entity;
    }
}
