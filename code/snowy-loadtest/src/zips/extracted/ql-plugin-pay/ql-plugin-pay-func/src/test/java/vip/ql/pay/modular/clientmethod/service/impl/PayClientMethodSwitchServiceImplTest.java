/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.clientmethod.service.impl;

import cn.hutool.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.biz.api.PayMethodMetaApi;
import vip.ql.common.exception.CommonException;
import vip.ql.dev.api.DevDictApi;
import vip.ql.pay.modular.channel.entity.PayPlugin;
import vip.ql.pay.modular.channel.entity.PayRouteRule;
import vip.ql.pay.modular.channel.mapper.PayPluginConfigMapper;
import vip.ql.pay.modular.channel.mapper.PayPluginMapper;
import vip.ql.pay.modular.channel.mapper.PayRouteRuleMapper;
import vip.ql.pay.modular.clientmethod.entity.PayClientMethodSwitch;
import vip.ql.pay.modular.clientmethod.mapper.PayClientMethodSwitchMapper;
import vip.ql.pay.modular.clientmethod.param.PayClientMethodSwitchSaveItem;
import vip.ql.pay.modular.clientmethod.result.PayClientMethodsResult;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PayClientMethodSwitchServiceImplTest {

    private PayClientMethodSwitchMapper switchMapper;
    private PayPluginConfigMapper pluginConfigMapper;
    private PayPluginMapper pluginMapper;
    private PayRouteRuleMapper routeRuleMapper;
    private DevDictApi devDictApi;
    private PayMethodMetaApi payMethodMetaApi;
    private PayClientMethodSwitchServiceImpl service;

    @BeforeEach
    void setUp() {
        switchMapper = mock(PayClientMethodSwitchMapper.class);
        pluginConfigMapper = mock(PayPluginConfigMapper.class);
        pluginMapper = mock(PayPluginMapper.class);
        routeRuleMapper = mock(PayRouteRuleMapper.class);
        devDictApi = mock(DevDictApi.class);
        payMethodMetaApi = mock(PayMethodMetaApi.class);
        service = new PayClientMethodSwitchServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", switchMapper);
        ReflectionTestUtils.setField(service, "payClientMethodSwitchMapper", switchMapper);
        ReflectionTestUtils.setField(service, "payPluginConfigMapper", pluginConfigMapper);
        ReflectionTestUtils.setField(service, "payPluginMapper", pluginMapper);
        ReflectionTestUtils.setField(service, "payRouteRuleMapper", routeRuleMapper);
        ReflectionTestUtils.setField(service, "devDictApi", devDictApi);
        ReflectionTestUtils.setField(service, "payMethodMetaApi", payMethodMetaApi);

        when(devDictApi.getDictListByParentDictValue("PAY_METHOD")).thenReturn(methodDicts());
        when(devDictApi.getDictListByParentDictValue("PAY_SCENE")).thenReturn(sceneDicts());
        when(pluginConfigMapper.selectList(any())).thenReturn(List.of());
        when(pluginMapper.selectList(any())).thenReturn(List.of());
        when(routeRuleMapper.selectList(any())).thenReturn(List.of());
    }

    @Test
    void matrixIncludesRechargeCreditAsConfigurableAsset() {
        when(switchMapper.selectList(any())).thenReturn(List.of());

        var rows = service.matrix().getRows();

        assertEquals(List.of("BALANCE", "RECHARGE_CREDIT", "WECHAT", "ALIPAY"),
                rows.stream().map(row -> row.getValue()).limit(4).toList());
        assertEquals("充值金", rows.get(1).getLabel());
        assertEquals("asset", rows.get(1).getGroup());
        assertTrue(rows.get(1).getConfigurable());
    }

    @Test
    void listForClientReturnsOnlyEnabledAndAvailableMethods() {
        when(switchMapper.selectList(any())).thenReturn(List.of(
                switchRow("WECHAT", "MINI_PROGRAM", true),
                switchRow("ALIPAY", "MINI_PROGRAM", false),
                switchRow("LESHUA", "MINI_PROGRAM", true)));

        PayClientMethodsResult result = service.listForClient("MINI_PROGRAM");

        assertEquals("MINI_PROGRAM", result.getScene());
        assertEquals(List.of("WECHAT"),
                result.getMethods().stream().map(item -> item.getValue()).toList());
    }

    @Test
    void listForClientExposesDesignCombinableSemantics() {
        when(switchMapper.selectList(any())).thenReturn(List.of(
                switchRow("BALANCE", "MINI_PROGRAM", true),
                switchRow("WECHAT", "MINI_PROGRAM", true)));

        PayClientMethodsResult result = service.listForClient("MINI_PROGRAM");

        assertTrue(result.getBalanceCombinable());
        assertTrue(result.getMethods().stream()
                .filter(item -> "BALANCE".equals(item.getValue()))
                .findFirst().orElseThrow().getCombinable());
        assertFalse(result.getMethods().stream()
                .filter(item -> "WECHAT".equals(item.getValue()))
                .findFirst().orElseThrow().getCombinable());
    }

    @Test
    void matrixIncludesExactlyTheSixSupportedClientScenes() {
        when(switchMapper.selectList(any())).thenReturn(List.of());

        assertEquals(List.of("MINI_PROGRAM", "WECHAT_H5", "H5", "APP", "PC", "AUTH_CODE"),
                service.matrix().getColumns().stream().map(column -> column.getValue()).toList());
    }

    @Test
    void listForClientRejectsUnknownScene() {
        CommonException exception = assertThrows(CommonException.class,
                () -> service.listForClient("OFFLINE_RECEIPT"));

        assertEquals("支付场景无效", exception.getMessage());
    }

    @Test
    void listForClientAllowsThirdPartyMethodThroughEnabledPluginAndRoute() {
        PayPlugin plugin = new PayPlugin();
        plugin.setPluginCode("LESHUA");
        plugin.setStatus(1);
        PayRouteRule routeRule = new PayRouteRule();
        routeRule.setPluginCode("LESHUA");
        routeRule.setStatus(1);
        when(pluginMapper.selectList(any())).thenReturn(List.of(plugin));
        when(routeRuleMapper.selectList(any())).thenReturn(List.of(routeRule));
        when(switchMapper.selectList(any())).thenReturn(List.of(
                switchRow("LESHUA", "MINI_PROGRAM", true)));

        PayClientMethodsResult result = service.listForClient("MINI_PROGRAM");

        assertEquals(List.of("LESHUA"),
                result.getMethods().stream().map(item -> item.getValue()).toList());
    }

    @Test
    void validateRejectsDisabledMethodWithConfiguredLabel() {
        when(switchMapper.selectList(any())).thenReturn(List.of(
                switchRow("WECHAT", "MINI_PROGRAM", true)));

        CommonException exception = assertThrows(CommonException.class,
                () -> service.validate("MINI_PROGRAM", "ALIPAY"));

        assertEquals("当前终端不支持支付宝支付", exception.getMessage());
    }

    @Test
    void validateCombinedRejectsWhenBalanceIsDisabled() {
        when(switchMapper.selectList(any())).thenReturn(List.of(
                switchRow("WECHAT", "MINI_PROGRAM", true),
                switchRow("BALANCE", "MINI_PROGRAM", false)));

        CommonException exception = assertThrows(CommonException.class,
                () -> service.validateCombined("MINI_PROGRAM", "WECHAT", true));

        assertEquals("当前终端不支持余额组合支付", exception.getMessage());
    }

    @Test
    void saveSynchronizesEnabledMethodsForEveryClientScene() {
        PayClientMethodSwitch existing = switchRow("WECHAT", "MINI_PROGRAM", false);
        existing.setId(1L);
        PayClientMethodSwitch stale = switchRow("ALIPAY", "APP", true);
        stale.setId(2L);
        when(switchMapper.selectList(any())).thenReturn(List.of(existing, stale));
        when(switchMapper.updateById(any())).thenReturn(1);
        when(switchMapper.insert(any())).thenReturn(1);

        service.save(List.of(
                saveItem("WECHAT", "MINI_PROGRAM", true),
                saveItem("BALANCE", "MINI_PROGRAM", true),
                saveItem("LESHUA", "MINI_PROGRAM", true),
                saveItem("VOUCHER", "APP", true)));

        verify(payMethodMetaApi).syncClientSceneAllowedMethods(Map.of(
                "MINI_PROGRAM", List.of("WECHAT", "BALANCE"),
                "WECHAT_H5", List.of(),
                "H5", List.of(),
                "APP", List.of(),
                "PC", List.of(),
                "AUTH_CODE", List.of()));
        assertFalse(stale.getEnabled());
    }

    private static PayClientMethodSwitch switchRow(String method, String scene, boolean enabled) {
        PayClientMethodSwitch row = new PayClientMethodSwitch();
        row.setPayMethod(method);
        row.setPayScene(scene);
        row.setEnabled(enabled);
        return row;
    }

    private static PayClientMethodSwitchSaveItem saveItem(String method, String scene, boolean enabled) {
        PayClientMethodSwitchSaveItem item = new PayClientMethodSwitchSaveItem();
        item.setPayMethod(method);
        item.setPayScene(scene);
        item.setEnabled(enabled);
        return item;
    }

    private static List<JSONObject> methodDicts() {
        return List.of(
                dict("BALANCE", "余额", "{\"group\":\"asset\",\"enabled\":true}"),
                dict("WECHAT", "微信", "{\"group\":\"channel\",\"enabled\":true}"),
                dict("ALIPAY", "支付宝", "{\"group\":\"channel\",\"enabled\":true}"),
                dict("LESHUA", "乐刷", "{\"group\":\"channel\",\"enabled\":true,\"pluginCode\":\"LESHUA\"}"));
    }

    private static List<JSONObject> sceneDicts() {
        return List.of(
                dict("MINI_PROGRAM", "微信小程序", "{\"sceneType\":\"client\"}"),
                dict("WECHAT_H5", "微信H5", "{\"sceneType\":\"client\"}"),
                dict("H5", "H5", "{\"sceneType\":\"client\"}"),
                dict("APP", "APP", "{\"sceneType\":\"client\"}"),
                dict("PC", "PC", "{\"sceneType\":\"client\"}"),
                dict("AUTH_CODE", "付款码", "{\"sceneType\":\"client\"}"),
                dict("LEGACY_CLIENT", "旧客户端", "{\"sceneType\":\"client\"}"),
                dict("OFFLINE_RECEIPT", "线下收款", "{\"sceneType\":\"biz\"}"));
    }

    private static JSONObject dict(String value, String label, String extJson) {
        return new JSONObject()
                .set("dictValue", value)
                .set("dictLabel", label)
                .set("extJson", extJson);
    }
}
