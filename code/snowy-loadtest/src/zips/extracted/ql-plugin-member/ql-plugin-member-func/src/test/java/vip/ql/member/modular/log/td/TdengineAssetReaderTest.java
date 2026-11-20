package vip.ql.member.modular.log.td;

import cn.hutool.json.JSONObject;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import vip.ql.common.tdengine.TdengineLogClient;
import vip.ql.common.tdengine.TdengineProperties;
import vip.ql.member.modular.balance.entity.MemberBalanceLog;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TdengineAssetReaderTest {

    @Test
    void queryUsesTheChildTableAndKeepsSourceTime() throws Exception {
        String sql = TdengineLogClient.queryAssetSql("al_10021_7", "BALANCE",
                "2026-10-01 00:00:00", "2026-10-02 00:00:00", null, null, null, 10, 0);
        assertTrue(sql.contains("FROM al_10021_7"));
        assertTrue(sql.contains("ts >= '2026-10-01 00:00:00'"));
        assertTrue(sql.contains("ts < '2026-10-02 00:00:00'"));
        assertTrue(sql.contains("ORDER BY ts DESC"));
        assertTrue(sql.contains("scene <> 'WITHDRAW_CONFIRM'"));
        String specified = TdengineLogClient.queryAssetSql("al_10021_7", "BALANCE",
                "2026-10-01 00:00:00", "2026-10-02 00:00:00", "WITHDRAW", null, null, 10, 0);
        assertTrue(specified.contains("scene = 'WITHDRAW'"));
        assertFalse(specified.contains("WITHDRAW_CONFIRM"));
        assertThrows(IllegalArgumentException.class, () -> TdengineLogClient.queryAssetSql(
                "asset_log", "BALANCE", "2026-10-01 00:00:00", "2026-10-02 00:00:00", null, null, null, 10, 0));

        JSONObject older = row("2026-10-01 10:00:00", 11, 0);
        JSONObject newer = row("2026-10-01 12:00:00", 12, 0);
        MemberBalanceLog mapped = TdengineAssetReader.toBalance(newer);
        assertEquals(Date.from(java.time.LocalDateTime.of(2026, 10, 1, 12, 0)
                .atZone(java.time.ZoneId.systemDefault()).toInstant()).getTime(), mapped.getCreateTime().getTime());
        assertNull(mapped.getOrderId());

        List<String> posted = new ArrayList<>();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/rest/sql/xrshop_log", exchange -> {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            posted.add(body);
            byte[] response = (body.startsWith("SELECT COUNT")
                    ? "{\"code\":0,\"column_meta\":[[\"cnt\",\"BIGINT\",8]],\"data\":[[2]],\"rows\":1}"
                    : "{\"code\":0,\"column_meta\":[[\"source_create_time\",\"VARCHAR\",19],[\"source_id\",\"BIGINT\",8],"
                    + "[\"order_id\",\"BIGINT\",8],[\"scene\",\"VARCHAR\",32],[\"amount\",\"DOUBLE\",8],"
                    + "[\"after_amount\",\"DOUBLE\",8],[\"description\",\"NCHAR\",256],[\"order_no\",\"VARCHAR\",32],"
                    + "[\"package_id\",\"BIGINT\",8]],\"data\":[[\"2026-10-01 12:00:00\",12,0,\"CONSUME\",-2,8,\"支付\",\"\",0],"
                    + "[\"2026-10-01 10:00:00\",11,0,\"RECHARGE\",3,10,\"充值\",\"\",0]],\"rows\":2}")
                    .getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        server.start();
        try {
            TdengineProperties properties = new TdengineProperties();
            properties.setAppId(10021);
            TdengineLogClient client = new TdengineLogClient(
                    "http://127.0.0.1:" + server.getAddress().getPort() + "/rest/sql/xrshop_log",
                    "root", "secret", 10021);
            TdengineAssetReader reader = new TdengineAssetReader(provider(client), properties);
            var page = reader.pageBalance(7, null, null, "2026-10-01 00:00:00", "2026-10-02 00:00:00", 1, 10);
            assertEquals(2, page.getTotal());
            assertEquals(12L, page.getRecords().get(0).getId());
            assertEquals(11L, page.getRecords().get(1).getId());
            assertNull(page.getRecords().get(0).getOrderId());
            assertTrue(posted.get(1).contains("al_10021_7"));
            assertTrue(posted.get(1).contains("ts >="));
            assertTrue(posted.get(1).contains("ts <"));
        } finally {
            server.stop(0);
        }
        assertTrue(older.getStr("source_create_time").compareTo(newer.getStr("source_create_time")) < 0);
    }

    @Test
    void readFailureReturnsNullSoCallerCanUseDatabase() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/rest/sql/xrshop_log", exchange -> exchange.close());
        server.start();
        try {
            TdengineProperties properties = new TdengineProperties();
            properties.setAppId(10021);
            TdengineLogClient client = new TdengineLogClient(
                    "http://127.0.0.1:" + server.getAddress().getPort() + "/rest/sql/xrshop_log",
                    "root", "secret", 10021);
            TdengineAssetReader reader = new TdengineAssetReader(provider(client), properties);
            assertNull(reader.pageBalance(7, null, null, "2024-11-01 00:00:00", "2026-11-05 00:00:00", 1, 100));
        } finally {
            server.stop(0);
        }
    }

    private static JSONObject row(String time, long id, long orderId) {
        JSONObject row = new JSONObject();
        row.set("source_create_time", time);
        row.set("source_id", id);
        row.set("order_id", orderId);
        row.set("scene", "CONSUME");
        row.set("amount", "-1");
        row.set("after_amount", "1");
        row.set("description", "支付");
        row.set("userId", 7);
        return row;
    }

    private static ObjectProvider<TdengineLogClient> provider(TdengineLogClient client) {
        return new ObjectProvider<>() {
            @Override
            public TdengineLogClient getObject() {
                return client;
            }

            @Override
            public TdengineLogClient getObject(Object... args) {
                return client;
            }

            @Override
            public TdengineLogClient getIfAvailable() {
                return client;
            }

            @Override
            public TdengineLogClient getIfUnique() {
                return client;
            }
        };
    }
}
