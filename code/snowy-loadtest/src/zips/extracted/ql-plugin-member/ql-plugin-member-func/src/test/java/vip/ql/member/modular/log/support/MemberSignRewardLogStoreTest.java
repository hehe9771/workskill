package vip.ql.member.modular.log.support;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemberSignRewardLogStoreTest {

    @Test
    void countReadsMonthTablesAndCountsMovedRowOnce() {
        FakeJdbc jdbc = new FakeJdbc();
        jdbc.tables = List.of("member_balance_log_202609", "member_balance_log_202610", "member_balance_log_bak");
        jdbc.rowsByTable = Map.of(
                "member_balance_log_202610", List.of(row(1L, 9L), row(2L, 9L)),
                "member_balance_log", List.of(row(2L, 9L), row(3L, 9L)));
        MemberSignRewardLogStore store = new MemberSignRewardLogStore(jdbc, new MemberLogArchiveSupport(jdbc));

        Map<Long, Long> counts = store.countByKey("member_balance_log", "REWARD",
                MemberSignRewardLogStore.SIGN_PACKAGE_ID, 7L, List.of(9L),
                date(2026, 10, 9), date(2026, 10, 9));

        assertEquals(3L, counts.get(9L));
        assertEquals(List.of("member_balance_log_202610", "member_balance_log"), jdbc.queriedTables);
    }

    @Test
    void listReadsAllMonthTablesNewestFirst() {
        FakeJdbc jdbc = new FakeJdbc();
        jdbc.tables = List.of("member_balance_log_202609", "member_balance_log_202610");
        Map<String, Object> row = new java.util.HashMap<>();
        row.put("id", 5L);
        row.put("amount", new BigDecimal("1.63"));
        row.put("description", "签到红包");
        row.put("create_time", LocalDateTime.of(2026, 10, 9, 19, 55, 33));
        jdbc.rowsByTable = Map.of("member_balance_log_202610", List.of(row));
        MemberSignRewardLogStore store = new MemberSignRewardLogStore(jdbc, new MemberLogArchiveSupport(jdbc));

        List<MemberSignRewardLogStore.Row> rows = store.list("member_balance_log", "REWARD",
                MemberSignRewardLogStore.SIGN_PACKAGE_ID, 7L, 9L);

        assertEquals(1, rows.size());
        assertEquals(0, rows.get(0).amount().compareTo(new BigDecimal("1.63")));
        assertTrue(rows.get(0).createTime() != null);
        assertEquals(List.of("member_balance_log_202610", "member_balance_log_202609", "member_balance_log"),
                jdbc.queriedTables);
    }

    @Test
    void rejectsUnknownKeyColumn() {
        MemberSignRewardLogStore store = new MemberSignRewardLogStore(new FakeJdbc(),
                new MemberLogArchiveSupport(new FakeJdbc()));
        assertThrows(IllegalArgumentException.class, () -> store.list("member_balance_log", "REWARD",
                "user_id; DROP TABLE x", 7L, 9L));
    }

    private static Map<String, Object> row(long id, long key) {
        return Map.of("id", id, "k", key);
    }

    private static Date date(int year, int month, int day) {
        return java.sql.Timestamp.valueOf(LocalDateTime.of(year, month, day, 12, 0));
    }

    private static final class FakeJdbc extends JdbcTemplate {
        List<String> tables = List.of();
        Map<String, List<Map<String, Object>>> rowsByTable = Map.of();
        final List<String> queriedTables = new ArrayList<>();

        @Override
        @SuppressWarnings("unchecked")
        public <T> List<T> queryForList(String sql, Class<T> elementType, Object... args) {
            return (List<T>) tables;
        }

        @Override
        public List<Map<String, Object>> queryForList(String sql, Object... args) {
            String table = sql.split(" FROM ")[1].split(" ")[0];
            queriedTables.add(table);
            return rowsByTable.getOrDefault(table, List.of());
        }
    }
}
