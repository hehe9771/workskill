/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.paymethod.provider;

import cn.hutool.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.biz.modular.dict.entity.BizDict;
import vip.ql.biz.modular.dict.enums.BizDictCategoryEnum;
import vip.ql.biz.modular.dict.mapper.BizDictMapper;
import vip.ql.biz.modular.paymethod.service.PayMethodMetaService;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PayMethodMetaApiProviderTest {

    private BizDictMapper bizDictMapper;
    private PayMethodMetaService payMethodMetaService;
    private PayMethodMetaApiProvider provider;

    @BeforeEach
    void setUp() {
        bizDictMapper = mock(BizDictMapper.class);
        payMethodMetaService = mock(PayMethodMetaService.class);
        provider = new PayMethodMetaApiProvider();
        ReflectionTestUtils.setField(provider, "bizDictMapper", bizDictMapper);
        ReflectionTestUtils.setField(provider, "payMethodMetaService", payMethodMetaService);
    }

    @Test
    void syncClientSceneAllowedMethods_updatesAllowedMethodsAndComboRule() {
        BizDict root = dict("scene-root", "0", "支付场景", "PAY_SCENE", null);
        BizDict scene = dict("scene-mini", "scene-root", "微信小程序", "MINI_PROGRAM",
                "{\"sceneType\":\"client\",\"allowedMethods\":[\"WECHAT\"],\"mode\":\"single\",\"other\":true}");
        when(bizDictMapper.selectList(any())).thenReturn(List.of(root, scene));
        when(bizDictMapper.updateById(any(BizDict.class))).thenReturn(1);

        provider.syncClientSceneAllowedMethods(Map.of("MINI_PROGRAM", List.of("WECHAT", "BALANCE")));

        ArgumentCaptor<BizDict> captor = ArgumentCaptor.forClass(BizDict.class);
        verify(bizDictMapper).updateById(captor.capture());
        JSONObject ext = new JSONObject(captor.getValue().getExtJson());
        assertEquals(List.of("WECHAT", "BALANCE"), ext.getJSONArray("allowedMethods").toList(String.class));
        assertEquals("combo", ext.getStr("mode"));
        assertEquals(Boolean.TRUE, ext.getJSONObject("comboRule").getBool("balanceCombinable"));
        assertEquals(1, ext.getJSONObject("comboRule").getInt("maxChannelCount"));
        assertTrue(ext.getBool("other"));
        verify(payMethodMetaService).refreshCache();
    }

    @Test
    void refreshCache_delegatesToService() {
        provider.refreshCache();

        verify(payMethodMetaService).refreshCache();
    }

    private BizDict dict(String id, String parentId, String label, String value, String extJson) {
        BizDict dict = new BizDict();
        dict.setId(id);
        dict.setParentId(parentId);
        dict.setDictLabel(label);
        dict.setDictValue(value);
        dict.setExtJson(extJson);
        dict.setCategory(BizDictCategoryEnum.BIZ.getValue());
        return dict;
    }
}
