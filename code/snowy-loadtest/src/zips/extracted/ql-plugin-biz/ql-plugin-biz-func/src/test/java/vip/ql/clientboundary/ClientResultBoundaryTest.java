package vip.ql.clientboundary;

import org.junit.jupiter.api.Test;
import vip.ql.finance.modular.cash.result.FinanceUserCashClientResult;
import vip.ql.marketing.modular.giftcard.result.MarketingGiftcardClientProductResult;
import vip.ql.marketing.modular.giftcard.result.MarketingGiftcardClientVerifyResult;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ClientResultBoundaryTest {

    @Test
    void withdrawalResultContainsOnlyClientFacingFields() {
        assertEquals(Set.of("id", "cashNo", "money", "serviceFee", "actualMoney",
                "applyStatus", "payStatus", "createTime"), fields(FinanceUserCashClientResult.class));
    }

    @Test
    void giftcardResultsExcludeInternalIdentifiersAndIssuanceStatistics() {
        assertNoFields(MarketingGiftcardClientVerifyResult.class,
                Set.of("tenantId", "batchId", "totalCount", "usedCount", "codeId", "status", "sortCode"));
        assertNoFields(MarketingGiftcardClientProductResult.class,
                Set.of("id", "tenantId", "giftcardId", "sortCode", "createTime", "createUser", "updateTime", "updateUser"));
    }

    private static void assertNoFields(Class<?> type, Set<String> forbidden) {
        Set<String> names = fields(type);
        forbidden.forEach(field -> assertFalse(names.contains(field),
                () -> type.getSimpleName() + " must not expose " + field));
    }

    private static Set<String> fields(Class<?> type) {
        return Arrays.stream(type.getDeclaredFields()).map(Field::getName).collect(Collectors.toSet());
    }
}
