-- 配送站主数据只保留 delivery_station。logistics_station 是早期兼容表，代码已不再读写。

DROP TABLE IF EXISTS `logistics_station`;
