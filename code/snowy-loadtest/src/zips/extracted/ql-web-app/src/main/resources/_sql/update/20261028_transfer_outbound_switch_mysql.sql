-- 用户端仓储调拨出库开关。空或 Y 为开启，N 为关闭。
ALTER TABLE logistics_unit_order_allowance
    ADD COLUMN transfer_outbound_enabled varchar(8) NULL COMMENT '用户端调拨出库开关 Y/N';

UPDATE logistics_unit_order_allowance
SET transfer_outbound_enabled = 'Y'
WHERE transfer_outbound_enabled IS NULL;
