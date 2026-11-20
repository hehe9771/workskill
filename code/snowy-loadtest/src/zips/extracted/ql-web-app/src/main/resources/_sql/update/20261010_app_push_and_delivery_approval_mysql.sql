-- Apply on the shared business MySQL database before enabling ql.app-push.
CREATE TABLE app_push_device (
 id bigint NOT NULL PRIMARY KEY, tenant_id varchar(20) NOT NULL,
 environment varchar(16) NOT NULL, app_id varchar(64) NOT NULL, cid varchar(128) NOT NULL,
 installation_id varchar(64) NOT NULL, user_id varchar(20) NOT NULL,
 session_hash varchar(64) NOT NULL, session_started_at bigint NOT NULL, session_expires_at datetime NOT NULL,
 binding_version varchar(64) NOT NULL, active tinyint NOT NULL DEFAULT 1,
 platform varchar(16) NOT NULL, last_seen_at datetime NOT NULL,
 UNIQUE KEY uk_device(environment,app_id,cid), KEY idx_user(tenant_id,user_id,active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE app_business_notification (
 id bigint NOT NULL PRIMARY KEY, tenant_id varchar(20) NOT NULL, event_id varchar(64) NOT NULL,
 dedup_key varchar(255) NOT NULL, event_type varchar(64) NOT NULL, recipient_user_id varchar(20) NOT NULL,
 target_role_id varchar(20) NOT NULL DEFAULT '', target_entity_type varchar(32) NOT NULL DEFAULT '',
 target_entity_id varchar(20) NOT NULL DEFAULT '', biz_type varchar(32) NOT NULL, biz_id bigint NOT NULL,
 title varchar(64) NOT NULL, content varchar(255) NOT NULL, payload_json text NOT NULL,
 occurred_at datetime NOT NULL, read_at datetime NULL, expires_at datetime NOT NULL,
 UNIQUE KEY uk_event(tenant_id,dedup_key), KEY idx_inbox(tenant_id,recipient_user_id,occurred_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE app_push_outbox (
 id bigint NOT NULL PRIMARY KEY, tenant_id varchar(20) NOT NULL, notification_id bigint NOT NULL,
 environment varchar(16) NOT NULL, app_id varchar(64) NOT NULL,
 status varchar(24) NOT NULL, retry_count int NOT NULL DEFAULT 0, next_retry_at datetime NOT NULL,
 expires_at datetime NOT NULL, lease_until datetime NULL, lease_owner varchar(64) NULL,
 last_error varchar(128) NULL, UNIQUE KEY uk_notification(notification_id),
 KEY idx_work(status,next_retry_at,lease_until)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
CREATE TABLE app_push_delivery (
 id bigint NOT NULL PRIMARY KEY, notification_id bigint NOT NULL, device_id bigint NOT NULL,
 binding_version varchar(64) NOT NULL, status varchar(24) NOT NULL,
 request_id varchar(64) NOT NULL, accepted_at datetime NULL, last_error varchar(128) NULL,
 UNIQUE KEY uk_delivery(notification_id,device_id,binding_version)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
ALTER TABLE delivery_local_order ADD COLUMN assignment_version bigint NOT NULL DEFAULT 1,
 ADD COLUMN assigned_at datetime NULL;
ALTER TABLE delivery_local_order_transfer ADD COLUMN status varchar(24) NOT NULL DEFAULT 'LEGACY_COMPLETED',
 ADD COLUMN applicant_user_id bigint NULL, ADD COLUMN applicant_role_id bigint NULL,
 ADD COLUMN applicant_account_domain varchar(8) NULL, ADD COLUMN expected_assignment_version bigint NULL,
 ADD COLUMN decision_user_id bigint NULL, ADD COLUMN decision_time datetime NULL,
 ADD COLUMN reject_reason varchar(200) NULL, ADD COLUMN version int NOT NULL DEFAULT 1,
 ADD COLUMN pending_order_id bigint GENERATED ALWAYS AS (CASE WHEN status='PENDING' THEN local_order_id ELSE NULL END) STORED,
 ADD UNIQUE KEY uk_pending_order(tenant_id,pending_order_id);
CREATE TABLE delivery_order_reminder_plan (
 id bigint NOT NULL PRIMARY KEY, tenant_id varchar(20) NOT NULL, local_order_id bigint NOT NULL,
 station_id bigint NOT NULL, assignment_version bigint NOT NULL, assigned_at datetime NOT NULL,
 next_due_at datetime NOT NULL, round_no bigint NOT NULL DEFAULT 0, active tinyint NOT NULL DEFAULT 1,
 last_accepted_at datetime NULL,
 send_lease_owner varchar(64) NULL, send_lease_until datetime NULL,
 UNIQUE KEY uk_assignment(tenant_id,local_order_id,assignment_version),
 KEY idx_due(active,next_due_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
ALTER TABLE logistics_station_replenish ADD COLUMN notification_ship_version bigint NOT NULL DEFAULT 0,
 ADD COLUMN station_source varchar(16) NOT NULL DEFAULT 'UNKNOWN';
-- Historical rows are classified only if exactly one business source exists.
UPDATE logistics_station_replenish r LEFT JOIN delivery_station d ON d.id=r.station_id AND d.tenant_id=r.tenant_id AND d.delete_flag='NOT_DELETE' LEFT JOIN logistics_station l ON l.id=r.station_id AND l.tenant_id=r.tenant_id AND l.delete_flag='NOT_DELETE'
 SET r.station_source=CASE WHEN d.id IS NOT NULL AND l.id IS NULL THEN 'DELIVERY' WHEN l.id IS NOT NULL AND d.id IS NULL THEN 'LOGISTICS' ELSE 'UNKNOWN' END;
-- Deliberately do not send historical N03; each unfinished order starts counting at migration time.
UPDATE delivery_local_order SET tenant_id='-1' WHERE tenant_id IS NULL;
UPDATE delivery_local_order_transfer SET tenant_id='-1' WHERE tenant_id IS NULL;
UPDATE delivery_local_order SET assigned_at=NOW() WHERE assigned_at IS NULL AND station_id IS NOT NULL;
INSERT INTO delivery_order_reminder_plan(id,tenant_id,local_order_id,station_id,assignment_version,assigned_at,next_due_at)
 SELECT id,COALESCE(tenant_id,'-1'),id,station_id,assignment_version,NOW(),DATE_ADD(NOW(),INTERVAL 30 MINUTE)
 FROM delivery_local_order WHERE station_id IS NOT NULL AND delivery_status IN ('10','20') AND delete_flag='NOT_DELETE';
