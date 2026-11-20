package vip.ql.pay.modular.ali.service.impl;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PayAliTransferSceneTest {

    @Test
    void reportInfoKeepsTypeAndContentInOneObject() {
        PayAliServiceImpl service = new PayAliServiceImpl();
        JSONObject biz = JSONUtil.createObj();

        ReflectionTestUtils.invokeMethod(service, "applyTransferScene", biz);

        JSONArray infos = biz.getJSONArray("transfer_scene_report_infos");
        assertEquals(1, infos.size());
        JSONObject info = infos.getJSONObject(0);
        assertEquals("结算款项名称", info.getStr("info_type"));
        assertEquals("仓储配送费", info.getStr("info_content"));
    }
}
