-- Supports databases migrated before review; safe after the revised 20261010 migration.
SET @push_lease_ddl = IF(
 (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE()
  AND table_name='delivery_order_reminder_plan' AND column_name='send_lease_owner')=0,
 'ALTER TABLE delivery_order_reminder_plan ADD COLUMN send_lease_owner varchar(64) NULL',
 'SELECT 1');
PREPARE push_lease_stmt FROM @push_lease_ddl;
EXECUTE push_lease_stmt;
DEALLOCATE PREPARE push_lease_stmt;
SET @push_lease_ddl = IF(
 (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE()
  AND table_name='delivery_order_reminder_plan' AND column_name='send_lease_until')=0,
 'ALTER TABLE delivery_order_reminder_plan ADD COLUMN send_lease_until datetime NULL',
 'SELECT 1');
PREPARE push_lease_stmt FROM @push_lease_ddl;
EXECUTE push_lease_stmt;
DEALLOCATE PREPARE push_lease_stmt;
