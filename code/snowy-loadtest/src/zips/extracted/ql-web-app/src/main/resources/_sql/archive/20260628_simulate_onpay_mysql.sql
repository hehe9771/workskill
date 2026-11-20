-- ============================================================
-- 精确模拟 onPaySuccess 流程
-- 对应: OrderBusinessFlowServiceImpl.onPaySuccess()
-- ============================================================

DROP PROCEDURE IF EXISTS sim_onpay;
DELIMITER $$
CREATE PROCEDURE sim_onpay(IN p_order_id VARCHAR(20))
BEGIN
  DECLARE v_user_id VARCHAR(20);
  DECLARE v_order_no VARCHAR(64);
  DECLARE v_pay_amount DECIMAL(12,2);
  DECLARE v_product_id VARCHAR(20);
  DECLARE v_quantity INT;
  DECLARE v_province VARCHAR(64);
  DECLARE v_city VARCHAR(64);
  DECLARE v_district VARCHAR(64);
  DECLARE v_product_type VARCHAR(32);
  DECLARE v_first_purchase INT DEFAULT 0;
  DECLARE v_order_type VARCHAR(16);
  DECLARE v_unit_price DECIMAL(12,2);
  DECLARE v_sign_times INT DEFAULT 0;
  DECLARE v_balance_ratio INT DEFAULT 93;
  DECLARE v_voucher_ratio INT DEFAULT 7;
  DECLARE v_alloc_id VARCHAR(20);
  DECLARE v_agent_id VARCHAR(20);

  -- 获取订单信息
  SELECT o.user_id, o.order_no, o.pay_amount, a.province, a.city, a.district
    INTO v_user_id, v_order_no, v_pay_amount, v_province, v_city, v_district
    FROM shop_order o JOIN shop_order_address a ON a.order_id=o.id
    WHERE o.id=p_order_id;

  -- 获取商品信息
  SELECT op.product_id, op.quantity, sp.product_type
    INTO v_product_id, v_quantity, v_product_type
    FROM shop_order_product op JOIN shop_product sp ON sp.id=op.product_id
    WHERE op.order_id=p_order_id LIMIT 1;

  -- 判断首购/复购
  SELECT COUNT(*) INTO v_first_purchase FROM shop_user_product_first
    WHERE user_id=v_user_id AND product_id=v_product_id;
  IF v_first_purchase=0 THEN
    SET v_order_type='FIRST';
  ELSE
    SET v_order_type='REPURCHASE';
  END IF;

  -- ====== 分配佣金 ======

  -- 1. 省代理 1%
  SELECT br.user_id INTO v_agent_id FROM biz_role br
    WHERE br.type_id='2067200100000000004' AND br.level_id='2067200200000000005'
    AND br.province=v_province AND br.status='active' LIMIT 1;
  IF v_agent_id IS NOT NULL THEN
    SET v_alloc_id=CONCAT('PA',DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'),FLOOR(RAND()*9999));
    INSERT IGNORE INTO shop_order_alloc_detail(id,tenant_id,order_id,product_id,beneficiary_user_id,role_code,alloc_amount,settle_status,remark,delete_flag,create_time)
    VALUES(v_alloc_id,'-1',p_order_id,v_product_id,v_agent_id,'PROVINCE_AGENT',ROUND(v_pay_amount*0.01,2),'SETTLED',CONCAT(v_order_type,'省代理'),'NOT_DELETE',NOW());
  END IF;

  -- 2. 市代理 1%
  IF v_city IS NOT NULL AND v_city!='' THEN
    SELECT br.user_id INTO v_agent_id FROM biz_role br
      WHERE br.type_id='2067200100000000004' AND br.level_id='2067200200000000006'
      AND br.province=v_province AND br.city=v_city AND br.status='active' LIMIT 1;
    IF v_agent_id IS NOT NULL THEN
      SET v_alloc_id=CONCAT('PA',DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'),FLOOR(RAND()*9999));
      INSERT IGNORE INTO shop_order_alloc_detail(id,tenant_id,order_id,product_id,beneficiary_user_id,role_code,alloc_amount,settle_status,remark,delete_flag,create_time)
      VALUES(v_alloc_id,'-1',p_order_id,v_product_id,v_agent_id,'CITY_AGENT',ROUND(v_pay_amount*0.01,2),'SETTLED',CONCAT(v_order_type,'市代理'),'NOT_DELETE',NOW());
    END IF;
  END IF;

  -- 3. 区代理 1%
  IF v_district IS NOT NULL AND v_district!='' THEN
    SELECT br.user_id INTO v_agent_id FROM biz_role br
      WHERE br.type_id='2067200100000000004' AND br.level_id='2067200200000000007'
      AND br.province=v_province AND br.city=v_city AND br.district=v_district AND br.status='active' LIMIT 1;
    IF v_agent_id IS NOT NULL THEN
      SET v_alloc_id=CONCAT('PA',DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'),FLOOR(RAND()*9999));
      INSERT IGNORE INTO shop_order_alloc_detail(id,tenant_id,order_id,product_id,beneficiary_user_id,role_code,alloc_amount,settle_status,remark,delete_flag,create_time)
      VALUES(v_alloc_id,'-1',p_order_id,v_product_id,v_agent_id,'DISTRICT_AGENT',ROUND(v_pay_amount*0.01,2),'SETTLED',CONCAT(v_order_type,'区代理'),'NOT_DELETE',NOW());
    END IF;
  END IF;

  -- 4. 水产品固定费用：仓储+配送+招商
  IF v_product_type='WATER' THEN
    -- 仓储中心 ¥2
    SELECT br.user_id INTO v_agent_id FROM biz_role br
      WHERE br.type_id='2067200100000000007' AND br.level_id='2067200200000000011'
      AND br.province=v_province AND br.status='active' LIMIT 1;
    IF v_agent_id IS NOT NULL THEN
      SET v_alloc_id=CONCAT('PA',DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'),FLOOR(RAND()*9999));
      INSERT IGNORE INTO shop_order_alloc_detail(id,tenant_id,order_id,product_id,beneficiary_user_id,role_code,alloc_amount,settle_status,remark,delete_flag,create_time)
      VALUES(v_alloc_id,'-1',p_order_id,v_product_id,v_agent_id,'WAREHOUSE',2.00,'SETTLED',CONCAT(v_order_type,'仓储'),'NOT_DELETE',NOW());
    END IF;

    -- 配送站 ¥8
    SELECT br.user_id INTO v_agent_id FROM biz_role br
      WHERE br.type_id='2067200100000000007' AND br.level_id='2067200200000000012'
      AND br.status='active' LIMIT 1;
    IF v_agent_id IS NOT NULL THEN
      SET v_alloc_id=CONCAT('PA',DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'),FLOOR(RAND()*9999));
      INSERT IGNORE INTO shop_order_alloc_detail(id,tenant_id,order_id,product_id,beneficiary_user_id,role_code,alloc_amount,settle_status,remark,delete_flag,create_time)
      VALUES(v_alloc_id,'-1',p_order_id,v_product_id,v_agent_id,'DELIVERY_STATION',8.00,'SETTLED',CONCAT(v_order_type,'配送'),'NOT_DELETE',NOW());
    END IF;

    -- 招商中心 ¥0.20/¥1.00(条件)
    SELECT br.user_id INTO v_agent_id FROM biz_role br
      WHERE br.type_id='2067200100000000005' AND br.level_id='2067200200000000008'
      AND br.status='active' LIMIT 1;
    IF v_agent_id IS NOT NULL THEN
      SET v_alloc_id=CONCAT('PA',DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'),FLOOR(RAND()*9999));
      INSERT IGNORE INTO shop_order_alloc_detail(id,tenant_id,order_id,product_id,beneficiary_user_id,role_code,alloc_amount,settle_status,remark,delete_flag,create_time)
      VALUES(v_alloc_id,'-1',p_order_id,v_product_id,v_agent_id,'INVESTMENT_CENTER',ROUND(v_pay_amount*0.01,2),'PENDING',CONCAT(v_order_type,'招商-条件未达'),'NOT_DELETE',NOW());
    END IF;
  END IF;

  -- 5. 首购推荐人佣金
  IF v_order_type='FIRST' THEN
    BEGIN
      DECLARE v_ref_id VARCHAR(20);
      DECLARE v_ref_tag VARCHAR(32);
      DECLARE v_svc_id VARCHAR(20);

      SELECT ag.parent_user_id INTO v_ref_id FROM agent_user ag WHERE ag.user_id=v_user_id LIMIT 1;
      IF v_ref_id IS NOT NULL THEN
        SELECT mext.identity_tag INTO v_ref_tag FROM member_user_ext mext WHERE mext.id=v_ref_id;

        IF v_ref_tag='SERVICE_PROVIDER' THEN
          SET v_alloc_id=CONCAT('PA',DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'),FLOOR(RAND()*9999));
          INSERT IGNORE INTO shop_order_alloc_detail(id,tenant_id,order_id,product_id,beneficiary_user_id,role_code,alloc_amount,settle_status,remark,delete_flag,create_time)
          VALUES(v_alloc_id,'-1',p_order_id,v_product_id,v_ref_id,'DIRECT_REFERRER',4.00,'SETTLED','FIRST服务商推荐','NOT_DELETE',NOW());
        ELSEIF v_ref_tag='ALLIANCE_LEADER' THEN
          SET v_alloc_id=CONCAT('PA',DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'),FLOOR(RAND()*9999));
          INSERT IGNORE INTO shop_order_alloc_detail(id,tenant_id,order_id,product_id,beneficiary_user_id,role_code,alloc_amount,settle_status,remark,delete_flag,create_time)
          VALUES(v_alloc_id,'-1',p_order_id,v_product_id,v_ref_id,'DIRECT_ALLIANCE',3.00,'SETTLED','FIRST盟主推荐','NOT_DELETE',NOW());
          SELECT bound_service_provider_id INTO v_svc_id FROM member_user_ext WHERE id=v_ref_id;
          IF v_svc_id IS NOT NULL THEN
            SET v_alloc_id=CONCAT('PA',DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'),FLOOR(RAND()*9999));
            INSERT IGNORE INTO shop_order_alloc_detail(id,tenant_id,order_id,product_id,beneficiary_user_id,role_code,alloc_amount,settle_status,remark,delete_flag,create_time)
            VALUES(v_alloc_id,'-1',p_order_id,v_product_id,v_svc_id,'PARENT_SERVICE_PROVIDER',1.00,'SETTLED','FIRST上级服务商','NOT_DELETE',NOW());
          END IF;
        ELSEIF v_ref_tag='PROMOTER' THEN
          SET v_alloc_id=CONCAT('PA',DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'),FLOOR(RAND()*9999));
          INSERT IGNORE INTO shop_order_alloc_detail(id,tenant_id,order_id,product_id,beneficiary_user_id,role_code,alloc_amount,settle_status,remark,delete_flag,create_time)
          VALUES(v_alloc_id,'-1',p_order_id,v_product_id,v_ref_id,'DIRECT_REFERRER',3.00,'SETTLED','FIRST推广员推荐','NOT_DELETE',NOW());
          SELECT bound_service_provider_id INTO v_svc_id FROM member_user_ext WHERE id=v_ref_id;
          IF v_svc_id IS NOT NULL THEN
            SET v_alloc_id=CONCAT('PA',DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'),FLOOR(RAND()*9999));
            INSERT IGNORE INTO shop_order_alloc_detail(id,tenant_id,order_id,product_id,beneficiary_user_id,role_code,alloc_amount,settle_status,remark,delete_flag,create_time)
            VALUES(v_alloc_id,'-1',p_order_id,v_product_id,v_svc_id,'PARENT_SERVICE_PROVIDER',1.00,'SETTLED','FIRST上级服务商','NOT_DELETE',NOW());
          END IF;
        END IF;
      END IF;
    END;
  END IF;

  -- 6. 首购记录 + 红包签到
  IF v_order_type='FIRST' AND v_product_type='WATER' THEN
    SELECT sign_times, balance_ratio, voucher_ratio
      INTO v_sign_times, v_balance_ratio, v_voucher_ratio
      FROM shop_product WHERE id=v_product_id;

    IF v_sign_times>0 THEN
      INSERT IGNORE INTO member_first_order_sign(id,tenant_id,user_id,order_id,product_id,total_sign_times,signed_times,total_balance_amount,granted_balance,total_voucher_amount,granted_voucher,status,delete_flag,create_time)
      VALUES(CONCAT('FS',DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'),FLOOR(RAND()*9999)),'-1',v_user_id,p_order_id,v_product_id,
        v_sign_times,0,ROUND(v_pay_amount*v_balance_ratio/100,2),0,ROUND(v_pay_amount*v_voucher_ratio/100,2),0,'ACTIVE','NOT_DELETE',NOW());
    END IF;
    INSERT IGNORE INTO shop_user_product_first(id,tenant_id,user_id,product_id,order_id,delete_flag,create_time)
    VALUES(CONCAT('FP',DATE_FORMAT(NOW(),'%Y%m%d%H%i%s'),FLOOR(RAND()*9999)),'-1',v_user_id,v_product_id,p_order_id,'NOT_DELETE',NOW());
  END IF;

END$$
DELIMITER ;
