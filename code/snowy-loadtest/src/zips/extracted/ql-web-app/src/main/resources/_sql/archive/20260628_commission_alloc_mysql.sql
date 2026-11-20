-- 10首购单佣金模拟分配
DROP PROCEDURE IF EXISTS alloc_first_purchase;
DELIMITER $$
CREATE PROCEDURE alloc_first_purchase()
BEGIN
  DECLARE done INT DEFAULT 0;
  DECLARE oid, ouser, oprovince, ocity, odistrict, referrer_id, parent_svc VARCHAR(20);
  DECLARE opay DECIMAL(12,2);
  DECLARE referrer_type VARCHAR(32);

  DECLARE cur CURSOR FOR
    SELECT o.id, o.user_id, o.pay_amount, a.province, a.city, a.district
    FROM shop_order o JOIN shop_order_address a ON a.order_id = o.id
    WHERE o.order_no LIKE 'ORD-F-%' AND o.id NOT IN (SELECT DISTINCT order_id FROM shop_order_alloc_detail WHERE order_id LIKE '206708F1%');
  DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = 1;

  OPEN cur;
  read_loop: LOOP
    FETCH cur INTO oid, ouser, opay, oprovince, ocity, odistrict;
    IF done THEN LEAVE read_loop; END IF;

    -- 省代理 1%
    INSERT IGNORE INTO shop_order_alloc_detail (id, tenant_id, order_id, product_id, beneficiary_user_id, role_code, alloc_amount, settle_status, remark, delete_flag, create_time, create_user)
    VALUES (CONCAT('CC', DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'), FLOOR(RAND()*99999)), '-1', oid, '2065840100000000001', '2067200100000000001', 'PROVINCE_AGENT', ROUND(opay*0.01,2), 'SETTLED', '首购省代理1%', 'NOT_DELETE', NOW(), '1543837863788879871');

    -- 市代理
    IF ocity = '广州市' THEN
      INSERT IGNORE INTO shop_order_alloc_detail (id, tenant_id, order_id, product_id, beneficiary_user_id, role_code, alloc_amount, settle_status, remark, delete_flag, create_time, create_user)
      VALUES (CONCAT('CC', DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'), FLOOR(RAND()*99999)), '-1', oid, '2065840100000000001', '2067200100000000002', 'CITY_AGENT', ROUND(opay*0.01,2), 'SETTLED', '首购广州代理1%', 'NOT_DELETE', NOW(), '1543837863788879871');
    ELSEIF ocity = '深圳市' THEN
      INSERT IGNORE INTO shop_order_alloc_detail (id, tenant_id, order_id, product_id, beneficiary_user_id, role_code, alloc_amount, settle_status, remark, delete_flag, create_time, create_user)
      VALUES (CONCAT('CC', DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'), FLOOR(RAND()*99999)), '-1', oid, '2065840100000000001', '2067200100000000501', 'CITY_AGENT', ROUND(opay*0.01,2), 'SETTLED', '首购深圳代理1%', 'NOT_DELETE', NOW(), '1543837863788879871');
    END IF;

    -- 区代理
    IF odistrict = '天河区' THEN
      INSERT IGNORE INTO shop_order_alloc_detail (id, tenant_id, order_id, product_id, beneficiary_user_id, role_code, alloc_amount, settle_status, remark, delete_flag, create_time, create_user)
      VALUES (CONCAT('CC', DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'), FLOOR(RAND()*99999)), '-1', oid, '2065840100000000001', '2067200100000000003', 'DISTRICT_AGENT', ROUND(opay*0.01,2), 'SETTLED', '首购天河代理1%', 'NOT_DELETE', NOW(), '1543837863788879871');
    ELSEIF odistrict = '南山区' THEN
      INSERT IGNORE INTO shop_order_alloc_detail (id, tenant_id, order_id, product_id, beneficiary_user_id, role_code, alloc_amount, settle_status, remark, delete_flag, create_time, create_user)
      VALUES (CONCAT('CC', DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'), FLOOR(RAND()*99999)), '-1', oid, '2065840100000000001', '2067200100000000502', 'DISTRICT_AGENT', ROUND(opay*0.01,2), 'SETTLED', '首购南山代理1%', 'NOT_DELETE', NOW(), '1543837863788879871');
    ELSEIF odistrict = '白云区' THEN
      INSERT IGNORE INTO shop_order_alloc_detail (id, tenant_id, order_id, product_id, beneficiary_user_id, role_code, alloc_amount, settle_status, remark, delete_flag, create_time, create_user)
      VALUES (CONCAT('CC', DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'), FLOOR(RAND()*99999)), '-1', oid, '2065840100000000001', '2067200100000000503', 'DISTRICT_AGENT', ROUND(opay*0.01,2), 'SETTLED', '首购白云代理1%', 'NOT_DELETE', NOW(), '1543837863788879871');
    END IF;

    -- 仓储 ¥2 + 配送 ¥8 + 招商 ¥0.20
    INSERT IGNORE INTO shop_order_alloc_detail (id, tenant_id, order_id, product_id, beneficiary_user_id, role_code, alloc_amount, settle_status, remark, delete_flag, create_time, create_user)
    VALUES (CONCAT('CC', DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'), FLOOR(RAND()*99999)), '-1', oid, '2065840100000000001', '2067200100000000007', 'WAREHOUSE', 2.00, 'SETTLED', '首购仓储', 'NOT_DELETE', NOW(), '1543837863788879871');
    INSERT IGNORE INTO shop_order_alloc_detail (id, tenant_id, order_id, product_id, beneficiary_user_id, role_code, alloc_amount, settle_status, remark, delete_flag, create_time, create_user)
    VALUES (CONCAT('CC', DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'), FLOOR(RAND()*99999)), '-1', oid, '2065840100000000001', '2067200100000000008', 'DELIVERY_STATION', 8.00, 'SETTLED', '首购配送', 'NOT_DELETE', NOW(), '1543837863788879871');
    INSERT IGNORE INTO shop_order_alloc_detail (id, tenant_id, order_id, product_id, beneficiary_user_id, role_code, alloc_amount, settle_status, remark, delete_flag, create_time, create_user)
    VALUES (CONCAT('CC', DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'), FLOOR(RAND()*99999)), '-1', oid, '2065840100000000001', '2067200100000000009', 'INVESTMENT_CENTER', 0.20, 'PENDING', '首购招商(未达1万箱)', 'NOT_DELETE', NOW(), '1543837863788879871');

    -- 推荐人佣金
    SELECT ag.parent_user_id INTO referrer_id FROM agent_user ag WHERE ag.user_id = ouser LIMIT 1;
    IF referrer_id IS NOT NULL THEN
      SELECT mext.identity_tag INTO referrer_type FROM member_user_ext mext WHERE mext.id = referrer_id;
      IF referrer_type = 'SERVICE_PROVIDER' THEN
        INSERT IGNORE INTO shop_order_alloc_detail (id, tenant_id, order_id, product_id, beneficiary_user_id, role_code, alloc_amount, settle_status, remark, delete_flag, create_time, create_user)
        VALUES (CONCAT('CC', DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'), FLOOR(RAND()*99999)), '-1', oid, '2065840100000000001', referrer_id, 'DIRECT_REFERRER', 4.00, 'SETTLED', '首购服务商推荐', 'NOT_DELETE', NOW(), '1543837863788879871');
      ELSEIF referrer_type = 'ALLIANCE_LEADER' THEN
        INSERT IGNORE INTO shop_order_alloc_detail (id, tenant_id, order_id, product_id, beneficiary_user_id, role_code, alloc_amount, settle_status, remark, delete_flag, create_time, create_user)
        VALUES (CONCAT('CC', DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'), FLOOR(RAND()*99999)), '-1', oid, '2065840100000000001', referrer_id, 'DIRECT_ALLIANCE', 3.00, 'SETTLED', '首购盟主推荐', 'NOT_DELETE', NOW(), '1543837863788879871');
        SELECT bound_service_provider_id INTO parent_svc FROM member_user_ext WHERE id = referrer_id;
        IF parent_svc IS NOT NULL THEN
          INSERT IGNORE INTO shop_order_alloc_detail (id, tenant_id, order_id, product_id, beneficiary_user_id, role_code, alloc_amount, settle_status, remark, delete_flag, create_time, create_user)
          VALUES (CONCAT('CC', DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'), FLOOR(RAND()*99999)), '-1', oid, '2065840100000000001', parent_svc, 'PARENT_SERVICE_PROVIDER', 1.00, 'SETTLED', '首购盟主上级服务商', 'NOT_DELETE', NOW(), '1543837863788879871');
        END IF;
      ELSEIF referrer_type = 'PROMOTER' THEN
        INSERT IGNORE INTO shop_order_alloc_detail (id, tenant_id, order_id, product_id, beneficiary_user_id, role_code, alloc_amount, settle_status, remark, delete_flag, create_time, create_user)
        VALUES (CONCAT('CC', DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'), FLOOR(RAND()*99999)), '-1', oid, '2065840100000000001', referrer_id, 'DIRECT_REFERRER', 3.00, 'SETTLED', '首购推广员推荐', 'NOT_DELETE', NOW(), '1543837863788879871');
        SELECT bound_service_provider_id INTO parent_svc FROM member_user_ext WHERE id = referrer_id;
        IF parent_svc IS NOT NULL THEN
          INSERT IGNORE INTO shop_order_alloc_detail (id, tenant_id, order_id, product_id, beneficiary_user_id, role_code, alloc_amount, settle_status, remark, delete_flag, create_time, create_user)
          VALUES (CONCAT('CC', DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'), FLOOR(RAND()*99999)), '-1', oid, '2065840100000000001', parent_svc, 'PARENT_SERVICE_PROVIDER', 1.00, 'SETTLED', '首购推广员上级服务商', 'NOT_DELETE', NOW(), '1543837863788879871');
        END IF;
      END IF;
    END IF;
  END LOOP;
  CLOSE cur;
END$$
DELIMITER ;

CALL alloc_first_purchase();
DROP PROCEDURE IF EXISTS alloc_first_purchase;
