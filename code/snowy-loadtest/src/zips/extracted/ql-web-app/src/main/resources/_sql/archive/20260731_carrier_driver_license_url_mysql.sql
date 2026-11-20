-- 承运商门户新增司机：驾驶证/行驶证存的是图片 URL，原 varchar(64)/varchar(256) 过短会截断报 500
-- 将 driver_license、remark 扩容以容纳 OSS/CDN 地址

ALTER TABLE `logistics_carrier_driver`
  MODIFY COLUMN `driver_license` varchar(512) DEFAULT NULL COMMENT '驾驶证号或驾驶证照片URL',
  MODIFY COLUMN `remark` varchar(1024) DEFAULT NULL COMMENT '备注（可含行驶证照片URL等）';

ALTER TABLE `logistics_carrier_vehicle`
  MODIFY COLUMN `remark` varchar(1024) DEFAULT NULL;
