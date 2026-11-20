package vip.ql.member.modular.log.td;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import vip.ql.common.tdengine.TdengineLogClient;
import vip.ql.common.tdengine.TdengineOutboxService;
import vip.ql.common.tdengine.TdengineProperties;
import vip.ql.member.modular.balance.entity.MemberBalanceLog;
import vip.ql.member.modular.log.support.MemberLogArchiveSupport;
import vip.ql.member.modular.log.support.MemberLogMonthRouter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TdengineAssetMirrorTest {

    @Test
    void balanceMirrorQueuesOneAssetRowAndIgnoresTheRepeat() {
        RecordingJdbc jdbc = new RecordingJdbc();
        TdengineProperties properties = new TdengineProperties();
        properties.setAppId(10021);
        TdengineAssetMirror mirror = new TdengineAssetMirror(
                new TdengineOutboxService(jdbc, emptyProvider()),
                properties,
                new MemberLogMonthRouter(new MemberLogArchiveSupport(jdbc)));
        MemberBalanceLog log = new MemberBalanceLog();
        log.setId(1007L);
        log.setUserId(7L);
        log.setScene("CONSUME");
        log.setAmount(new BigDecimal("-2.00"));
        log.setAfterBalance(BigDecimal.ZERO);
        log.setCreateTime(Date.from(LocalDate.of(2026, 10, 5).atStartOfDay(ZoneId.systemDefault()).toInstant()));
        mirror.mirrorBalance(log);
        mirror.mirrorBalance(log);

        assertEquals(2, jdbc.sql.size());
        assertTrue(jdbc.sql.get(0).contains("INSERT IGNORE INTO tdengine_outbox"));
        assertTrue(jdbc.sql.get(0).contains("asset_log"));
        assertTrue(jdbc.sql.get(0).contains("BALANCE"));
        assertTrue(jdbc.sql.get(0).contains("member_balance_log_202610"));
        assertTrue(jdbc.sql.get(0).contains("1007"));
        assertEquals(jdbc.args.get(0)[4], jdbc.args.get(1)[4]);
    }

    private static org.springframework.beans.factory.ObjectProvider<TdengineLogClient> emptyProvider() {
        return new org.springframework.beans.factory.ObjectProvider<>() {
            @Override
            public TdengineLogClient getObject() {
                return null;
            }

            @Override
            public TdengineLogClient getObject(Object... args) {
                return null;
            }

            @Override
            public TdengineLogClient getIfAvailable() {
                return null;
            }

            @Override
            public TdengineLogClient getIfUnique() {
                return null;
            }
        };
    }

    private static final class RecordingJdbc extends JdbcTemplate {
        private final List<String> sql = new ArrayList<>();
        private final List<Object[]> args = new ArrayList<>();

        @Override
        public int update(String sql, Object... args) {
            this.sql.add(sql + " " + java.util.Arrays.toString(args));
            this.args.add(args);
            return 1;
        }
    }
}
