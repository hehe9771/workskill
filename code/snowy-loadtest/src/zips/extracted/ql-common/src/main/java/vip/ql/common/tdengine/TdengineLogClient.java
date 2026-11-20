package vip.ql.common.tdengine;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 只读写子表。超级表全表扫描不从这里发出。
 */
@Component
public class TdengineLogClient {

    private static final Pattern CHILD = Pattern.compile("^(al|bh|rp|vs)_\\d+_\\d+$");
    private static final Pattern IDENT = Pattern.compile("^[A-Za-z_][A-Za-z0-9_]*$");
    private static final DateTimeFormatter SECOND = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int QUERY_LIMIT = 200;

    private final String endpoint;
    private final String authorization;
    private final int appId;
    private final HttpClient httpClient;

    @Autowired
    public TdengineLogClient(TdengineProperties properties) {
        this("http://" + properties.getHost() + ":" + properties.getPort()
                        + "/rest/sql/" + properties.getDatabase(),
                properties.getUser(), properties.getPassword(), properties.getAppId());
    }

    public TdengineLogClient(String endpoint, String user, String password, int appId) {
        this.endpoint = endpoint;
        this.authorization = "Basic " + Base64.getEncoder()
                .encodeToString((user + ":" + password).getBytes(StandardCharsets.UTF_8));
        this.appId = appId;
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    }

    public void insertAsset(AssetRow row) {
        execute(insertAssetSql(appId, row));
    }

    public void insertBehavior(BehaviorRow row) {
        execute(insertBehaviorSql(appId, row));
    }

    public void insertRedPacketSign(RedPacketSignRow row) {
        execute(insertRedPacketSignSql(appId, row));
    }

    public void insertVisit(VisitRow row) {
        execute(insertVisitSql(appId, row));
    }

    public List<JSONObject> query(String childTable, String startTs, String endTs, int limit) {
        return rows(execute(querySql(childTable, startTs, endTs, limit)));
    }

    public List<JSONObject> querySqlRows(String sql) {
        return rows(execute(sql));
    }

    public int count(String sql) {
        JSONObject body = execute(sql);
        if (body.getJSONArray("data") == null || body.getJSONArray("data").isEmpty()) {
            return 0;
        }
        return JSONUtil.parseArray(body.getJSONArray("data").get(0)).getInt(0, 0);
    }

    private static List<JSONObject> rows(JSONObject body) {
        List<JSONObject> rows = new ArrayList<>();
        if (body.getJSONArray("data") == null || body.getJSONArray("column_meta") == null) {
            return rows;
        }
        List<String> columns = new ArrayList<>();
        body.getJSONArray("column_meta").forEach(meta -> columns.add(JSONUtil.parseArray(meta).getStr(0)));
        body.getJSONArray("data").forEach(item -> {
            JSONObject row = new JSONObject();
            cn.hutool.json.JSONArray values = JSONUtil.parseArray(item);
            for (int i = 0; i < columns.size() && i < values.size(); i++) {
                row.set(columns.get(i), values.get(i));
            }
            rows.add(row);
        });
        return rows;
    }

    public JSONObject execute(String sql) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint))
                    .timeout(Duration.ofSeconds(8))
                    .header("Authorization", authorization)
                    .POST(HttpRequest.BodyPublishers.ofString(sql, StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JSONObject body = JSONUtil.parseObj(response.body());
            if (response.statusCode() >= 300 || body.getInt("code", -1) != 0) {
                throw new IllegalStateException("涛思写入失败: " + body.getStr("desc", response.body()));
            }
            return body;
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("涛思写入失败: " + e.getMessage(), e);
        }
    }

    public static String insertAssetSql(int appId, AssetRow row) {
        String child = child("al", appId, row.userId());
        return "INSERT INTO " + child + " USING asset_log TAGS (" + appId + ", " + row.userId() + ") "
                + "(ts, asset_type, scene, amount, after_amount, order_id, order_no, package_id, "
                + "source_id, source_table, description, source_scene, source_user_id, source_order_id, "
                + "source_create_time) VALUES ("
                + quote(timestamp(row.createTime(), row.sourceId())) + ", " + quote(clip(row.assetType(), 16)) + ", "
                + quote(clip(row.scene(), 32)) + ", " + plain(row.amount()) + ", " + plain(row.afterAmount()) + ", "
                + row.orderId() + ", " + quote(clip(row.orderNo(), 32)) + ", " + row.packageId() + ", "
                + row.sourceId() + ", " + quote(clip(row.sourceTable(), 64)) + ", "
                + quote(clip(row.description(), 256)) + ", " + row.sourceScene() + ", " + row.sourceUserId() + ", "
                + row.sourceOrderId() + ", " + quote(sourceTime(row.createTime())) + ")";
    }

    public static String insertBehaviorSql(int appId, BehaviorRow row) {
        String child = child("bh", appId, row.userId());
        return "INSERT INTO " + child + " USING user_behavior_log TAGS (" + appId + ", " + row.userId() + ") "
                + "(ts, behavior_type, behavior_result, login_type, platform, ip, request_uri, client_id, "
                + "failure_message, source_id, source_table, source_user_id, source_create_time, action_type, "
                + "summary, biz_no, operator_id, operator_name, op_os, device_model, app_version, "
                + "request_body, response_body) VALUES ("
                + quote(timestamp(row.createTime(), row.sourceId())) + ", " + row.behaviorType() + ", "
                + row.behaviorResult() + ", " + row.loginType() + ", " + quote(clip(row.platform(), 16)) + ", "
                + quote(clip(row.ip(), 45)) + ", " + quote(clip(row.requestUri(), 255)) + ", "
                + quote(clip(row.clientId(), 64)) + ", " + quote(clip(row.failureMessage(), 255)) + ", "
                + row.sourceId() + ", " + quote(clip(row.sourceTable(), 64)) + ", " + row.userId() + ", "
                + quote(sourceTime(row.createTime())) + ", " + quote(clip(row.actionType(), 32)) + ", "
                + quote(clip(row.summary(), 256)) + ", " + quote(clip(row.bizNo(), 64)) + ", "
                + quote(clip(row.operatorId(), 20)) + ", " + quote(clip(row.operatorName(), 64)) + ", "
                + quote(clip(row.opOs(), 64)) + ", " + quote(clip(row.deviceModel(), 64)) + ", "
                + quote(clip(row.appVersion(), 32)) + ", " + quote(clip(row.requestBody(), 16384)) + ", "
                + quote(clip(row.responseBody(), 16384)) + ")";
    }

    public static String insertRedPacketSignSql(int appId, RedPacketSignRow row) {
        String child = child("rp", appId, row.userId());
        return "INSERT INTO " + child + " USING red_packet_sign_log TAGS (" + appId + ", " + row.userId() + ") "
                + "(ts, `account`, amount, package_id, order_id, order_no, signed_times, total_sign_times, "
                + "source_id, source_table, source_create_time) VALUES ("
                + quote(timestamp(row.createTime(), row.sourceId())) + ", " + quote(clip(row.account(), 16)) + ", "
                + plain(row.amount()) + ", " + row.packageId() + ", " + row.orderId() + ", "
                + quote(clip(row.orderNo(), 32)) + ", " + row.signedTimes() + ", " + row.totalSignTimes() + ", "
                + row.sourceId() + ", " + quote(clip(row.sourceTable(), 64)) + ", "
                + quote(sourceTime(row.createTime())) + ")";
    }

    public static String queryRedPacketSignSql(String childTable, String startTs, String endTs, long packageId,
                                               int limit) {
        requireChild(childTable, startTs, endTs);
        if (packageId <= 0) {
            throw new IllegalArgumentException("缺少签到包");
        }
        int bounded = Math.min(Math.max(limit, 1), QUERY_LIMIT);
        return "SELECT ts, `account`, amount, package_id, order_id, order_no, signed_times, total_sign_times, "
                + "source_id, source_table, source_create_time FROM " + childTable
                + " WHERE ts >= " + quote(startTs) + " AND ts < " + quote(endTs)
                + " AND package_id = " + packageId
                + " ORDER BY ts DESC LIMIT " + bounded;
    }

    public static String insertVisitSql(int appId, VisitRow row) {
        String child = child("vs", appId, row.userId());
        return "INSERT INTO " + child + " USING user_visit_log TAGS (" + appId + ", " + row.userId() + ") "
                + "(ts, visit_kind, scene, target_id, supplier_id, station_id, content, source_id, source_table, "
                + "source_user_id, source_create_time) VALUES ("
                + quote(timestamp(row.createTime(), row.sourceId())) + ", " + quote(clip(row.visitKind(), 16)) + ", "
                + row.scene() + ", " + row.targetId() + ", " + row.supplierId() + ", " + row.stationId() + ", "
                + quote(clip(row.content(), 1000)) + ", " + row.sourceId() + ", "
                + quote(clip(row.sourceTable(), 64)) + ", " + row.userId() + ", "
                + quote(sourceTime(row.createTime())) + ")";
    }

    public static String queryVisitSql(String childTable, String startTs, String endTs, String visitKind,
                                       int limit, int offset) {
        requireChild(childTable, startTs, endTs);
        int bounded = Math.min(Math.max(limit, 1), QUERY_LIMIT);
        int skip = Math.max(offset, 0);
        StringBuilder sql = new StringBuilder("SELECT ts, visit_kind, target_id, content, source_id, source_create_time FROM ")
                .append(childTable)
                .append(" WHERE ts >= ").append(quote(startTs))
                .append(" AND ts < ").append(quote(endTs));
        appendVisitKind(sql, visitKind);
        sql.append(" ORDER BY ts DESC LIMIT ").append(bounded).append(" OFFSET ").append(skip);
        return sql.toString();
    }

    public static String countVisitSql(String childTable, String startTs, String endTs, String visitKind) {
        String query = queryVisitSql(childTable, startTs, endTs, visitKind, 1, 0);
        int orderBy = query.indexOf(" ORDER BY ");
        return "SELECT COUNT(*) FROM " + childTable + " " + query.substring(query.indexOf(" WHERE "), orderBy);
    }

    private static void appendVisitKind(StringBuilder sql, String visitKind) {
        if (visitKind == null || visitKind.isBlank()) {
            return;
        }
        if (!visitKind.matches("VISIT|FOOTPRINT")) {
            throw new IllegalArgumentException("未知访问类型");
        }
        sql.append(" AND visit_kind = ").append(quote(visitKind));
    }

    public static String queryAssetSql(String childTable, String assetType, String startTs, String endTs,
                                       String scene, String flowType, String orderKeyword, int limit, int offset) {
        requireChild(childTable, startTs, endTs);
        if (!assetType.matches("BALANCE|BTQ|TKJ|POINTS|AD_POINTS")) {
            throw new IllegalArgumentException("未知资产类型");
        }
        int bounded = Math.min(Math.max(limit, 1), QUERY_LIMIT);
        int skip = Math.max(offset, 0);
        StringBuilder sql = new StringBuilder("SELECT ts, asset_type, scene, amount, after_amount, order_id, order_no, ")
                .append("package_id, source_id, source_table, description, source_create_time FROM ")
                .append(childTable)
                .append(" WHERE ts >= ").append(quote(startTs))
                .append(" AND ts < ").append(quote(endTs))
                .append(" AND asset_type = ").append(quote(assetType));
        if (scene != null && !scene.isBlank()) {
            sql.append(" AND scene = ").append(quote(clip(scene, 32)));
        } else if ("BALANCE".equals(assetType) || "TKJ".equals(assetType)) {
            sql.append(" AND scene <> 'WITHDRAW_CONFIRM'");
        }
        if ("income".equalsIgnoreCase(flowType)) {
            sql.append(" AND amount > 0");
        } else if ("expense".equalsIgnoreCase(flowType)) {
            sql.append(" AND amount < 0");
        }
        if (orderKeyword != null && !orderKeyword.isBlank()) {
            String keyword = clip(orderKeyword, 64);
            if (keyword.chars().allMatch(Character::isDigit)) {
                sql.append(" AND (order_id = ").append(keyword).append(" OR order_no = ").append(quote(keyword)).append(")");
            } else {
                sql.append(" AND order_no = ").append(quote(keyword));
            }
        }
        sql.append(" ORDER BY ts DESC LIMIT ").append(bounded).append(" OFFSET ").append(skip);
        return sql.toString();
    }

    public static String countAssetSql(String childTable, String assetType, String startTs, String endTs,
                                       String scene, String flowType, String orderKeyword) {
        String query = queryAssetSql(childTable, assetType, startTs, endTs, scene, flowType, orderKeyword, 1, 0);
        int orderBy = query.indexOf(" ORDER BY ");
        return "SELECT COUNT(*) FROM " + childTable + " " + query.substring(query.indexOf(" WHERE "), orderBy);
    }

    public static String queryBehaviorSql(String childTable, String startTs, String endTs, String actionType,
                                          String actionResult, int limit, int offset) {
        requireChild(childTable, startTs, endTs);
        int bounded = Math.min(Math.max(limit, 1), QUERY_LIMIT);
        int skip = Math.max(offset, 0);
        StringBuilder sql = new StringBuilder("SELECT ts, behavior_type, behavior_result, platform, ip, failure_message, ")
                .append("source_id, source_table, source_create_time, action_type, summary, biz_no, operator_id, ")
                .append("operator_name, op_os, device_model, app_version, request_body, response_body FROM ")
                .append(childTable)
                .append(" WHERE ts >= ").append(quote(startTs))
                .append(" AND ts < ").append(quote(endTs));
        appendActionFilter(sql, actionType);
        if ("SUCCESS".equals(actionResult)) {
            sql.append(" AND behavior_result = 1");
        } else if ("FAIL".equals(actionResult)) {
            sql.append(" AND behavior_result = 0");
        }
        sql.append(" ORDER BY ts DESC LIMIT ").append(bounded).append(" OFFSET ").append(skip);
        return sql.toString();
    }

    public static String countBehaviorSql(String childTable, String startTs, String endTs, String actionType,
                                          String actionResult) {
        String query = queryBehaviorSql(childTable, startTs, endTs, actionType, actionResult, 1, 0);
        int orderBy = query.indexOf(" ORDER BY ");
        return "SELECT COUNT(*) FROM " + childTable + " " + query.substring(query.indexOf(" WHERE "), orderBy);
    }

    private static void appendActionFilter(StringBuilder sql, String actionType) {
        if (actionType == null || actionType.isBlank()) {
            return;
        }
        if (!actionType.matches("[A-Z_]+") || actionType.length() > 32) {
            throw new IllegalArgumentException("未知动作");
        }
        int legacy = switch (actionType) {
            case "LOGIN" -> 1;
            case "PASSWORD_CHANGE" -> 2;
            case "LOGOUT" -> 3;
            case "PHONE_BIND" -> 4;
            case "PHONE_CHANGE" -> 5;
            case "ORDER_CREATE", "ORDER_CREATE_CART" -> 6;
            case "PAY", "PREPARE_PAY", "STAGE_PAY" -> 7;
            default -> 0;
        };
        if (legacy > 0) {
            sql.append(" AND (action_type = ").append(quote(actionType))
                    .append(" OR (behavior_type = ").append(legacy)
                    .append(" AND (action_type IS NULL OR action_type = '')))");
        } else {
            sql.append(" AND action_type = ").append(quote(actionType));
        }
    }

    static String querySql(String childTable, String startTs, String endTs, int limit) {
        requireChild(childTable, startTs, endTs);
        int bounded = Math.min(Math.max(limit, 1), QUERY_LIMIT);
        return "SELECT * FROM " + childTable + " WHERE ts >= " + quote(startTs) + " AND ts < " + quote(endTs)
                + " ORDER BY ts DESC LIMIT " + bounded;
    }

    private static void requireChild(String childTable, String startTs, String endTs) {
        if (childTable == null || !CHILD.matcher(childTable).matches()) {
            throw new IllegalArgumentException("只能查询会员子表");
        }
        if (startTs == null || startTs.isBlank() || endTs == null || endTs.isBlank()) {
            throw new IllegalArgumentException("查询必须带时间范围");
        }
    }

    public static String child(String prefix, int appId, long userId) {
        if (!prefix.matches("al|bh|rp|vs") || appId <= 0 || userId < 0) {
            throw new IllegalArgumentException("非法子表");
        }
        String name = prefix + "_" + appId + "_" + userId;
        if (!CHILD.matcher(name).matches()) {
            throw new IllegalArgumentException("非法子表");
        }
        return name;
    }

    private static String timestamp(Date createTime, long sourceId) {
        Date value = createTime == null ? new Date() : createTime;
        String second = SECOND.format(value.toInstant().atZone(ZoneId.systemDefault()));
        return second + "." + String.format("%03d", Math.floorMod(sourceId, 1000));
    }

    private static String sourceTime(Date createTime) {
        Date value = createTime == null ? new Date() : createTime;
        return SECOND.format(value.toInstant().atZone(ZoneId.systemDefault()));
    }

    private static String quote(String value) {
        return "'" + value.replace("\\", "\\\\").replace("'", "''") + "'";
    }

    private static String clip(String value, int max) {
        String raw = value == null ? "" : value.replace("\r", " ").replace("\n", " ");
        if (raw.length() <= max) {
            return raw;
        }
        int keep = max - "truncated".length();
        return raw.substring(0, keep) + "truncated";
    }

    private static String plain(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).stripTrailingZeros().toPlainString();
    }

    static void checkIdent(String name) {
        if (name == null || !IDENT.matcher(name).matches()) {
            throw new IllegalArgumentException("非法标识");
        }
    }

    public record AssetRow(long userId, Date createTime, long sourceId, String sourceTable, String assetType,
                           String scene, BigDecimal amount, BigDecimal afterAmount, long orderId, String orderNo,
                           long packageId, String description, int sourceScene, long sourceUserId,
                           long sourceOrderId) {
    }

    public record BehaviorRow(long userId, Date createTime, long sourceId, String sourceTable, String actionType,
                              int behaviorType, int behaviorResult, int loginType, String platform, String ip,
                              String requestUri, String clientId, String failureMessage, String summary, String bizNo,
                              String operatorId, String operatorName, String opOs, String deviceModel,
                              String appVersion, String requestBody, String responseBody) {
    }

    public record RedPacketSignRow(long userId, Date createTime, long sourceId, String sourceTable, String account,
                                   BigDecimal amount, long packageId, long orderId, String orderNo, int signedTimes,
                                   int totalSignTimes) {
    }

    public record VisitRow(long userId, Date createTime, long sourceId, String sourceTable, String visitKind,
                           int scene, long targetId, long supplierId, long stationId, String content) {
    }
}
