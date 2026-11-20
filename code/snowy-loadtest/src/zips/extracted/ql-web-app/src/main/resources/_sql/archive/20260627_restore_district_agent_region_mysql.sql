-- 恢复 qlTestDistrictC 地域为广州天河（若被测试脚本误改为深圳宝安）
UPDATE member_user_ext
SET region_province = '广东省',
    region_city = '广州市',
    region_district = '天河区',
    commission_calc_enabled = 'Y'
WHERE id = '2067200100000000003'
  AND identity_tag = 'DISTRICT_AGENT';

UPDATE member_user_ext
SET region_province = '广东省',
    region_city = '广州市',
    commission_calc_enabled = 'Y'
WHERE id = '2067200100000000002'
  AND identity_tag = 'CITY_AGENT';
