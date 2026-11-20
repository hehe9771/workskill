package vip.ql.member.modular.user.service.impl;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 列表页调用 enrichRoleCodesJson 三参重载时 openTime/region map 为 null，不能 NPE。
 */
class MemberUserEnrichRoleCodesJsonTest {

    @Test
    void listOverloadWithPrimaryCodeDoesNotNpeOnNullOpenTimeMaps() {
        MemberUserServiceImpl service = new MemberUserServiceImpl();
        Map<String, String> nameMap = Map.of("deliveryStation", "配送站");

        String json = assertDoesNotThrow(() -> (String) ReflectionTestUtils.invokeMethod(
                service,
                "enrichRoleCodesJson",
                null,
                "deliveryStation",
                nameMap));

        JSONArray arr = JSONUtil.parseArray(json);
        assertEquals(1, arr.size());
        assertEquals("deliveryStation", arr.getJSONObject(0).getStr("beneficiaryCode"));
        assertEquals("配送站", arr.getJSONObject(0).getStr("roleName"));
        assertFalse(arr.getJSONObject(0).containsKey("createTime"));
    }

    @Test
    void listOverloadWithExistingRoleJsonDoesNotNpeOnNullMaps() {
        MemberUserServiceImpl service = new MemberUserServiceImpl();
        String input = "[{\"beneficiaryCode\":\"shareholder\",\"roleName\":\"股东\"}]";

        String json = assertDoesNotThrow(() -> (String) ReflectionTestUtils.invokeMethod(
                service,
                "enrichRoleCodesJson",
                input,
                "deliveryStation",
                Map.of("deliveryStation", "配送站", "shareholder", "股东")));

        JSONArray arr = JSONUtil.parseArray(json);
        assertEquals(2, arr.size());
        assertTrue(arr.stream().anyMatch(o -> "deliveryStation".equals(JSONUtil.parseObj(o).getStr("beneficiaryCode"))));
        assertTrue(arr.stream().anyMatch(o -> "shareholder".equals(JSONUtil.parseObj(o).getStr("beneficiaryCode"))));
    }

    @Test
    void detailMapsStillAttachOpenTimeAndRegion() {
        MemberUserServiceImpl service = new MemberUserServiceImpl();
        String json = (String) ReflectionTestUtils.invokeMethod(
                service,
                "enrichRoleCodesJson",
                null,
                "deliveryStation",
                Map.of("deliveryStation", "配送站"),
                Collections.emptyMap(),
                Map.of("deliveryStation", "2026-08-01 10:00:00"),
                Collections.emptyMap(),
                Map.of("deliveryStation", "湖南省/长沙市"));

        JSONArray arr = JSONUtil.parseArray(json);
        assertEquals(1, arr.size());
        assertEquals("2026-08-01 10:00:00", arr.getJSONObject(0).getStr("createTime"));
        assertEquals("湖南省/长沙市", arr.getJSONObject(0).getStr("regionText"));
    }
}
