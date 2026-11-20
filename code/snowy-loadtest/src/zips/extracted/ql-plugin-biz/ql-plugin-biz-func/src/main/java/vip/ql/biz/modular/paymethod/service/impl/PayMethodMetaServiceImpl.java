/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.paymethod.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.biz.modular.dict.entity.BizDict;
import vip.ql.biz.modular.dict.enums.BizDictCategoryEnum;
import vip.ql.biz.modular.dict.mapper.BizDictMapper;
import vip.ql.biz.modular.paymethod.result.PayMethodOptionResult;
import vip.ql.biz.modular.paymethod.result.PaySceneOptionResult;
import vip.ql.biz.modular.paymethod.service.PayMethodMetaService;
import vip.ql.common.exception.CommonException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 支付方式 / 支付场景字典元数据
 *
 * @author lyq
 */
@Service
public class PayMethodMetaServiceImpl implements PayMethodMetaService {

    private static final String ROOT_PARENT_ID = "0";
    private static final String PAY_METHOD_TYPE = "PAY_METHOD";
    private static final String PAY_SCENE_TYPE = "PAY_SCENE";

    @Resource
    private BizDictMapper bizDictMapper;

    private volatile PayMethodCache cache = PayMethodCache.empty();

    /** 启动时把业务字典打成支付方式和场景缓存。 */
    @PostConstruct
    @Override
    public void refreshCache() {
        List<BizDict> dictList = bizDictMapper.selectList(new LambdaQueryWrapper<BizDict>()
                .eq(BizDict::getCategory, BizDictCategoryEnum.BIZ.getValue())
                .orderByAsc(BizDict::getSortCode));
        this.cache = PayMethodCache.build(dictList);
    }

    /**
     * 按场景编码出可用支付方式。编码对不上时，把 scene 当成 sceneType（client / biz）
     * 合并这一类场景的白名单。两类都没有才拒绝。
     */
    @Override
    public List<PayMethodOptionResult> options(String scene) {
        ensureCache();
        if (StrUtil.isBlank(scene)) {
            throw new CommonException("支付场景不能为空");
        }
        String key = scene.trim();
        SceneMeta sceneMeta = cache.sceneMap.get(key);
        if (sceneMeta != null) {
            return toOptions(sceneMeta.allowedMethods, null);
        }
        List<PayMethodOptionResult> byType = optionsBySceneType(key);
        if (byType != null) {
            return byType;
        }
        throw new CommonException("未配置的支付场景：{}", scene);
    }

    /** 把所有场景允许的支付方式去重后合并，可再按 group 过滤。 */
    @Override
    public List<PayMethodOptionResult> optionsUnion(String group) {
        ensureCache();
        LinkedHashSet<String> codes = new LinkedHashSet<>();
        for (SceneMeta scene : cache.sceneList) {
            codes.addAll(scene.allowedMethods);
        }
        return toOptions(codes, group);
    }

    /** 没有该 sceneType 时返回 null，调用方再按未知场景拒绝。 */
    private List<PayMethodOptionResult> optionsBySceneType(String sceneType) {
        LinkedHashSet<String> codes = new LinkedHashSet<>();
        boolean matched = false;
        for (SceneMeta item : cache.sceneList) {
            if (!sceneType.equalsIgnoreCase(item.sceneType)) {
                continue;
            }
            matched = true;
            codes.addAll(item.allowedMethods);
        }
        if (!matched) {
            return null;
        }
        return toOptions(codes, null);
    }

    private List<PayMethodOptionResult> toOptions(Collection<String> methodCodes, String group) {
        List<PayMethodOptionResult> results = new ArrayList<>();
        for (String methodCode : methodCodes) {
            PayMethodOptionResult item = toOption(methodCode, group);
            if (item != null) {
                results.add(item);
            }
        }
        results.sort(Comparator.comparingInt(item -> cache.methodByCode.get(item.getValue()).sortCode));
        return results;
    }

    /** 停用或不属于指定分组的支付方式不进选项。 */
    private PayMethodOptionResult toOption(String methodCode, String group) {
        MethodMeta methodMeta = cache.methodByCode.get(methodCode);
        if (methodMeta == null || !methodMeta.enabled) {
            return null;
        }
        if (StrUtil.isNotBlank(group) && !group.equalsIgnoreCase(methodMeta.group)) {
            return null;
        }
        PayMethodOptionResult item = new PayMethodOptionResult();
        item.setValue(methodMeta.code);
        item.setLabel(methodMeta.label);
        item.setGroup(methodMeta.group);
        item.setRollup(methodMeta.rollup);
        item.setFinanceCountable(methodMeta.financeCountable);
        item.setStorageCodes(buildStorageCodes(methodMeta));
        return item;
    }

    /** 场景列表，sceneType 空则全部返回。 */
    @Override
    public List<PaySceneOptionResult> sceneOptions(String sceneType) {
        ensureCache();
        return cache.sceneList.stream()
                .filter(item -> StrUtil.isBlank(sceneType) || sceneType.equalsIgnoreCase(item.sceneType))
                .sorted(Comparator.comparingInt(item -> item.sortCode))
                .map(item -> {
                    PaySceneOptionResult result = new PaySceneOptionResult();
                    result.setValue(item.code);
                    result.setLabel(item.label);
                    result.setSceneType(item.sceneType);
                    return result;
                })
                .collect(Collectors.toList());
    }

    /** 落库查询码：标准码 + 支付平台码 + 历史别名，未知码原样返回。 */
    @Override
    public List<String> resolveStorageCodes(String payMethodCode) {
        ensureCache();
        MethodMeta meta = resolveMethod(payMethodCode);
        if (meta == null) {
            return StrUtil.isBlank(payMethodCode) ? List.of() : List.of(payMethodCode.trim());
        }
        return buildStorageCodes(meta);
    }

    /** 校验支付方式是否允许出现在该场景。 */
    @Override
    public void validate(String scene, String payMethodCode) {
        String normalized = normalize(payMethodCode);
        boolean allowed = options(scene).stream().anyMatch(item -> item.getValue().equals(normalized));
        if (!allowed) {
            throw new CommonException("支付方式{}在场景{}中不可用", payMethodCode, scene);
        }
    }

    /**
     * 先按标准码（忽略大小写）命中，再走别名表；都没有就原样返回。
     */
    @Override
    public String normalize(String code) {
        ensureCache();
        if (StrUtil.isBlank(code)) {
            return code;
        }
        String trimmed = code.trim();
        MethodMeta direct = cache.methodByCode.get(trimmed.toUpperCase(Locale.ROOT));
        if (direct != null) {
            return direct.code;
        }
        MethodMeta alias = cache.aliasMap.get(trimmed.toLowerCase(Locale.ROOT));
        if (alias != null) {
            return alias.code;
        }
        return trimmed;
    }

    /** 归并分组码，未知支付方式用自身 code。 */
    @Override
    public String resolveRollup(String payMethodCode) {
        ensureCache();
        MethodMeta meta = resolveMethod(payMethodCode);
        return meta == null ? payMethodCode : meta.rollup;
    }

    /** 取支付平台码的第一个，没有配置返回 null。 */
    @Override
    public String resolvePlatform(String payMethodCode) {
        ensureCache();
        MethodMeta meta = resolveMethod(payMethodCode);
        if (meta == null || meta.payPlatformCodes.isEmpty()) {
            return null;
        }
        return meta.payPlatformCodes.get(0);
    }

    private MethodMeta resolveMethod(String payMethodCode) {
        String normalized = normalize(payMethodCode);
        return cache.methodByCode.get(normalized);
    }

    /** 缓存还是空的就再刷一遍，避免启动竞态。 */
    private void ensureCache() {
        if (cache.methodByCode.isEmpty()) {
            refreshCache();
        }
    }

    /** 标准码、平台码、历史别名都要能查到同一笔收款。 */
    private List<String> buildStorageCodes(MethodMeta meta) {
        Set<String> codes = new LinkedHashSet<>();
        codes.add(meta.code);
        codes.addAll(meta.payPlatformCodes);
        codes.addAll(meta.legacyAliases);
        return new ArrayList<>(codes);
    }

    private static final class SceneMeta {
        private final String code;
        private final String label;
        private final int sortCode;
        private final String sceneType;
        private final List<String> allowedMethods;

        private SceneMeta(String code, String label, int sortCode, String sceneType, List<String> allowedMethods) {
            this.code = code;
            this.label = label;
            this.sortCode = sortCode;
            this.sceneType = sceneType;
            this.allowedMethods = allowedMethods;
        }
    }

    private static final class MethodMeta {
        private final String code;
        private final String label;
        private final int sortCode;
        private final String group;
        private final String rollup;
        private final boolean financeCountable;
        private final boolean enabled;
        private final List<String> payPlatformCodes;
        private final List<String> legacyAliases;

        private MethodMeta(String code, String label, int sortCode, String group, String rollup,
                             boolean financeCountable, boolean enabled, List<String> payPlatformCodes,
                             List<String> legacyAliases) {
            this.code = code;
            this.label = label;
            this.sortCode = sortCode;
            this.group = group;
            this.rollup = rollup;
            this.financeCountable = financeCountable;
            this.enabled = enabled;
            this.payPlatformCodes = payPlatformCodes;
            this.legacyAliases = legacyAliases;
        }
    }

    private static final class PayMethodCache {
        private final Map<String, MethodMeta> methodByCode;
        private final Map<String, MethodMeta> aliasMap;
        private final Map<String, SceneMeta> sceneMap;
        private final List<SceneMeta> sceneList;

        private PayMethodCache(Map<String, MethodMeta> methodByCode,
                               Map<String, MethodMeta> aliasMap,
                               Map<String, SceneMeta> sceneMap,
                               List<SceneMeta> sceneList) {
            this.methodByCode = methodByCode;
            this.aliasMap = aliasMap;
            this.sceneMap = sceneMap;
            this.sceneList = sceneList;
        }

        static PayMethodCache empty() {
            return new PayMethodCache(Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap(), List.of());
        }

        /** 根节点必须同时有 PAY_METHOD 和 PAY_SCENE，缺一块缓存按空处理。 */
        static PayMethodCache build(List<BizDict> dictList) {
            Map<String, String> typeRootIdMap = dictList.stream()
                    .filter(item -> ROOT_PARENT_ID.equals(item.getParentId()))
                    .filter(item -> PAY_METHOD_TYPE.equals(item.getDictValue()) || PAY_SCENE_TYPE.equals(item.getDictValue()))
                    .collect(Collectors.toMap(BizDict::getDictValue, BizDict::getId, (a, b) -> a));

            String methodRootId = typeRootIdMap.get(PAY_METHOD_TYPE);
            String sceneRootId = typeRootIdMap.get(PAY_SCENE_TYPE);
            if (StrUtil.isBlank(methodRootId) || StrUtil.isBlank(sceneRootId)) {
                return empty();
            }

            Map<String, MethodMeta> methodByCode = new HashMap<>();
            Map<String, MethodMeta> aliasMap = new HashMap<>();
            // 支付方式字典：标准码和小写别名都指向同一条元数据
            for (BizDict dict : dictList) {
                if (!methodRootId.equals(dict.getParentId())) {
                    continue;
                }
                MethodMeta meta = toMethodMeta(dict);
                methodByCode.put(meta.code, meta);
                aliasMap.put(meta.code.toLowerCase(Locale.ROOT), meta);
                for (String alias : parseAliasList(dict.getExtJson())) {
                    aliasMap.put(alias.toLowerCase(Locale.ROOT), meta);
                }
            }

            Map<String, SceneMeta> sceneMap = new HashMap<>();
            List<SceneMeta> sceneList = new ArrayList<>();
            // 支付场景字典：extJson.allowedMethods 决定该场景能用哪些方式
            for (BizDict dict : dictList) {
                if (!sceneRootId.equals(dict.getParentId())) {
                    continue;
                }
                SceneMeta sceneMeta = toSceneMeta(dict);
                sceneMap.put(dict.getDictValue(), sceneMeta);
                sceneList.add(sceneMeta);
            }
            return new PayMethodCache(methodByCode, aliasMap, sceneMap, sceneList);
        }

        private static MethodMeta toMethodMeta(BizDict dict) {
            JSONObject ext = parseExt(dict.getExtJson());
            List<String> legacyAliases = new ArrayList<>(parseAliasList(dict.getExtJson()));
            return new MethodMeta(
                    dict.getDictValue(),
                    dict.getDictLabel(),
                    ObjectUtil.defaultIfNull(dict.getSortCode(), 999),
                    ext.getStr("group", ""),
                    ext.getStr("rollup", dict.getDictValue()),
                    ext.getBool("financeCountable", true),
                    ext.getBool("enabled", true),
                    parseStringList(ext.getJSONArray("payPlatformCodes")),
                    legacyAliases
            );
        }

        private static SceneMeta toSceneMeta(BizDict dict) {
            JSONObject ext = parseExt(dict.getExtJson());
            List<String> allowed = parseStringList(ext.getJSONArray("allowedMethods"));
            return new SceneMeta(
                    dict.getDictValue(),
                    dict.getDictLabel(),
                    ObjectUtil.defaultIfNull(dict.getSortCode(), 999),
                    ext.getStr("sceneType", ""),
                    allowed
            );
        }

        private static JSONObject parseExt(String extJson) {
            if (StrUtil.isBlank(extJson)) {
                return new JSONObject();
            }
            return JSONUtil.parseObj(extJson);
        }

        private static List<String> parseStringList(cn.hutool.json.JSONArray array) {
            if (array == null || array.isEmpty()) {
                return List.of();
            }
            List<String> list = new ArrayList<>();
            for (Object item : array) {
                if (item != null && StrUtil.isNotBlank(String.valueOf(item))) {
                    list.add(String.valueOf(item));
                }
            }
            return list;
        }

        private static Set<String> parseAliasList(String extJson) {
            return new HashSet<>(parseStringList(parseExt(extJson).getJSONArray("legacyAliases")));
        }
    }
}
