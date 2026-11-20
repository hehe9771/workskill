package vip.ql.common.push;

import cn.hutool.json.JSONUtil;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import vip.ql.common.exception.CommonException;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "ql.app-push.enabled", havingValue = "true")
public class AppNotificationService {
    private final JdbcTemplate jdbc;
    private final AppPushProperties config;

    public record Target(String userId, String roleId, String entityType, String entityId) {}

    public Target user(Long userId) {
        return new Target(String.valueOf(userId), "", "", "");
    }

    public Target station(String tenant, Long id) {
        var rows =
                jdbc.queryForList(
                        "SELECT user_id FROM delivery_station WHERE id=? AND tenant_id=? AND"
                                + " delete_flag='NOT_DELETE'",
                        id,
                        tenant);
        if (rows.size() != 1 || rows.get(0).get("user_id") == null)
            return unresolved("station", id);
        String uid = rows.get(0).get("user_id").toString();
        var roles =
                jdbc.queryForList(
                        "SELECT id FROM biz_role WHERE user_id=? AND tenant_id=? AND"
                            + " delete_flag='NOT_DELETE' AND status IN ('active','pending_payment')"
                            + " AND beneficiary_code IN"
                            + " ('deliveryStation','providerA','custom_stationmaster','custom_meng')"
                            + " ORDER BY create_time DESC",
                        uid,
                        tenant);
        if (roles.isEmpty()) return unresolved("station", id);
        return new Target(uid, roles.get(0).get("id").toString(), "station", String.valueOf(id));
    }

    public Target replenishStation(String tenant, Long id, String source) {
        if (!List.of("DELIVERY", "LOGISTICS").contains(Objects.toString(source, "")))
            return unresolved("station", id);
        return station(tenant, id);
    }

    public Target warehouse(String tenant, Long id) {
        var rows =
                jdbc.queryForList(
                        "SELECT user_id,role_id FROM logistics_warehouse WHERE id=? AND tenant_id=?"
                                + " AND delete_flag='NOT_DELETE'",
                        id,
                        tenant);
        if (rows.size() != 1) return unresolved("warehouse", id);
        Object role = rows.get(0).get("role_id"), owner = rows.get(0).get("user_id");
        if (owner == null && role != null) {
            var linked =
                    jdbc.queryForList(
                            "SELECT user_id FROM biz_role WHERE id=? AND tenant_id=? AND"
                                    + " beneficiary_code='deliveryWarehouse' AND status IN"
                                    + " ('active','pending_payment') AND delete_flag='NOT_DELETE'",
                            role,
                            tenant);
            if (!linked.isEmpty()) owner = linked.get(0).get("user_id");
        }
        if (owner == null) return unresolved("warehouse", id);
        String uid = owner.toString();
        var roles =
                jdbc.queryForList(
                        "SELECT id FROM biz_role WHERE user_id=? AND tenant_id=? AND"
                            + " delete_flag='NOT_DELETE' AND status IN ('active','pending_payment')"
                            + " AND beneficiary_code='deliveryWarehouse' ORDER BY (id=?)"
                            + " DESC,create_time DESC",
                        uid,
                        tenant,
                        role);
        if (roles.isEmpty()) return unresolved("warehouse", id);
        return new Target(uid, roles.get(0).get("id").toString(), "warehouse", String.valueOf(id));
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void record(
            String tenant,
            PushEventType type,
            String transitionKey,
            String bizType,
            Long bizId,
            Target target,
            Map<String, Object> extra,
            Instant expires) {
        if (target == null) throw new CommonException("通知接收人缺失");
        if (target.userId() == null || "null".equals(target.userId())) {
            log.warn("Notification recipient unresolved type={} bizId={}", type, bizId);
            target = new Target("", target.roleId(), target.entityType(), target.entityId());
        }
        String dedup =
                type.name()
                        + ":"
                        + transitionKey
                        + ":"
                        + target.userId()
                        + ":"
                        + target.roleId()
                        + ":"
                        + target.entityType()
                        + ":"
                        + target.entityId();
        long id = IdWorker.getId();
        String eventId =
                UUID.nameUUIDFromBytes(
                                (tenant + ":" + dedup)
                                        .getBytes(java.nio.charset.StandardCharsets.UTF_8))
                        .toString();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("version", 1);
        payload.put("eventId", eventId);
        payload.put("type", type.name());
        payload.put("notificationId", String.valueOf(id));
        payload.put("recipientUserId", target.userId());
        payload.put("bizType", bizType);
        payload.put("bizId", String.valueOf(bizId));
        if (!target.roleId().isBlank()) {
            payload.put("targetRoleId", target.roleId());
            payload.put("targetEntityType", target.entityType());
            payload.put("targetEntityId", target.entityId());
        }
        payload.putAll(extra);
        String json = JSONUtil.toJsonStr(payload);
        if (json.length() >= 800) throw new CommonException("推送数据过长");
        int inserted =
                jdbc.update(
                        "INSERT IGNORE INTO"
                            + " app_business_notification(id,tenant_id,event_id,dedup_key,event_type,recipient_user_id,target_role_id,target_entity_type,target_entity_id,biz_type,biz_id,title,content,payload_json,occurred_at,expires_at)"
                            + " VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,NOW(),?)",
                        id,
                        tenant,
                        eventId,
                        dedup,
                        type.name(),
                        target.userId(),
                        target.roleId(),
                        target.entityType(),
                        target.entityId(),
                        bizType,
                        bizId,
                        type.title,
                        type.content,
                        json,
                        Timestamp.from(expires));
        if (inserted == 1)
            jdbc.update(
                    "INSERT INTO"
                        + " app_push_outbox(id,tenant_id,notification_id,environment,app_id,status,next_retry_at,expires_at)"
                        + " VALUES(?,?,?,?,?,'PENDING',NOW(),?)",
                    IdWorker.getId(),
                    tenant,
                    id,
                    config.getEnvironment(),
                    config.getAppId(),
                    Timestamp.from(expires));
    }

    private Target unresolved(String entity, Long id) {
        log.warn("Notification recipient unresolved entity={} id={}", entity, id);
        return new Target("", "", entity, String.valueOf(id));
    }

    public Instant ordinaryExpiry() {
        return Instant.now().plusSeconds(86400);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void shipped(String tenant, Long orderId, Long userId) {
        record(
                tenant,
                PushEventType.USER_ORDER_SHIPPED,
                String.valueOf(orderId),
                "shop_order",
                orderId,
                user(userId),
                Map.of(),
                ordinaryExpiry());
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void purchaseShipped(String tenant, Long orderId) {
        var warehouses =
                jdbc.queryForList(
                        "SELECT DISTINCT warehouse_id FROM logistics_purchase_order_item WHERE"
                            + " order_id=? AND tenant_id=? AND delete_flag='NOT_DELETE' AND"
                            + " warehouse_id IS NOT NULL AND quantity>0 UNION SELECT warehouse_id"
                            + " FROM logistics_purchase_order WHERE id=? AND tenant_id=? AND"
                            + " warehouse_id IS NOT NULL",
                        orderId,
                        tenant,
                        orderId,
                        tenant);
        for (var row : warehouses) {
            Long wid = ((Number) row.get("warehouse_id")).longValue();
            record(
                    tenant,
                    PushEventType.WAREHOUSE_PURCHASE_SHIPPED,
                    String.valueOf(orderId),
                    "warehouse_purchase",
                    orderId,
                    warehouse(tenant, wid),
                    Map.of(),
                    ordinaryExpiry());
        }
    }

    public Map<String, Object> page(String tenant, String uid, int current, int size) {
        current = Math.max(1, current);
        size = Math.max(1, Math.min(100, size));
        var rows =
                jdbc.queryForList(
                        "SELECT * FROM app_business_notification WHERE tenant_id=? AND"
                                + " recipient_user_id=? ORDER BY occurred_at DESC,id DESC LIMIT ?"
                                + " OFFSET ?",
                        tenant,
                        uid,
                        size,
                        (current - 1) * size);
        var result = rows.stream().map(this::view).toList();
        Long total =
                jdbc.queryForObject(
                        "SELECT COUNT(*) FROM app_business_notification WHERE tenant_id=? AND"
                                + " recipient_user_id=?",
                        Long.class,
                        tenant,
                        uid);
        return Map.of(
                "records",
                result,
                "total",
                total,
                "current",
                current,
                "size",
                size,
                "pages",
                (total + size - 1) / size);
    }

    public Map<String, Object> detail(String tenant, String uid, String id) {
        var rows =
                jdbc.queryForList(
                        "SELECT * FROM app_business_notification WHERE tenant_id=? AND"
                                + " recipient_user_id=? AND id=?",
                        tenant,
                        uid,
                        id);
        if (rows.isEmpty()) throw new CommonException("通知不存在或无权访问");
        return view(rows.get(0));
    }

    private Map<String, Object> view(Map<String, Object> row) {
        var result = new LinkedHashMap<String, Object>();
        for (String key :
                List.of(
                        "id",
                        "event_id",
                        "event_type",
                        "title",
                        "content",
                        "target_role_id",
                        "biz_type",
                        "biz_id")) {
            String[] parts = key.split("_");
            String camel = parts[0];
            for (int i = 1; i < parts.length; i++)
                camel += Character.toUpperCase(parts[i].charAt(0)) + parts[i].substring(1);
            result.put(camel, row.get(key) == null ? "" : row.get(key).toString());
        }
        result.put("payload", JSONUtil.parseObj(row.get("payload_json").toString()));
        result.put("read", row.get("read_at") != null);
        result.put("occurredAt", String.valueOf(row.get("occurred_at")));
        return result;
    }

    public long unread(String tenant, String uid) {
        return jdbc.queryForObject(
                "SELECT COUNT(*) FROM app_business_notification WHERE tenant_id=? AND"
                        + " recipient_user_id=? AND read_at IS NULL",
                Long.class,
                tenant,
                uid);
    }

    public void read(String tenant, String uid, String id, boolean all) {
        if (all)
            jdbc.update(
                    "UPDATE app_business_notification SET read_at=COALESCE(read_at,NOW()) WHERE"
                            + " tenant_id=? AND recipient_user_id=?",
                    tenant,
                    uid);
        else {
            detail(tenant, uid, id);
            jdbc.update(
                    "UPDATE app_business_notification SET read_at=COALESCE(read_at,NOW()) WHERE"
                            + " tenant_id=? AND recipient_user_id=? AND id=?",
                    tenant,
                    uid,
                    id);
        }
    }
}
