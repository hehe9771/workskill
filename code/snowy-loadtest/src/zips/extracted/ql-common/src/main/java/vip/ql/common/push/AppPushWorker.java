package vip.ql.common.push;

import cn.hutool.json.JSONUtil;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "ql.app-push.enabled", havingValue = "true")
public class AppPushWorker {
    private final JdbcTemplate jdbc;
    private final AppPushProperties config;
    private final HttpClient client =
            HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    @jakarta.annotation.PostConstruct
    public void validateConfig() {
        if (!config.isWorkerEnabled()) return;
        if (config.getBridgeUrl() == null
                || config.getBridgeSecret() == null
                || config.getBridgeSecret().length() < 32)
            throw new IllegalStateException(
                    "Push worker requires bridge URL and a secret of at least 32 characters");
        URI uri = URI.create(config.getBridgeUrl());
        if (!"https".equals(uri.getScheme())
                || uri.getHost() == null
                || uri.getUserInfo() != null
                || uri.getQuery() != null
                || uri.getFragment() != null)
            throw new IllegalStateException(
                    "Push bridge must use an HTTPS URL without credentials or query parameters");
        for (String event : config.getDisabledEvents()) PushEventType.valueOf(event);
    }

    @Scheduled(fixedDelayString = "${ql.app-push.poll-ms:5000}")
    public void poll() {
        if (!config.isWorkerEnabled()) return;
        if (config.getBridgeUrl() == null || config.getBridgeSecret() == null) {
            log.warn("App push bridge configuration missing");
            return;
        }
        var rows =
                jdbc.queryForList(
                        "SELECT"
                            + " o.*,n.event_type,n.biz_id,n.target_entity_id,n.target_entity_type,n.target_role_id,n.recipient_user_id,n.payload_json,n.title,n.content"
                            + " FROM app_push_outbox o JOIN app_business_notification n ON"
                            + " n.id=o.notification_id WHERE o.environment=? AND o.app_id=? AND"
                            + " o.status IN ('PENDING','RETRY_WAIT','PROCESSING') AND"
                            + " o.next_retry_at<=NOW() AND (o.lease_until IS NULL OR"
                            + " o.lease_until<NOW()) ORDER BY o.id LIMIT 30",
                        config.getEnvironment(),
                        config.getAppId());
        for (var row : rows) {
            String owner = UUID.randomUUID().toString();
            int claimed =
                    jdbc.update(
                            "UPDATE app_push_outbox SET"
                                + " status='PROCESSING',lease_owner=?,lease_until=DATE_ADD(NOW(),INTERVAL"
                                + " 60 SECOND) WHERE id=? AND next_retry_at<=NOW() AND status IN"
                                + " ('PENDING','RETRY_WAIT','PROCESSING') AND (lease_until IS NULL"
                                + " OR lease_until<NOW())",
                            owner,
                            row.get("id"));
            if (claimed == 0) continue;
            // The candidate snapshot can predate another worker's completed retry.
            row =
                    jdbc.queryForMap(
                            "SELECT"
                                + " o.*,n.event_type,n.biz_id,n.target_entity_id,n.target_entity_type,"
                                + "n.target_role_id,n.recipient_user_id,n.payload_json,n.title,n.content"
                                + " FROM app_push_outbox o JOIN app_business_notification n ON"
                                + " n.id=o.notification_id WHERE o.id=? AND o.lease_owner=?",
                            row.get("id"),
                            owner);
            try {
                send(row, owner);
            } catch (Exception e) {
                int retry = ((Number) row.get("retry_count")).intValue() + 1;
                int[] delays = {1, 5, 15, 60, 240};
                // Logs/status retain only exception class; HTTP bodies may contain credentials or
                // CID.
                jdbc.update(
                        "UPDATE app_push_outbox SET"
                            + " status=?,retry_count=?,next_retry_at=DATE_ADD(NOW(),INTERVAL ?"
                            + " MINUTE),lease_until=NULL,last_error=? WHERE id=? AND lease_owner=?",
                        retry > 5 ? "FAILED" : "RETRY_WAIT",
                        retry,
                        delays[Math.min(retry - 1, 4)],
                        e.getClass().getSimpleName(),
                        row.get("id"),
                        owner);
            } finally {
                if (isDeliveryNotice(row))
                    jdbc.update(
                            "UPDATE delivery_order_reminder_plan SET"
                                + " send_lease_owner=NULL,send_lease_until=NULL WHERE"
                                + " send_lease_owner=?",
                            owner);
            }
        }
    }

    private boolean live(Map<String, Object> row) {
        if (((java.util.Date) row.get("expires_at")).getTime() <= System.currentTimeMillis())
            return false;
        String type = String.valueOf(row.get("event_type")),
                tenant = String.valueOf(row.get("tenant_id"));
        var payload = JSONUtil.parseObj(row.get("payload_json").toString());
        boolean resultEvent =
                type.equals("STATION_TRANSFER_ACCEPTED")
                        || type.equals("STATION_TRANSFER_REJECTED");
        if (!resultEvent
                && row.get("target_role_id") != null
                && !row.get("target_role_id").toString().isBlank()) {
            if (jdbc.queryForObject(
                            "SELECT COUNT(*) FROM biz_role WHERE id=? AND user_id=? AND tenant_id=?"
                                    + " AND status IN ('active','pending_payment') AND"
                                    + " delete_flag='NOT_DELETE'",
                            Long.class,
                            row.get("target_role_id"),
                            row.get("recipient_user_id"),
                            tenant)
                    != 1) return false;
            String entity = Objects.toString(row.get("target_entity_type"), "");
            String table = entity.equals("warehouse") ? "logistics_warehouse" : "delivery_station";
            String owner =
                    entity.equals("warehouse")
                            ? "(user_id=? OR (user_id IS NULL AND role_id=?))"
                            : "user_id=?";
            var args =
                    new ArrayList<Object>(
                            List.of(
                                    row.get("target_entity_id"),
                                    tenant,
                                    row.get("recipient_user_id")));
            if (entity.equals("warehouse")) args.add(row.get("target_role_id"));
            if (jdbc.queryForObject(
                            "SELECT COUNT(*) FROM "
                                    + table
                                    + " WHERE id=? AND tenant_id=? AND "
                                    + owner
                                    + " AND delete_flag='NOT_DELETE'",
                            Long.class,
                            args.toArray())
                    != 1) return false;
        }
        if (type.equals("STATION_DELIVERY_ASSIGNED")
                || type.equals("STATION_DELIVERY_UNFINISHED_REMINDER")) {
            Long count =
                    jdbc.queryForObject(
                            "SELECT COUNT(*) FROM delivery_local_order WHERE id=? AND tenant_id=?"
                                + " AND station_id=? AND assignment_version=? AND delivery_status"
                                + " IN ('10','20') AND delete_flag='NOT_DELETE'",
                            Long.class,
                            row.get("biz_id"),
                            tenant,
                            row.get("target_entity_id"),
                            payload.getStr("assignmentVersion"));
            return count == 1;
        }
        if (type.equals("STATION_TRANSFER_REQUESTED"))
            return jdbc.queryForObject(
                            "SELECT COUNT(*) FROM delivery_local_order_transfer WHERE id=? AND"
                                    + " tenant_id=? AND status='PENDING'",
                            Long.class,
                            row.get("biz_id"),
                            tenant)
                    == 1;
        if (type.equals("STATION_REPLENISH_SHIPPED"))
            return jdbc.queryForObject(
                            "SELECT COUNT(*) FROM logistics_station_replenish WHERE id=? AND"
                                    + " tenant_id=? AND status='SHIPPED' AND"
                                    + " notification_ship_version=?",
                            Long.class,
                            row.get("biz_id"),
                            tenant,
                            payload.getStr("shipVersion"))
                    == 1;
        return true;
    }

    private void finish(Map<String, Object> row, String owner, String status) {
        jdbc.update(
                "UPDATE app_push_outbox SET status=?,lease_until=NULL WHERE id=? AND lease_owner=?",
                status,
                row.get("id"),
                owner);
    }

    private void send(Map<String, Object> row, String owner) throws Exception {
        if (config.getDisabledEvents().contains(String.valueOf(row.get("event_type")))) {
            finish(row, owner, "DISABLED");
            return;
        }
        if (String.valueOf(row.get("recipient_user_id")).isBlank()) {
            finish(row, owner, "NO_RECIPIENT");
            return;
        }
        if (!live(row)) {
            finish(row, owner, "SKIPPED");
            return;
        }
        String type = String.valueOf(row.get("event_type"));
        boolean reminder = type.equals("STATION_DELIVERY_UNFINISHED_REMINDER");
        if (isDeliveryNotice(row) && !claimDeliveryNotice(row, owner)) return;
        if (reminder
                && jdbc.queryForObject(
                                "SELECT COUNT(*) FROM app_push_delivery WHERE notification_id=? AND"
                                        + " status='ACCEPTED'",
                                Long.class,
                                row.get("notification_id"))
                        == 0) {
            var waits =
                    jdbc.queryForList(
                            "SELECT TIMESTAMPDIFF(SECOND,NOW(),DATE_ADD(last_accepted_at,INTERVAL"
                                + " 30 MINUTE)) wait_seconds FROM delivery_order_reminder_plan"
                                + " WHERE local_order_id=? AND tenant_id=? AND assignment_version=?"
                                + " AND active=1",
                            row.get("biz_id"),
                            row.get("tenant_id"),
                            JSONUtil.parseObj(row.get("payload_json").toString())
                                    .getStr("assignmentVersion"));
            if (waits.isEmpty()) {
                finish(row, owner, "SKIPPED");
                return;
            }
            Number seconds = (Number) waits.get(0).get("wait_seconds");
            if (seconds != null && seconds.intValue() > 0) {
                jdbc.update(
                        "UPDATE app_push_outbox SET"
                                + " status='RETRY_WAIT',next_retry_at=DATE_ADD(NOW(),INTERVAL ?"
                                + " SECOND),lease_until=NULL WHERE id=? AND lease_owner=?",
                        seconds.intValue(),
                        row.get("id"),
                        owner);
                return;
            }
        }
        var devices =
                jdbc.queryForList(
                        "SELECT * FROM app_push_device WHERE tenant_id=? AND user_id=? AND active=1"
                                + " AND session_expires_at>NOW() AND environment=? AND app_id=?",
                        row.get("tenant_id"),
                        row.get("recipient_user_id"),
                        config.getEnvironment(),
                        config.getAppId());
        if (devices.isEmpty()) {
            finish(row, owner, "NO_DEVICE");
            return;
        }
        jdbc.update(
                "UPDATE app_push_delivery d JOIN app_push_device p ON p.id=d.device_id SET"
                        + " d.status='SKIPPED' WHERE d.notification_id=? AND d.status='PENDING' AND"
                        + " (p.active=0 OR p.binding_version<>d.binding_version OR"
                        + " p.session_expires_at<=NOW() OR p.user_id<>?)",
                row.get("notification_id"),
                row.get("recipient_user_id"));
        for (var device : devices) {
            if (jdbc.update(
                            "UPDATE app_push_outbox SET lease_until=DATE_ADD(NOW(),INTERVAL 60"
                                + " SECOND) WHERE id=? AND lease_owner=? AND status='PROCESSING'",
                            row.get("id"),
                            owner)
                    != 1) return;
            if (isDeliveryNotice(row)
                    && jdbc.update(
                                    "UPDATE delivery_order_reminder_plan SET"
                                        + " send_lease_until=DATE_ADD(NOW(),INTERVAL 60 SECOND)"
                                        + " WHERE send_lease_owner=? AND active=1",
                                    owner)
                            != 1) return;
            String binding = device.get("binding_version").toString();
            String requestId =
                    UUID.nameUUIDFromBytes(
                                    (row.get("notification_id")
                                                    + ":"
                                                    + device.get("id")
                                                    + ":"
                                                    + binding)
                                            .getBytes(StandardCharsets.UTF_8))
                            .toString();
            jdbc.update(
                    "INSERT IGNORE INTO"
                        + " app_push_delivery(id,notification_id,device_id,binding_version,status,request_id)"
                        + " VALUES(?,?,?,?,'PENDING',?)",
                    IdWorker.getId(),
                    row.get("notification_id"),
                    device.get("id"),
                    binding,
                    requestId);
            String status =
                    jdbc.queryForObject(
                            "SELECT status FROM app_push_delivery WHERE notification_id=? AND"
                                    + " device_id=? AND binding_version=?",
                            String.class,
                            row.get("notification_id"),
                            device.get("id"),
                            binding);
            if ("ACCEPTED".equals(status)
                    || "SKIPPED".equals(status)
                    || "INVALID_CID".equals(status)) continue;
            var current =
                    jdbc.queryForList(
                            "SELECT id FROM app_push_device WHERE id=? AND active=1 AND"
                                + " session_expires_at>NOW() AND binding_version=? AND user_id=?",
                            device.get("id"),
                            binding,
                            row.get("recipient_user_id"));
            if (current.isEmpty() || !live(row)) {
                jdbc.update(
                        "UPDATE app_push_delivery SET status='SKIPPED' WHERE notification_id=? AND"
                                + " device_id=? AND binding_version=?",
                        row.get("notification_id"),
                        device.get("id"),
                        binding);
                continue;
            }
            if (isDeliveryNotice(row) && deferRecentDelivery(row, owner, device, binding)) return;
            try {
                var body = new LinkedHashMap<String, Object>();
                body.put("appId", config.getAppId());
                body.put("environment", config.getEnvironment());
                body.put("cids", List.of(device.get("cid")));
                body.put("title", row.get("title"));
                body.put("content", row.get("content"));
                body.put("payload", JSONUtil.parseObj(row.get("payload_json").toString()));
                body.put("requestId", requestId);
                body.put(
                        "ttl",
                        Math.max(
                                1,
                                Math.min(
                                        86400000L,
                                        ((java.util.Date) row.get("expires_at")).getTime()
                                                - System.currentTimeMillis())));
                String json = JSONUtil.toJsonStr(body),
                        nonce = UUID.randomUUID().toString(),
                        time = String.valueOf(System.currentTimeMillis());
                URI uri = URI.create(config.getBridgeUrl());
                if (!"https".equals(uri.getScheme()))
                    throw new IllegalStateException("Bridge requires HTTPS");
                String canonical =
                        "POST\n"
                                + uri.getPath()
                                + "\n"
                                + time
                                + "\n"
                                + nonce
                                + "\n"
                                + hex(
                                        MessageDigest.getInstance("SHA-256")
                                                .digest(json.getBytes(StandardCharsets.UTF_8)));
                Mac mac = Mac.getInstance("HmacSHA256");
                mac.init(
                        new SecretKeySpec(
                                config.getBridgeSecret().getBytes(StandardCharsets.UTF_8),
                                "HmacSHA256"));
                var req =
                        HttpRequest.newBuilder(uri)
                                .timeout(Duration.ofSeconds(15))
                                .header("Content-Type", "application/json")
                                .header("x-push-time", time)
                                .header("x-push-nonce", nonce)
                                .header(
                                        "x-push-signature",
                                        hex(
                                                mac.doFinal(
                                                        canonical.getBytes(
                                                                StandardCharsets.UTF_8))))
                                .POST(HttpRequest.BodyPublishers.ofString(json))
                                .build();
                var response = client.send(req, HttpResponse.BodyHandlers.ofString());
                var result = JSONUtil.parseObj(response.body());
                if (response.statusCode() == 200
                        && requestId.equals(result.getStr("requestId"))
                        && (Boolean.TRUE.equals(result.getBool("invalidCid"))
                                || Boolean.TRUE.equals(result.getBool("ignored")))) {
                    boolean invalid = Boolean.TRUE.equals(result.getBool("invalidCid"));
                    if (invalid)
                        jdbc.update(
                                "UPDATE app_push_device SET active=0 WHERE id=? AND"
                                        + " binding_version=?",
                                device.get("id"),
                                binding);
                    jdbc.update(
                            "UPDATE app_push_delivery SET status=? WHERE notification_id=? AND"
                                    + " device_id=? AND binding_version=?",
                            invalid ? "INVALID_CID" : "SKIPPED",
                            row.get("notification_id"),
                            device.get("id"),
                            binding);
                    continue;
                }
                if (response.statusCode() != 200
                        || !requestId.equals(result.getStr("requestId"))
                        || !Boolean.TRUE.equals(result.getBool("accepted")))
                    throw new IllegalStateException("Bridge rejected");
                jdbc.update(
                        "UPDATE app_push_delivery SET status='ACCEPTED',accepted_at=NOW() WHERE"
                                + " notification_id=? AND device_id=? AND binding_version=?",
                        row.get("notification_id"),
                        device.get("id"),
                        binding);
                if (reminder || type.equals("STATION_DELIVERY_ASSIGNED"))
                    jdbc.update(
                            "UPDATE delivery_order_reminder_plan SET"
                                + " last_accepted_at=NOW(),next_due_at=GREATEST(next_due_at,DATE_ADD(NOW(),INTERVAL"
                                + " 30 MINUTE)) WHERE tenant_id=? AND local_order_id=? AND"
                                + " assignment_version=?",
                            row.get("tenant_id"),
                            row.get("biz_id"),
                            JSONUtil.parseObj(row.get("payload_json").toString())
                                    .getStr("assignmentVersion"));
            } catch (Exception e) {
                jdbc.update(
                        "UPDATE app_push_delivery SET last_error=? WHERE notification_id=? AND"
                                + " device_id=? AND binding_version=?",
                        e.getClass().getSimpleName(),
                        row.get("notification_id"),
                        device.get("id"),
                        binding);
            }
        }
        if (jdbc.queryForObject(
                        "SELECT COUNT(*) FROM app_push_delivery WHERE notification_id=? AND"
                                + " status='PENDING'",
                        Long.class,
                        row.get("notification_id"))
                > 0) throw new IllegalStateException("Device delivery pending");
        long accepted =
                jdbc.queryForObject(
                        "SELECT COUNT(*) FROM app_push_delivery WHERE notification_id=? AND"
                                + " status='ACCEPTED'",
                        Long.class,
                        row.get("notification_id"));
        finish(row, owner, accepted > 0 ? "ACCEPTED" : "SKIPPED");
    }

    private boolean isDeliveryNotice(Map<String, Object> row) {
        return List.of("STATION_DELIVERY_ASSIGNED", "STATION_DELIVERY_UNFINISHED_REMINDER")
                .contains(String.valueOf(row.get("event_type")));
    }

    private boolean claimDeliveryNotice(Map<String, Object> row, String owner) {
        String version =
                JSONUtil.parseObj(row.get("payload_json").toString()).getStr("assignmentVersion");
        if (jdbc.update(
                        "UPDATE delivery_order_reminder_plan SET"
                            + " send_lease_owner=?,send_lease_until=? WHERE tenant_id=? AND"
                            + " local_order_id=? AND assignment_version=? AND active=1 AND"
                            + " (send_lease_until IS NULL OR send_lease_until<NOW())",
                        owner,
                        new java.sql.Timestamp(System.currentTimeMillis() + 60000),
                        row.get("tenant_id"),
                        row.get("biz_id"),
                        version)
                == 1) return true;
        jdbc.update(
                "UPDATE app_push_outbox SET status='RETRY_WAIT',next_retry_at=?,lease_until=NULL"
                        + " WHERE id=? AND lease_owner=?",
                new java.sql.Timestamp(System.currentTimeMillis() + 30000),
                row.get("id"),
                owner);
        return false;
    }

    private boolean deferRecentDelivery(
            Map<String, Object> row, String owner, Map<String, Object> device, String binding) {
        // Partial success in an older task must not bypass a newer round accepted on this device.
        var accepted =
                jdbc.queryForList(
                        "SELECT d.accepted_at,n.payload_json FROM app_push_delivery d JOIN"
                            + " app_business_notification n ON n.id=d.notification_id WHERE"
                            + " d.status='ACCEPTED' AND d.device_id=? AND d.binding_version=? AND"
                            + " n.tenant_id=? AND n.biz_id=? AND n.target_entity_id=? AND n.id<>?"
                            + " AND n.event_type IN"
                            + " ('STATION_DELIVERY_ASSIGNED','STATION_DELIVERY_UNFINISHED_REMINDER')"
                            + " AND d.accepted_at>?",
                        device.get("id"),
                        binding,
                        row.get("tenant_id"),
                        row.get("biz_id"),
                        row.get("target_entity_id"),
                        row.get("notification_id"),
                        new java.sql.Timestamp(System.currentTimeMillis() - 1800000));
        String version =
                JSONUtil.parseObj(row.get("payload_json").toString()).getStr("assignmentVersion");
        long due = 0;
        for (var delivery : accepted)
            if (version.equals(
                    JSONUtil.parseObj(delivery.get("payload_json").toString())
                            .getStr("assignmentVersion")))
                due =
                        Math.max(
                                due,
                                ((java.util.Date) delivery.get("accepted_at")).getTime() + 1800000);
        if (due <= System.currentTimeMillis()) return false;
        jdbc.update(
                "UPDATE app_push_outbox SET status='RETRY_WAIT',next_retry_at=?,lease_until=NULL"
                        + " WHERE id=? AND lease_owner=?",
                new java.sql.Timestamp(due),
                row.get("id"),
                owner);
        return true;
    }

    static String hex(byte[] bytes) {
        return HexFormat.of().formatHex(bytes);
    }
}
