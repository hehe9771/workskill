package vip.ql.member.modular.log.support;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MemberLogMonthRouterTest {

    private final MemberLogMonthRouter router = new MemberLogMonthRouter(new MemberLogArchiveSupport(null));

    @Test
    void monthTableUsesCreateTimeMonth() {
        Date time = date(2026, 10, 5);
        assertEquals("member_balance_log_202610", router.monthTable("member_balance_log", time));
        assertEquals("member_subsidy_log_202610", router.monthTable("member_subsidy_log", time));
        assertEquals("member_refund_fund_log_202610", router.monthTable("member_refund_fund_log", time));
        assertEquals("member_points_log_202610", router.monthTable("member_points_log", time));
        assertEquals("yuanbao_log_202610", router.monthTable("yuanbao_log", time));
    }

    @Test
    void idempotentTablesAreCurrentAndPreviousMonth() {
        List<String> tables = router.idempotentTables("member_balance_log", date(2026, 10, 5));
        assertEquals(List.of("member_balance_log_202610", "member_balance_log_202609"), tables);
    }

    @Test
    void rejectsUnknownBaseTable() {
        assertThrows(CommonException.class, () -> router.monthTable("member_order_log", date(2026, 10, 5)));
    }

    private static Date date(int year, int month, int day) {
        return Date.from(LocalDate.of(year, month, day).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
