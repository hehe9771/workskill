package vip.ql.common.tdengine;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TdengineLogClientTest {

    @Test
    void insertUsesChildTableAndPaddedMillis() throws Exception {
        Date time = Date.from(LocalDateTime.of(2026, 10, 5, 12, 0, 0)
                .atZone(ZoneId.systemDefault()).toInstant());
        TdengineLogClient.AssetRow row = new TdengineLogClient.AssetRow(
                7, time, 1007, "member_balance_log_202610", "BALANCE", "CONSUME",
                new BigDecimal("-2.00"), BigDecimal.ZERO, 0, null, 0, "支付",
                0, 7, 0);
        String sql = TdengineLogClient.insertAssetSql(10021, row);
        AtomicReference<String> posted = new AtomicReference<>();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/rest/sql/xrshop_log", exchange -> {
            posted.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] body = "{\"code\":0,\"rows\":1}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        try {
            int port = server.getAddress().getPort();
            TdengineLogClient client = new TdengineLogClient(
                    "http://127.0.0.1:" + port + "/rest/sql/xrshop_log", "root", "secret", 10021);
            client.insertAsset(row);
        } finally {
            server.stop(0);
        }
        assertTrue(sql.contains("INSERT INTO al_10021_7 USING asset_log TAGS (10021, 7)"));
        assertTrue(sql.contains("2026-10-05 12:00:00.007"));
        assertTrue(sql.contains("'member_balance_log_202610'"));
        assertEquals(sql, posted.get());
    }

    @Test
    void queryRequiresChildTableAndTimeRange() {
        String sql = TdengineLogClient.querySql("bh_10021_9", "2026-10-01 00:00:00", "2026-10-02 00:00:00", 20);
        assertTrue(sql.startsWith("SELECT * FROM bh_10021_9 WHERE ts >= "));
        assertTrue(sql.contains("LIMIT 20"));
        assertThrows(IllegalArgumentException.class,
                () -> TdengineLogClient.querySql("asset_log", "2026-10-01 00:00:00", "2026-10-02 00:00:00", 20));
        assertThrows(IllegalArgumentException.class,
                () -> TdengineLogClient.querySql("vs_10021_0", "", "2026-10-02 00:00:00", 20));
    }

    @Test
    void behaviorRedPacketAndVisitUseTheirChildPrefixes() {
        Date time = new Date(0);
        assertTrue(TdengineLogClient.insertBehaviorSql(10021, new TdengineLogClient.BehaviorRow(
                3, time, 8, "user_behavior_log", "LOGIN", 1, 1, 1, "app", "127.0.0.1",
                "/login", "c", "",
                "", "", "", "", "", "", "", "", "")).contains("INSERT INTO bh_10021_3 USING user_behavior_log"));
        assertTrue(TdengineLogClient.insertRedPacketSignSql(10021, new TdengineLogClient.RedPacketSignRow(
                3, time, 8, "member_balance_log_202610", "BALANCE", BigDecimal.ONE, 5, 0, "",
                1, 30)).contains("INSERT INTO rp_10021_3 USING red_packet_sign_log"));
        assertTrue(TdengineLogClient.insertVisitSql(10021, new TdengineLogClient.VisitRow(
                0, time, 8, "visit", "VISIT", 1, 9, 0, 0, "home"))
                .contains("INSERT INTO vs_10021_0 USING user_visit_log"));
    }

    @Test
    void behaviorInsertIncludesBodiesAndClipsAt16k() {
        String body = "x".repeat(17000);
        String sql = TdengineLogClient.insertBehaviorSql(10021, new TdengineLogClient.BehaviorRow(
                3, new Date(0), 8, "user_behavior_log", "ORDER_CREATE", 6, 1, 0,
                "h5", "127.0.0.1", "/order/client/create", "c", "",
                "下单成功", "NO1", "", "", "Android", "Pixel", "1.0.0", body, body));
        assertTrue(sql.contains("request_body"));
        assertTrue(sql.contains("response_body"));
        assertTrue(sql.contains("truncated"));
        assertTrue(!sql.contains("x".repeat(16385)));
    }

    @Test
    void behaviorInsertKeepsBackslashQuoteInsideOneLiteral() {
        String raw = "\\'";
        String sql = TdengineLogClient.insertBehaviorSql(10021, new TdengineLogClient.BehaviorRow(
                3, new Date(0), 8, "user_behavior_log", "LOGIN", 1, 1, 0,
                "h5", "127.0.0.1", "/login", "c", "",
                "", "", "", "", "", raw, "", raw, ""));
        assertTrue(sql.contains("'\\\\'''"));
        assertFalse(sql.contains("'\\''"));
    }

    @Test
    void redPacketQueryRequiresChildPackageAndTime() {
        assertThrows(IllegalArgumentException.class, () -> TdengineLogClient.queryRedPacketSignSql(
                "red_packet_sign_log", "2024-11-01 00:00:00", "2026-10-06 00:00:00", 9L, 20));
        assertThrows(IllegalArgumentException.class, () -> TdengineLogClient.queryRedPacketSignSql(
                "rp_10021_7", "2024-11-01 00:00:00", "2026-10-06 00:00:00", 0L, 20));
        String sql = TdengineLogClient.queryRedPacketSignSql(
                "rp_10021_7", "2024-11-01 00:00:00", "2026-10-06 00:00:00", 106722416L, 20);
        assertTrue(sql.contains("rp_10021_7"));
        assertTrue(sql.contains("package_id = 106722416"));
        assertTrue(sql.contains("ts >= "));
        assertTrue(sql.contains("ts < "));
    }

    @Test
    void visitQueryRequiresChildAndTime() {
        assertThrows(IllegalArgumentException.class, () -> TdengineLogClient.queryVisitSql(
                "user_visit_log", "2026-10-01 00:00:00", "2026-10-06 00:00:00", null, 20, 0));
        String sql = TdengineLogClient.queryVisitSql(
                "vs_10021_7", "2026-10-01 00:00:00", "2026-10-06 00:00:00", "FOOTPRINT", 20, 0);
        assertTrue(sql.contains("vs_10021_7"));
        assertTrue(sql.contains("visit_kind = 'FOOTPRINT'"));
        assertTrue(sql.contains("ts >= "));
        assertTrue(sql.contains("ts < "));
    }

    @Test
    void behaviorQueryRequiresChildAndTime() {
        assertThrows(IllegalArgumentException.class, () -> TdengineLogClient.queryBehaviorSql(
                "user_behavior_log", "2026-10-01 00:00:00", "2026-10-06 00:00:00", null, null, 20, 0));
        assertThrows(IllegalArgumentException.class, () -> TdengineLogClient.queryBehaviorSql(
                "bh_10021_7", "", "2026-10-06 00:00:00", null, null, 20, 0));
        String sql = TdengineLogClient.queryBehaviorSql(
                "bh_10021_7", "2026-10-01 00:00:00", "2026-10-06 00:00:00", "LOGIN", null, 20, 0);
        assertTrue(sql.contains("bh_10021_7"));
        assertTrue(sql.contains("ts >= "));
        assertTrue(sql.contains("ts < "));
        assertTrue(sql.contains("behavior_type = 1"));
    }

    @Test
    void flushDoesNothingWhenSwitchIsOff() {
        RecordingJdbc jdbc = new RecordingJdbc();
        TdengineOutboxService outbox = new TdengineOutboxService(
                jdbc, emptyProvider(), TdengineRuntimeSwitch.fixed(false));
        assertEquals(0, outbox.flush());
        assertTrue(jdbc.sql.isEmpty());
    }

    @Test
    void enabledFlagParsesTrueAndFalse() {
        assertTrue(TdengineRuntimeSwitch.parse("true", false));
        assertTrue(!TdengineRuntimeSwitch.parse("false", true));
        assertTrue(TdengineRuntimeSwitch.parse(null, true));
        assertTrue(!TdengineRuntimeSwitch.parse(null, false));
    }

    @Test
    void enqueueInsertsIgnoreOnSourceIdentity() {
        RecordingJdbc jdbc = new RecordingJdbc();
        TdengineOutboxService outbox = new TdengineOutboxService(jdbc, emptyProvider());
        outbox.enqueue("asset_log", "al_10021_7", "member_balance_log_202610", 1007, "INSERT INTO al_10021_7");
        String sql = String.join("\n", jdbc.sql);
        assertTrue(sql.contains("INSERT IGNORE INTO tdengine_outbox"));
        assertTrue(sql.contains("member_balance_log_202610"));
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

        @Override
        public int update(String sql, Object... args) {
            this.sql.add(sql + " " + java.util.Arrays.toString(args));
            return 1;
        }
    }
}
