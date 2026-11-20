/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.paymethod.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vip.ql.biz.modular.dict.entity.BizDict;
import vip.ql.biz.modular.dict.enums.BizDictCategoryEnum;
import vip.ql.biz.modular.dict.mapper.BizDictMapper;
import vip.ql.biz.modular.paymethod.result.PayMethodOptionResult;
import vip.ql.biz.modular.paymethod.result.PaySceneOptionResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PayMethodMetaServiceImplTest {

    @Mock
    private BizDictMapper bizDictMapper;

    @InjectMocks
    private PayMethodMetaServiceImpl payMethodMetaService;

    @BeforeEach
    void setUp() {
        when(bizDictMapper.selectList(org.mockito.ArgumentMatchers.any())).thenReturn(sampleDictList());
        payMethodMetaService.refreshCache();
    }

    @Test
    void options_clientSceneType_unionsClientScenesOnly() {
        List<PayMethodOptionResult> options = payMethodMetaService.options("client");
        assertEquals(List.of("WECHAT", "ALIPAY", "BALANCE"),
                options.stream().map(PayMethodOptionResult::getValue).toList());
        assertTrue(options.stream().noneMatch(item -> "CASH".equals(item.getValue())));
        assertTrue(options.stream().noneMatch(item -> "BANK".equals(item.getValue())));
    }

    @Test
    void options_bizSceneType_includesOfflineMethods() {
        List<String> values = payMethodMetaService.options("BIZ").stream()
                .map(PayMethodOptionResult::getValue)
                .toList();
        assertTrue(values.contains("CASH"));
        assertTrue(values.contains("BANK"));
        assertTrue(values.contains("BALANCE"));
    }

    @Test
    void options_unknownScene_stillRejected() {
        assertThrows(Exception.class, () -> payMethodMetaService.options("NOT_A_SCENE"));
    }

    @Test
    void options_offlineReceipt_returnsFourMethods() {
        List<PayMethodOptionResult> options = payMethodMetaService.options("OFFLINE_RECEIPT");
        assertEquals(4, options.size());
        assertEquals("WECHAT", options.get(0).getValue());
        assertEquals("CASH", options.get(3).getValue());
    }

    @Test
    void normalize_legacyWechat_mapsToWechat() {
        assertEquals("WECHAT", payMethodMetaService.normalize("wechat"));
        assertEquals("LESHUA", payMethodMetaService.normalize("LESHUA_WX"));
    }

    @Test
    void resolveRollup_leshua_isThirdParty() {
        assertEquals("third_party", payMethodMetaService.resolveRollup("LESHUA"));
        assertEquals("wechat", payMethodMetaService.resolveRollup("WECHAT"));
    }

    @Test
    void validate_rejectsCashInMiniProgram() {
        assertThrows(Exception.class, () -> payMethodMetaService.validate("MINI_PROGRAM", "CASH"));
    }

    @Test
    void resolveStorageCodes_wechat_includesLegacy() {
        assertTrue(payMethodMetaService.resolveStorageCodes("WECHAT").contains("20"));
        assertTrue(payMethodMetaService.resolveStorageCodes("wechat").contains("WXPAY"));
    }

    @Test
    void sceneOptions_client_filtersBizScenes() {
        List<PaySceneOptionResult> scenes = payMethodMetaService.sceneOptions("client");
        assertFalse(scenes.isEmpty());
        assertTrue(scenes.stream().anyMatch(item -> "MINI_PROGRAM".equals(item.getValue())));
        assertTrue(scenes.stream().noneMatch(item -> "OFFLINE_RECEIPT".equals(item.getValue())));
    }

    @Test
    void options_includeStorageCodes() {
        PayMethodOptionResult wechat = payMethodMetaService.options("ORDER_FILTER").stream()
                .filter(item -> "WECHAT".equals(item.getValue()))
                .findFirst()
                .orElseThrow();
        assertNotNull(wechat.getStorageCodes());
        assertTrue(wechat.getStorageCodes().contains("20"));
    }

    @Test
    void optionsUnion_channel_usesMethodsConfiguredOnAnyScene() {
        List<PayMethodOptionResult> options = payMethodMetaService.optionsUnion("channel");
        assertEquals(List.of("WECHAT", "ALIPAY"),
                options.stream().map(PayMethodOptionResult::getValue).toList());
        assertTrue(options.stream().noneMatch(item -> "BALANCE".equals(item.getValue())));
        assertTrue(options.stream().noneMatch(item -> "CASH".equals(item.getValue())));
        assertTrue(options.stream().noneMatch(item -> "LESHUA".equals(item.getValue())));
    }

    private List<BizDict> sampleDictList() {
        BizDict sceneRoot = dict("scene-root", "0", "支付场景", "PAY_SCENE", 150, null);
        BizDict methodRoot = dict("method-root", "0", "支付方式", "PAY_METHOD", 151, null);
        BizDict offlineScene = dict("scene-offline", "scene-root", "线下收款", "OFFLINE_RECEIPT", 7,
                "{\"sceneType\":\"biz\",\"allowedMethods\":[\"WECHAT\",\"ALIPAY\",\"BANK\",\"CASH\"],\"mode\":\"multi\"}");
        BizDict miniScene = dict("scene-mini", "scene-root", "微信小程序", "MINI_PROGRAM", 1,
                "{\"sceneType\":\"client\",\"allowedMethods\":[\"WECHAT\",\"ALIPAY\",\"BALANCE\"],\"mode\":\"single\"}");
        BizDict wechat = dict("m-wechat", "method-root", "微信", "WECHAT", 10,
                "{\"group\":\"channel\",\"rollup\":\"wechat\",\"enabled\":true,\"legacyAliases\":[\"wechat\",\"20\",\"WXPAY\"],\"payPlatformCodes\":[\"WXPAY\",\"WECHAT\"]}");
        BizDict alipay = dict("m-alipay", "method-root", "支付宝", "ALIPAY", 20,
                "{\"group\":\"channel\",\"rollup\":\"alipay\",\"enabled\":true,\"legacyAliases\":[\"alipay\",\"30\"]}");
        BizDict bank = dict("m-bank", "method-root", "银行卡", "BANK", 120,
                "{\"group\":\"offline\",\"rollup\":\"bank\",\"enabled\":true,\"legacyAliases\":[\"bank\"]}");
        BizDict cash = dict("m-cash", "method-root", "现金", "CASH", 130,
                "{\"group\":\"offline\",\"rollup\":\"cash\",\"enabled\":true,\"legacyAliases\":[\"cash\"]}");
        BizDict balance = dict("m-balance", "method-root", "余额", "BALANCE", 90,
                "{\"group\":\"asset\",\"rollup\":\"balance\",\"enabled\":true}");
        BizDict leshua = dict("m-leshua", "method-root", "乐刷", "LESHUA", 70,
                "{\"group\":\"channel\",\"rollup\":\"third_party\",\"enabled\":true,\"legacyAliases\":[\"LESHUA_WX\"],\"payPlatformCodes\":[\"LESHUA_WX\"]}");
        BizDict orderFilter = dict("scene-order", "scene-root", "订单列表筛选", "ORDER_FILTER", 9,
                "{\"sceneType\":\"biz\",\"allowedMethods\":[\"WECHAT\",\"ALIPAY\",\"BALANCE\"],\"mode\":\"single\"}");
        return List.of(sceneRoot, methodRoot, offlineScene, miniScene, orderFilter, wechat, alipay, bank, cash, balance, leshua);
    }

    private BizDict dict(String id, String parentId, String label, String value, int sortCode, String extJson) {
        BizDict dict = new BizDict();
        dict.setId(id);
        dict.setParentId(parentId);
        dict.setDictLabel(label);
        dict.setDictValue(value);
        dict.setSortCode(sortCode);
        dict.setExtJson(extJson);
        dict.setCategory(BizDictCategoryEnum.BIZ.getValue());
        return dict;
    }
}
