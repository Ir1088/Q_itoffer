-- dialect: MySQL
-- Q-ITOffer test company seed data.
-- Encoding: UTF-8 / utf8mb4.
-- Idempotent: re-running this script will not duplicate rows.
-- Test companies use natural names and exact-name idempotency.
-- Frontend industry values:
-- IT与互联网、艺术与设计、文化传媒、医疗健康、化学与材料、教育培训、生活服务、金融服务、智能制造、其他行业

START TRANSACTION;

INSERT INTO tb_company (
    COMPANY_NAME, COMPANY_AREA, COMPANY_SIZE, COMPANY_TYPE, COMPANY_INDUSTRY,
    COMPANY_BRIEF, COMPANY_STATE, COMPANY_SORT, COMPANY_VIEWNUM, COMPANY_PIC,
    CREATE_USER_ID, AUDIT_STATE, AUDIT_REASON, CREATE_TIME, UPDATE_TIME
)
SELECT seed.COMPANY_NAME, seed.COMPANY_AREA, seed.COMPANY_SIZE, seed.COMPANY_TYPE, seed.COMPANY_INDUSTRY,
       seed.COMPANY_BRIEF, seed.COMPANY_STATE, seed.COMPANY_SORT, seed.COMPANY_VIEWNUM, seed.COMPANY_PIC,
       seed.CREATE_USER_ID, seed.AUDIT_STATE, seed.AUDIT_REASON, seed.CREATE_TIME, seed.UPDATE_TIME
FROM (
    SELECT '锦城云聘科技有限公司' COMPANY_NAME, '成都' COMPANY_AREA, '100-499人' COMPANY_SIZE, '民营' COMPANY_TYPE, 'IT与互联网' COMPANY_INDUSTRY,
           '面向招聘、人才画像和企业协同场景的测试企业。' COMPANY_BRIEF, 1 COMPANY_STATE, 981 COMPANY_SORT, '1980' COMPANY_VIEWNUM, NULL COMPANY_PIC,
           NULL CREATE_USER_ID, 1 AUDIT_STATE, NULL AUDIT_REASON, NOW() CREATE_TIME, NULL UPDATE_TIME UNION ALL
    SELECT '南山云原生科技有限公司', '深圳', '100-499人', '民营', 'IT与互联网',
           '专注微服务、容器平台和 DevOps 工具链。', 1, 982, '1920', NULL, NULL, 1, NULL, NOW(), NULL UNION ALL
    SELECT '青芒交互设计有限公司', '杭州', '20-49人', '民营', '艺术与设计',
           '提供产品视觉、交互体验和品牌设计服务。', 1, 983, '1880', NULL, NULL, 1, NULL, NOW(), NULL UNION ALL
    SELECT '海派视觉科技有限公司', '上海', '50-99人', '民营', '艺术与设计',
           '面向数字展陈、界面设计和创意内容制作。', 1, 984, '1840', NULL, NULL, 1, NULL, NOW(), NULL UNION ALL
    SELECT '秦淮文创数字有限公司', '南京', '50-99人', '民营', '文化传媒',
           '建设内容管理、素材投放和品牌活动数字平台。', 1, 985, '1800', NULL, NULL, 1, NULL, NOW(), NULL UNION ALL
    SELECT '珠江新媒科技有限公司', '广州', '100-499人', '民营', '文化传媒',
           '覆盖短视频运营、内容分发和广告数据分析。', 1, 986, '1760', NULL, NULL, 1, NULL, NOW(), NULL UNION ALL
    SELECT '华西云康医疗科技有限公司', '成都', '100-499人', '民营', '医疗健康',
           '提供互联网医院、随访管理和健康档案系统。', 1, 987, '1720', NULL, NULL, 1, NULL, NOW(), NULL UNION ALL
    SELECT '同仁智诊信息有限公司', '北京', '50-99人', '民营', '医疗健康',
           '面向诊疗辅助、医学数据治理和院内协同场景。', 1, 988, '1680', NULL, NULL, 1, NULL, NOW(), NULL UNION ALL
    SELECT '滨江新材科技有限公司', '杭州', '100-499人', '民营', '化学与材料',
           '聚焦高分子材料、实验数据管理和质量追溯。', 1, 989, '1640', NULL, NULL, 1, NULL, NOW(), NULL UNION ALL
    SELECT '松江化研智能有限公司', '上海', '50-99人', '民营', '化学与材料',
           '服务化工研发、配方管理和生产安全数字化。', 1, 990, '1600', NULL, NULL, 1, NULL, NOW(), NULL UNION ALL
    SELECT '番禺智教科技有限公司', '广州', '50-99人', '民营', '教育培训',
           '提供在线课程、教务排课和学习数据分析平台。', 1, 991, '1560', NULL, NULL, 1, NULL, NOW(), NULL UNION ALL
    SELECT '东湖研学软件有限公司', '武汉', '20-49人', '民营', '教育培训',
           '提供实验教学、实训管理和学生成长档案系统。', 1, 992, '1520', NULL, NULL, 1, NULL, NOW(), NULL UNION ALL
    SELECT '两江智维信息有限公司', '重庆', '50-99人', '民营', '生活服务',
           '提供客服中心、工单调度和本地生活服务系统。', 1, 993, '1480', NULL, NULL, 1, NULL, NOW(), NULL UNION ALL
    SELECT '蓉城到家服务有限公司', '成都', '100-499人', '民营', '生活服务',
           '覆盖到家服务、会员运营和服务质量管理。', 1, 994, '1440', NULL, NULL, 1, NULL, NOW(), NULL UNION ALL
    SELECT '蜀都数科信息有限公司', '成都', '20-49人', '民营', '金融服务',
           '聚焦财务分析、预算管理和企业经营报表。', 1, 995, '1400', NULL, NULL, 1, NULL, NOW(), NULL UNION ALL
    SELECT '前海风控数据有限公司', '深圳', '50-99人', '民营', '金融服务',
           '建设风控模型、交易监控和合规报表系统。', 1, 996, '1360', NULL, NULL, 1, NULL, NOW(), NULL UNION ALL
    SELECT '姑苏精工系统有限公司', '苏州', '100-499人', '民营', '智能制造',
           '服务制造企业 MES、设备联网和质量追溯场景。', 1, 997, '1320', NULL, NULL, 1, NULL, NOW(), NULL UNION ALL
    SELECT '岭南智造装备有限公司', '深圳', '500-999人', '股份制企业', '智能制造',
           '提供智能硬件、嵌入式软件与产线测试平台。', 1, 998, '1280', NULL, NULL, 1, NULL, NOW(), NULL UNION ALL
    SELECT '蜀山软研信息有限公司', '南京', '50-99人', '民营', '其他行业',
           '面向园区、协会和中小组织的信息管理系统公司。', 1, 999, '1240', NULL, NULL, 1, NULL, NOW(), NULL UNION ALL
    SELECT '星城综合服务有限公司', '长沙', '100-499人', '民营', '其他行业',
           '提供综合管理、流程协同和数据统计平台。', 1, 1000, '1200', NULL, NULL, 1, NULL, NOW(), NULL
) AS seed
WHERE NOT EXISTS (
    SELECT 1
    FROM tb_company c
    WHERE c.COMPANY_NAME = seed.COMPANY_NAME
);

COMMIT;

-- Verification:
-- SELECT COMPANY_INDUSTRY, COUNT(*) FROM tb_company
-- WHERE COMPANY_NAME IN ('锦城云聘科技有限公司','南山云原生科技有限公司','青芒交互设计有限公司','海派视觉科技有限公司','秦淮文创数字有限公司','珠江新媒科技有限公司','华西云康医疗科技有限公司','同仁智诊信息有限公司','滨江新材科技有限公司','松江化研智能有限公司','番禺智教科技有限公司','东湖研学软件有限公司','两江智维信息有限公司','蓉城到家服务有限公司','蜀都数科信息有限公司','前海风控数据有限公司','姑苏精工系统有限公司','岭南智造装备有限公司','蜀山软研信息有限公司','星城综合服务有限公司')
-- GROUP BY COMPANY_INDUSTRY;

-- Rollback:
-- DELETE FROM tb_company
-- WHERE COMPANY_NAME IN ('锦城云聘科技有限公司','南山云原生科技有限公司','青芒交互设计有限公司','海派视觉科技有限公司','秦淮文创数字有限公司','珠江新媒科技有限公司','华西云康医疗科技有限公司','同仁智诊信息有限公司','滨江新材科技有限公司','松江化研智能有限公司','番禺智教科技有限公司','东湖研学软件有限公司','两江智维信息有限公司','蓉城到家服务有限公司','蜀都数科信息有限公司','前海风控数据有限公司','姑苏精工系统有限公司','岭南智造装备有限公司','蜀山软研信息有限公司','星城综合服务有限公司');
