/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.clientmethod.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.biz.api.PayMethodMetaApi;
import vip.ql.common.exception.CommonException;
import vip.ql.dev.api.DevDictApi;
import vip.ql.pay.modular.channel.entity.PayPlugin;
import vip.ql.pay.modular.channel.entity.PayPluginConfig;
import vip.ql.pay.modular.channel.entity.PayRouteRule;
import vip.ql.pay.modular.channel.mapper.PayPluginMapper;
import vip.ql.pay.modular.channel.mapper.PayPluginConfigMapper;
import vip.ql.pay.modular.channel.mapper.PayRouteRuleMapper;
import vip.ql.pay.modular.channel.service.PayChannelRoutingService;
import vip.ql.pay.modular.clientmethod.entity.PayClientMethodSwitch;
import vip.ql.pay.modular.clientmethod.mapper.PayClientMethodSwitchMapper;
import vip.ql.pay.modular.clientmethod.param.PayClientMethodSwitchSaveItem;
import vip.ql.pay.modular.clientmethod.result.PayClientMethodItemResult;
import vip.ql.pay.modular.clientmethod.result.PayClientMethodMatrixResult;
import vip.ql.pay.modular.clientmethod.result.PayClientMethodsResult;
import vip.ql.pay.modular.clientmethod.service.PayClientMethodSwitchService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * C端支付方式场景开关服务实现。
 *
 * @author lyq
 */
@Service
public class PayClientMethodSwitchServiceImpl
        extends ServiceImpl<PayClientMethodSwitchMapper, PayClientMethodSwitch>
        implements PayClientMethodSwitchService {

    private static final String PAY_METHOD = "PAY_METHOD";
    private static final String PAY_SCENE = "PAY_SCENE";
    private static final String BALANCE = "BALANCE";
    private static final String RECHARGE_CREDIT = "RECHARGE_CREDIT";
    private static final Set<String> BUILT_IN_METHODS = Set.of(BALANCE, RECHARGE_CREDIT, "WECHAT", "ALIPAY");
    private static final List<String> CLIENT_SCENES = List.of(
            "MINI_PROGRAM", "WECHAT_H5", "H5", "APP", "PC", "AUTH_CODE");
    private static final Set<String> CLIENT_SCENE_CODES = Set.copyOf(CLIENT_SCENES);

    @Resource
    private PayClientMethodSwitchMapper payClientMethodSwitchMapper;

    @Resource
    private PayPluginConfigMapper payPluginConfigMapper;

    @Resource
    private PayPluginMapper payPluginMapper;

    @Resource
    private PayRouteRuleMapper payRouteRuleMapper;

    @Resource
    private DevDictApi devDictApi;

    @Resource
    private PayMethodMetaApi payMethodMetaApi;

    @Resource
    private PayChannelRoutingService payChannelRoutingService;

    @Override
    public PayClientMethodMatrixResult matrix() {
        List<MethodMeta> methods = candidateMethods();
        List<SceneMeta> scenes = clientScenes();
        Map<String, PayClientMethodSwitch> switches = loadSwitches().stream()
                .collect(Collectors.toMap(this::switchKey, Function.identity(), (left, right) -> right));

        PayClientMethodMatrixResult result = new PayClientMethodMatrixResult();
        result.setRows(methods.stream().map(method -> {
            PayClientMethodMatrixResult.Row row = new PayClientMethodMatrixResult.Row();
            row.setValue(method.value);
            row.setLabel(method.label);
            row.setGroup(method.group);
            row.setConfigurable(method.available);
            return row;
        }).toList());
        result.setColumns(scenes.stream().map(scene -> {
            PayClientMethodMatrixResult.Column column = new PayClientMethodMatrixResult.Column();
            column.setValue(scene.value);
            column.setLabel(scene.label);
            return column;
        }).toList());

        List<PayClientMethodMatrixResult.Cell> cells = new ArrayList<>();
        for (MethodMeta method : methods) {
            for (SceneMeta scene : scenes) {
                PayClientMethodSwitch saved = switches.get(switchKey(method.value, scene.value));
                PayClientMethodMatrixResult.Cell cell = new PayClientMethodMatrixResult.Cell();
                cell.setPayMethod(method.value);
                cell.setPayScene(scene.value);
                cell.setEnabled(saved != null && Boolean.TRUE.equals(saved.getEnabled()));
                cells.add(cell);
            }
        }
        result.setCells(cells);
        return result;
    }

    /**
     * 保存场景开关：未提交的已开启格子会关掉；不可用通道即使勾选也不生效。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(List<PayClientMethodSwitchSaveItem> items) {
        methodCache = null;
        List<PayClientMethodSwitchSaveItem> safeItems = ObjectUtil.defaultIfNull(items, List.of());
        Map<String, MethodMeta> candidates = candidateMethods().stream()
                .collect(Collectors.toMap(method -> method.value, Function.identity()));
        Set<String> clientSceneCodes = clientScenes().stream()
                .map(scene -> scene.value)
                .collect(Collectors.toSet());
        Map<String, PayClientMethodSwitch> existing = loadSwitches().stream()
                .collect(Collectors.toMap(this::switchKey, Function.identity(), (left, right) -> right));
        Map<String, PayClientMethodSwitchSaveItem> uniqueItems = new LinkedHashMap<>();
        for (PayClientMethodSwitchSaveItem item : safeItems) {
            if (item == null || StrUtil.isBlank(item.getPayMethod()) || StrUtil.isBlank(item.getPayScene())) {
                continue;
            }
            item.setPayMethod(normalize(item.getPayMethod()));
            item.setPayScene(normalize(item.getPayScene()));
            MethodMeta method = candidates.get(item.getPayMethod());
            if (method == null || !clientSceneCodes.contains(item.getPayScene())) {
                continue;
            }
            item.setEnabled(Boolean.TRUE.equals(item.getEnabled()) && method.available);
            uniqueItems.put(switchKey(item.getPayMethod(), item.getPayScene()), item);
        }

        for (PayClientMethodSwitch entity : existing.values()) {
            boolean managedCell = candidates.containsKey(normalize(entity.getPayMethod()))
                    && clientSceneCodes.contains(normalize(entity.getPayScene()));
            if (managedCell && !uniqueItems.containsKey(switchKey(entity))
                    && Boolean.TRUE.equals(entity.getEnabled())) {
                entity.setEnabled(false);
                payClientMethodSwitchMapper.updateById(entity);
            }
        }

        for (PayClientMethodSwitchSaveItem item : uniqueItems.values()) {
            String key = switchKey(item.getPayMethod(), item.getPayScene());
            PayClientMethodSwitch entity = existing.get(key);
            if (entity == null) {
                entity = new PayClientMethodSwitch();
                entity.setId(IdWorker.getId());
                entity.setPayMethod(item.getPayMethod());
                entity.setPayScene(item.getPayScene());
                entity.setEnabled(Boolean.TRUE.equals(item.getEnabled()));
                payClientMethodSwitchMapper.insert(entity);
            } else {
                entity.setEnabled(Boolean.TRUE.equals(item.getEnabled()));
                payClientMethodSwitchMapper.updateById(entity);
            }
        }

        Map<String, List<String>> sceneToMethods = new LinkedHashMap<>();
        clientScenes().forEach(scene -> sceneToMethods.put(scene.value, new ArrayList<>()));
        uniqueItems.values().stream()
                .filter(item -> Boolean.TRUE.equals(item.getEnabled()))
                .filter(item -> sceneToMethods.containsKey(item.getPayScene()))
                .forEach(item -> sceneToMethods.get(item.getPayScene()).add(item.getPayMethod()));
        payMethodMetaApi.syncClientSceneAllowedMethods(sceneToMethods);
    }

    @Override
    public PayClientMethodsResult listForClient(String scene) {
        return listForClient(scene, null);
    }

    @Override
    public PayClientMethodsResult listForClient(String scene, BigDecimal cashAmount) {
        String normalizedScene = normalize(scene);
        requireValidClientScene(normalizedScene);
        Map<String, MethodMeta> methods = candidateMethods().stream()
                .collect(Collectors.toMap(method -> method.value, Function.identity()));
        List<PayClientMethodItemResult> enabledMethods = loadSwitches(normalizedScene).stream()
                .filter(item -> Boolean.TRUE.equals(item.getEnabled()))
                .map(item -> methods.get(normalize(item.getPayMethod())))
                .filter(ObjectUtil::isNotNull)
                .filter(method -> method.available)
                .filter(method -> channelVisible(method, normalizedScene, cashAmount))
                .distinct()
                .map(this::toClientItem)
                .toList();

        PayClientMethodsResult result = new PayClientMethodsResult();
        result.setScene(normalizedScene);
        result.setBalanceCombinable(enabledMethods.stream().anyMatch(item -> BALANCE.equals(item.getValue())));
        result.setMethods(enabledMethods);
        return result;
    }

    @Override
    public void validate(String scene, String payMethod) {
        if (StrUtil.isBlank(scene)) {
            return;
        }
        String methodCode = normalize(payMethod);
        boolean enabled = listForClient(scene).getMethods().stream()
                .anyMatch(item -> item.getValue().equals(methodCode));
        if (!enabled) {
            throw new CommonException("当前终端不支持{}支付", methodLabel(methodCode));
        }
    }

    /**
     * 组合支付校验：余额必须开，主通道必须是 channel 组，不能余额叠余额。
     */
    @Override
    public void validateCombined(String scene, String payMethod, boolean useBalance) {
        if (StrUtil.isBlank(scene)) {
            return;
        }
        if (!useBalance) {
            validate(scene, payMethod);
            return;
        }
        String methodCode = normalize(payMethod);
        Map<String, PayClientMethodItemResult> enabled = listForClient(scene).getMethods().stream()
                .collect(Collectors.toMap(PayClientMethodItemResult::getValue, Function.identity()));
        if (!enabled.containsKey(BALANCE)) {
            throw new CommonException("当前终端不支持余额组合支付");
        }
        PayClientMethodItemResult primary = enabled.get(methodCode);
        if (primary == null) {
            throw new CommonException("当前终端不支持{}支付", methodLabel(methodCode));
        }
        if (BALANCE.equals(methodCode) || !"channel".equalsIgnoreCase(primary.getGroup())) {
            throw new CommonException("当前终端不支持余额组合支付");
        }
    }

    private List<PayClientMethodSwitch> loadSwitches() {
        return ObjectUtil.defaultIfNull(payClientMethodSwitchMapper.selectList(
                new LambdaQueryWrapper<PayClientMethodSwitch>()
                        .orderByAsc(PayClientMethodSwitch::getPayMethod)
                        .orderByAsc(PayClientMethodSwitch::getPayScene)), List.of());
    }

    private List<PayClientMethodSwitch> loadSwitches(String scene) {
        return ObjectUtil.defaultIfNull(payClientMethodSwitchMapper.selectList(
                new LambdaQueryWrapper<PayClientMethodSwitch>()
                        .eq(PayClientMethodSwitch::getPayScene, scene)
                        .orderByAsc(PayClientMethodSwitch::getPayMethod)), List.of());
    }

    private volatile List<MethodMeta> methodCache;
    private volatile long methodCacheAt;
    private static final long METHOD_CACHE_MS = 15_000L;

    private List<MethodMeta> candidateMethods() {
        long now = System.currentTimeMillis();
        List<MethodMeta> cached = methodCache;
        if (cached != null && now - methodCacheAt < METHOD_CACHE_MS) {
            return cached;
        }
        List<MethodMeta> loaded = loadCandidateMethods();
        methodCache = loaded;
        methodCacheAt = now;
        return loaded;
    }

    private List<MethodMeta> loadCandidateMethods() {
        List<JSONObject> dictRows = ObjectUtil.defaultIfNull(
                devDictApi.getDictListByParentDictValue(PAY_METHOD), List.of());
        Set<String> availablePluginCodes = ObjectUtil.defaultIfNull(payPluginConfigMapper.selectList(
                        new QueryWrapper<PayPluginConfig>().eq("STATUS", 1)), List.<PayPluginConfig>of()).stream()
                .map(PayPluginConfig::getPluginCode)
                .filter(StrUtil::isNotBlank)
                .map(this::normalize)
                .collect(Collectors.toSet());
        Set<String> enabledPluginCodes = ObjectUtil.defaultIfNull(payPluginMapper.selectList(
                        new QueryWrapper<PayPlugin>().eq("STATUS", 1)), List.<PayPlugin>of()).stream()
                .map(PayPlugin::getPluginCode)
                .filter(StrUtil::isNotBlank)
                .map(this::normalize)
                .collect(Collectors.toSet());
        Set<String> routedPluginCodes = ObjectUtil.defaultIfNull(payRouteRuleMapper.selectList(
                        new QueryWrapper<PayRouteRule>().eq("STATUS", 1)), List.<PayRouteRule>of()).stream()
                .map(PayRouteRule::getPluginCode)
                .filter(StrUtil::isNotBlank)
                .map(this::normalize)
                .filter(enabledPluginCodes::contains)
                .collect(Collectors.toSet());
        availablePluginCodes.addAll(routedPluginCodes);
        Map<String, MethodMeta> dictMethods = new LinkedHashMap<>();
        for (JSONObject row : dictRows) {
            String value = normalize(row.getStr("dictValue"));
            JSONObject ext = parseExt(row.getStr("extJson"));
            if (StrUtil.isBlank(value) || !ext.getBool("enabled", true)) {
                continue;
            }
            String group = ext.getStr("group");
            if (!BUILT_IN_METHODS.contains(value) && !"channel".equalsIgnoreCase(group)) {
                continue;
            }
            boolean available = BUILT_IN_METHODS.contains(value)
                    || availablePluginCodes.contains(normalize(ext.getStr("pluginCode")));
            String defaultGroup = BALANCE.equals(value) || RECHARGE_CREDIT.equals(value) ? "asset" : "channel";
            dictMethods.put(value, new MethodMeta(value, row.getStr("dictLabel", value),
                    StrUtil.blankToDefault(group, defaultGroup), available));
        }
        dictMethods.putIfAbsent(BALANCE, new MethodMeta(BALANCE, "余额", "asset", true));
        dictMethods.putIfAbsent(RECHARGE_CREDIT, new MethodMeta(RECHARGE_CREDIT, "充值金", "asset", true));
        dictMethods.putIfAbsent("WECHAT", new MethodMeta("WECHAT", "微信", "channel", true));
        dictMethods.putIfAbsent("ALIPAY", new MethodMeta("ALIPAY", "支付宝", "channel", true));

        List<MethodMeta> ordered = new ArrayList<>();
        for (String builtIn : List.of(BALANCE, RECHARGE_CREDIT, "WECHAT", "ALIPAY")) {
            ordered.add(dictMethods.remove(builtIn));
        }
        ordered.addAll(dictMethods.values());
        return ordered;
    }

    private List<SceneMeta> clientScenes() {
        Map<String, String> sceneLabels = new LinkedHashMap<>();
        for (JSONObject row : ObjectUtil.defaultIfNull(
                devDictApi.getDictListByParentDictValue(PAY_SCENE), List.<JSONObject>of())) {
            JSONObject ext = parseExt(row.getStr("extJson"));
            String value = normalize(row.getStr("dictValue"));
            if (CLIENT_SCENE_CODES.contains(value) && "client".equalsIgnoreCase(ext.getStr("sceneType"))) {
                sceneLabels.put(value, row.getStr("dictLabel", value));
            }
        }
        return CLIENT_SCENES.stream()
                .map(value -> new SceneMeta(value, sceneLabels.getOrDefault(value, value)))
                .toList();
    }

    /** 没传金额时保持原列表。传了剩余现金后，通道方式必须轮询到商户。 */
    private boolean channelVisible(MethodMeta method, String scene, BigDecimal cashAmount) {
        if (cashAmount == null || method == null || !"channel".equalsIgnoreCase(method.group)) {
            return true;
        }
        if (payChannelRoutingService == null) {
            return false;
        }
        return payChannelRoutingService.hasRoutableMerchant(method.value, scene, cashAmount);
    }

    private PayClientMethodItemResult toClientItem(MethodMeta method) {
        PayClientMethodItemResult item = new PayClientMethodItemResult();
        item.setValue(method.value);
        item.setLabel(method.label);
        item.setGroup(method.group);
        item.setCombinable(BALANCE.equals(method.value));
        return item;
    }

    private String methodLabel(String payMethod) {
        return candidateMethods().stream()
                .filter(method -> method.value.equals(payMethod))
                .map(method -> method.label)
                .findFirst()
                .orElse(StrUtil.blankToDefault(payMethod, "该方式"));
    }

    private JSONObject parseExt(String extJson) {
        if (StrUtil.isBlank(extJson)) {
            return new JSONObject();
        }
        try {
            return JSONUtil.parseObj(extJson);
        } catch (Exception ignored) {
            return new JSONObject();
        }
    }

    private String switchKey(PayClientMethodSwitch item) {
        return switchKey(item.getPayMethod(), item.getPayScene());
    }

    private String switchKey(String payMethod, String payScene) {
        return normalize(payMethod) + "|" + normalize(payScene);
    }

    private String normalize(String value) {
        return StrUtil.isBlank(value) ? value : value.trim().toUpperCase(Locale.ROOT);
    }

    private void requireValidClientScene(String scene) {
        if (!CLIENT_SCENE_CODES.contains(scene)) {
            throw new CommonException("支付场景无效");
        }
    }

    private record MethodMeta(String value, String label, String group, boolean available) {
    }

    private record SceneMeta(String value, String label) {
    }
}
