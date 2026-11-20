package vip.ql.finance.modular.agentdeposit.service.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.agentdeposit.result.FinanceAgentDepositConfigResult;
import vip.ql.shopconfig.core.enums.ShopConfigSettingKeyEnum;
import vip.ql.shopconfig.modular.setting.service.ShopConfigSettingService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FinanceAgentDepositConfigServiceImplTest {

    private ShopConfigSettingService shopConfigSettingService;
    private FinanceAgentDepositConfigServiceImpl service;

    @BeforeEach
    void setUp() {
        shopConfigSettingService = mock(ShopConfigSettingService.class);
        service = new FinanceAgentDepositConfigServiceImpl();
        ReflectionTestUtils.setField(service, "shopConfigSettingService", shopConfigSettingService);
    }

    @Test
    void getConfigUsesDefaultsWhenConfigIsEmpty() {
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.AGENT_DEPOSIT.getValue()))
                .thenReturn(JSONUtil.createObj());

        FinanceAgentDepositConfigResult result = service.getConfig();

        assertEquals(0, new BigDecimal("50000").compareTo(result.getProvince()));
        assertEquals(0, new BigDecimal("20000").compareTo(result.getCity()));
        assertEquals(0, new BigDecimal("5000").compareTo(result.getDistrict()));
        assertEquals(7, result.getFreezeDays());
    }

    @Test
    void saveConfigPersistsValidatedJsonToAgentDepositKey() {
        FinanceAgentDepositConfigResult config = new FinanceAgentDepositConfigResult();
        config.setProvince(new BigDecimal("60000"));
        config.setCity(new BigDecimal("25000"));
        config.setDistrict(new BigDecimal("8000"));
        config.setFreezeDays(10);

        service.saveConfig(config);

        ArgumentCaptor<JSONObject> jsonCaptor = ArgumentCaptor.forClass(JSONObject.class);
        verify(shopConfigSettingService).setJson(
                org.mockito.ArgumentMatchers.eq(ShopConfigSettingKeyEnum.AGENT_DEPOSIT.getValue()),
                jsonCaptor.capture());
        assertEquals(new BigDecimal("60000"), jsonCaptor.getValue().getBigDecimal("province"));
        assertEquals(new BigDecimal("25000"), jsonCaptor.getValue().getBigDecimal("city"));
        assertEquals(new BigDecimal("8000"), jsonCaptor.getValue().getBigDecimal("district"));
        assertEquals(10, jsonCaptor.getValue().getInt("freezeDays"));
    }

    @Test
    void saveConfigRejectsNegativeFreezeDays() {
        FinanceAgentDepositConfigResult config = new FinanceAgentDepositConfigResult();
        config.setProvince(new BigDecimal("60000"));
        config.setCity(new BigDecimal("25000"));
        config.setDistrict(new BigDecimal("8000"));
        config.setFreezeDays(-1);

        assertThrows(CommonException.class, () -> service.saveConfig(config));
    }

    @Test
    void saveConfigRejectsNonPositiveAmount() {
        FinanceAgentDepositConfigResult config = new FinanceAgentDepositConfigResult();
        config.setProvince(new BigDecimal("60000"));
        config.setCity(BigDecimal.ZERO);
        config.setDistrict(new BigDecimal("8000"));

        assertThrows(CommonException.class, () -> service.saveConfig(config));
    }
}
