package vip.ql.finance.modular.currency.service.impl;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.dev.api.DevDictApi;
import vip.ql.finance.modular.currency.entity.FinanceCurrencyConfig;
import vip.ql.finance.modular.currency.mapper.FinanceCurrencyConfigMapper;
import vip.ql.finance.modular.currency.param.FinanceCurrencyConfigAddParam;
import vip.ql.finance.modular.currency.param.FinanceCurrencyConfigEditParam;
import vip.ql.finance.modular.currency.service.FinanceCurrencyConvertService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinanceCurrencyConfigServiceImplAssetOptionsTest {

    @Mock
    FinanceCurrencyConfigMapper mapper;

    @Mock
    DevDictApi devDictApi;

    @Mock
    FinanceCurrencyConvertService financeCurrencyConvertService;

    @InjectMocks
    FinanceCurrencyConfigServiceImpl service;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(
                new MapperBuilderAssistant(new MybatisConfiguration(), ""), FinanceCurrencyConfig.class);
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
    }

    @Test
    void listAssetOptions_filtersDisabledNonAssetAndOccupiedCodes() {
        when(devDictApi.getDictListByParentDictValue("PAY_METHOD")).thenReturn(List.of(
                dict("VOUCHER", "券", "{\"group\":\"asset\",\"enabled\":true}"),
                dict("POINTS", "积分", "{\"group\":\"asset\",\"enabled\":false}"),
                dict("WECHAT", "微信", "{\"group\":\"channel\",\"enabled\":true}"),
                dict("BALANCE", "余额", "{\"group\":\"asset\",\"enabled\":true}")
        ));
        FinanceCurrencyConfig occupied = new FinanceCurrencyConfig();
        occupied.setCurrencyCode(" voucher ");
        when(mapper.selectList(any())).thenReturn(List.of(occupied));
        when(financeCurrencyConvertService.normalizeCode(" voucher ")).thenReturn("VOUCHER");

        var options = service.listAssetOptions();

        assertEquals(1, options.size());
        assertEquals("BALANCE", options.get(0).getValue());
        assertEquals("余额", options.get(0).getLabel());
    }

    @Test
    void add_rejectsCnyAndInvalidRateAndNonAssetCode() {
        when(devDictApi.getDictListByParentDictValue("PAY_METHOD")).thenReturn(List.of(
                dict("VOUCHER", "券", "{\"group\":\"asset\",\"enabled\":true}")
        ));
        when(financeCurrencyConvertService.normalizeCode(any())).thenAnswer(invocation ->
                invocation.<String>getArgument(0).trim().toUpperCase());

        FinanceCurrencyConfigAddParam cny = param("CNY", BigDecimal.ONE);
        FinanceCurrencyConfigAddParam badRate = param("VOUCHER", BigDecimal.ZERO);
        FinanceCurrencyConfigAddParam nonAsset = param("WECHAT", BigDecimal.ONE);

        assertThrows(CommonException.class, () -> service.add(cny));
        assertThrows(CommonException.class, () -> service.add(badRate));
        assertThrows(CommonException.class, () -> service.add(nonAsset));
    }

    @Test
    void add_balance_rejectsActiveLegacyCnyConfig() {
        when(devDictApi.getDictListByParentDictValue("PAY_METHOD")).thenReturn(List.of(
                dict("BALANCE", "余额", "{\"group\":\"asset\",\"enabled\":true}")
        ));
        when(financeCurrencyConvertService.normalizeCode("BALANCE")).thenReturn("BALANCE");
        when(mapper.selectCount(any())).thenReturn(1L);

        assertThrows(CommonException.class, () -> service.add(param("BALANCE", BigDecimal.ONE)));
    }

    @Test
    void listAssetOptions_filtersBalanceWhenLegacyCnyIsOccupied() {
        when(devDictApi.getDictListByParentDictValue("PAY_METHOD")).thenReturn(List.of(
                dict("BALANCE", "余额", "{\"group\":\"asset\",\"enabled\":true}")
        ));
        FinanceCurrencyConfig occupied = new FinanceCurrencyConfig();
        occupied.setCurrencyCode("CNY");
        when(mapper.selectList(any())).thenReturn(List.of(occupied));
        when(financeCurrencyConvertService.normalizeCode("CNY")).thenReturn("BALANCE");

        assertEquals(0, service.listAssetOptions().size());
    }

    @Test
    void edit_succeedsWhenExistingPayMethodWasDisabledOrRemoved() {
        FinanceCurrencyConfig existing = new FinanceCurrencyConfig();
        existing.setId(1L);
        existing.setCurrencyCode("VOUCHER");
        when(mapper.selectById(1L)).thenReturn(existing);

        FinanceCurrencyConfigEditParam edit = new FinanceCurrencyConfigEditParam();
        edit.setId(1L);
        edit.setCurrencyCode("VOUCHER");
        edit.setCurrencyName("券");
        edit.setConversionRate(new BigDecimal("0.10"));

        service.edit(edit);

        verifyNoInteractions(devDictApi);
    }

    @Test
    void edit_ignoresAttemptedCurrencyCodeChange() {
        FinanceCurrencyConfig existing = new FinanceCurrencyConfig();
        existing.setId(1L);
        existing.setCurrencyCode("VOUCHER");
        when(mapper.selectById(1L)).thenReturn(existing);

        FinanceCurrencyConfigEditParam edit = new FinanceCurrencyConfigEditParam();
        edit.setId(1L);
        edit.setCurrencyCode("POINTS");
        edit.setCurrencyName("券");
        edit.setConversionRate(new BigDecimal("0.10"));

        service.edit(edit);

        assertEquals("VOUCHER", existing.getCurrencyCode());
        assertEquals("N", existing.getIsCash());
        verify(mapper).updateById(existing);
        verifyNoInteractions(financeCurrencyConvertService, devDictApi);
    }

    @Test
    void edit_normalizesIsCashYes() {
        FinanceCurrencyConfig existing = new FinanceCurrencyConfig();
        existing.setId(1L);
        existing.setCurrencyCode("VOUCHER");
        when(mapper.selectById(1L)).thenReturn(existing);

        FinanceCurrencyConfigEditParam edit = new FinanceCurrencyConfigEditParam();
        edit.setId(1L);
        edit.setCurrencyCode("VOUCHER");
        edit.setCurrencyName("券");
        edit.setConversionRate(new BigDecimal("0.10"));
        edit.setIsCash("y");

        service.edit(edit);

        assertEquals("Y", existing.getIsCash());
    }

    @Test
    void edit_rejectsInvalidIsCash() {
        FinanceCurrencyConfig existing = new FinanceCurrencyConfig();
        existing.setId(1L);
        existing.setCurrencyCode("VOUCHER");
        when(mapper.selectById(1L)).thenReturn(existing);

        FinanceCurrencyConfigEditParam edit = new FinanceCurrencyConfigEditParam();
        edit.setId(1L);
        edit.setCurrencyCode("VOUCHER");
        edit.setCurrencyName("券");
        edit.setConversionRate(new BigDecimal("0.10"));
        edit.setIsCash("MAYBE");

        assertThrows(CommonException.class, () -> service.edit(edit));
    }

    private static FinanceCurrencyConfigAddParam param(String code, BigDecimal rate) {
        FinanceCurrencyConfigAddParam param = new FinanceCurrencyConfigAddParam();
        param.setCurrencyCode(code);
        param.setCurrencyName(code);
        param.setConversionRate(rate);
        return param;
    }

    private static JSONObject dict(String value, String label, String extJson) {
        JSONObject row = new JSONObject();
        row.set("dictValue", value);
        row.set("dictLabel", label);
        row.set("extJson", extJson);
        return row;
    }
}
