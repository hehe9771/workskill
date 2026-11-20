-- 回填：active 招商业务角色 → member_user_ext 身份（与 BizRoleMemberExtSyncService 优先级一致）
-- 2026-07-17

UPDATE member_user_ext e
INNER JOIN (
    SELECT r.user_id,
           r.beneficiary_code,
           r.province,
           r.city,
           r.district,
           ROW_NUMBER() OVER (
               PARTITION BY r.user_id
               ORDER BY CASE r.beneficiary_code
                   WHEN 'providerB' THEN 100
                   WHEN 'deliveryWarehouse' THEN 90
                   WHEN 'providerA' THEN 85
                   WHEN 'custom_stationmaster' THEN 85
                   WHEN 'deliveryStation' THEN 80
                   WHEN 'agentProvince' THEN 70
                   WHEN 'branch' THEN 70
                   WHEN 'agentCity' THEN 60
                   WHEN 'citycompany' THEN 60
                   WHEN 'agentDistrict' THEN 50
                   WHEN 'investment' THEN 45
                   WHEN 'custom_waterfactory' THEN 40
                   WHEN 'curtom_carrier' THEN 35
                   WHEN 'shareholder' THEN 30
                   WHEN 'cofounder' THEN 25
                   ELSE 0 END DESC,
                   r.create_time DESC,
                   r.id DESC
           ) AS rn
    FROM biz_role r
    WHERE r.status = 'active'
      AND (r.delete_flag = 'NOT_DELETE' OR r.delete_flag IS NULL)
      AND r.user_id IS NOT NULL
      AND r.beneficiary_code IS NOT NULL
      AND r.beneficiary_code <> ''
) t ON e.id = t.user_id AND t.rn = 1
SET e.special_identity = t.beneficiary_code,
    e.identity_tag = CASE t.beneficiary_code
        WHEN 'providerA' THEN 'PROMOTER'
        WHEN 'custom_stationmaster' THEN 'ALLIANCE_LEADER'
        WHEN 'providerB' THEN 'SERVICE_PROVIDER'
        WHEN 'deliveryWarehouse' THEN 'WAREHOUSE_CENTER'
        WHEN 'custom_waterfactory' THEN 'WAREHOUSE_CENTER'
        WHEN 'deliveryStation' THEN 'DELIVERY_STATION'
        WHEN 'curtom_carrier' THEN 'DELIVERY_STATION'
        WHEN 'agentDistrict' THEN 'DISTRICT_AGENT'
        WHEN 'agentCity' THEN 'CITY_AGENT'
        WHEN 'citycompany' THEN 'CITY_AGENT'
        WHEN 'agentProvince' THEN 'PROVINCE_AGENT'
        WHEN 'branch' THEN 'PROVINCE_AGENT'
        WHEN 'shareholder' THEN 'SHAREHOLDER'
        WHEN 'cofounder' THEN 'CO_FOUNDER'
        WHEN 'investment' THEN 'INVESTMENT_CENTER'
        ELSE e.identity_tag
    END,
    e.region_province = COALESCE(NULLIF(t.province, ''), e.region_province),
    e.region_city = CASE
        WHEN t.beneficiary_code IN ('agentProvince', 'branch') THEN NULL
        ELSE COALESCE(NULLIF(t.city, ''), e.region_city)
    END,
    e.region_district = CASE
        WHEN t.beneficiary_code IN ('agentProvince', 'branch', 'agentCity', 'citycompany') THEN NULL
        ELSE COALESCE(NULLIF(t.district, ''), e.region_district)
    END,
    e.commission_calc_enabled = COALESCE(e.commission_calc_enabled, 'Y'),
    e.update_time = NOW();
