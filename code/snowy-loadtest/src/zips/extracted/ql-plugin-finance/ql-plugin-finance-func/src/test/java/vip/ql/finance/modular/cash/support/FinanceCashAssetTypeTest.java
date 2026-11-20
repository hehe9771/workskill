package vip.ql.finance.modular.cash.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import vip.ql.finance.modular.cash.entity.FinanceUserCash;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FinanceCashAssetTypeTest {

    static Stream<Arguments> assetCases() {
        return Stream.of(
                Arguments.of(null, 1L, "COMMISSION", "佣金"),
                Arguments.of("", 1L, "COMMISSION", "佣金"),
                Arguments.of("BALANCE", 1L, "COMMISSION", "佣金"),
                Arguments.of(" balance ", 1L, "COMMISSION", "佣金"),
                Arguments.of("COMMISSION", 1L, "COMMISSION", "佣金"),
                Arguments.of(null, null, "BALANCE", "余额"),
                Arguments.of("", null, "BALANCE", "余额"),
                Arguments.of("BALANCE", null, "BALANCE", "余额"),
                Arguments.of("REFUND_CREDIT", 1L, "REFUND_CREDIT", "退款金"),
                Arguments.of("RECHARGE_CREDIT", 1L, "RECHARGE_CREDIT", "充值金"),
                Arguments.of("CASH_EARNINGS", 1L, "CASH_EARNINGS", "现金收益"),
                Arguments.of("FUTURE_ASSET", null, "FUTURE_ASSET", "未知"));
    }

    @ParameterizedTest
    @MethodSource("assetCases")
    void resolvesLegacyAndExplicitAssets(String assetType, Long roleId, String code, String label) {
        assertEquals(code, FinanceCashAssetType.resolve(assetType, roleId));
        FinanceUserCash cash = new FinanceUserCash();
        cash.setAssetType(assetType);
        cash.setRoleId(roleId);
        assertEquals(label, cash.getAssetTypeLabel());
        assertEquals(assetType, cash.getAssetType(), "展示兼容不应改写原记录");
    }

    @Test
    void serializesLabelForAdminListAndDetail() throws Exception {
        FinanceUserCash cash = new FinanceUserCash();
        cash.setRoleId(1L);
        cash.setAssetType("BALANCE");
        var json = new ObjectMapper().readTree(new ObjectMapper().writeValueAsString(cash));
        assertEquals("佣金", json.get("assetTypeLabel").asText());
        assertEquals("BALANCE", json.get("assetType").asText());
    }
}
