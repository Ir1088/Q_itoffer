-- dialect: MySQL
-- Q-ITOffer test job seed data.
-- Encoding: UTF-8 / utf8mb4.
-- Idempotent: re-running this script will not duplicate rows.
-- Test jobs use natural descriptions and exact-name idempotency.
-- Depends on: database/20260728_seed_test_companies.sql

START TRANSACTION;

INSERT INTO tb_job (
    COMPANY_ID, JOB_NAME, JOB_HIRINGNUM, JOB_SALARY, JOB_AREA, JOB_DESC,
    JOB_ENDTIME, JOB_STATE, CREATE_USER_ID, CREATE_TIME, UPDATE_TIME
)
SELECT c.COMPANY_ID, seed.JOB_NAME, seed.JOB_HIRINGNUM, seed.JOB_SALARY, seed.JOB_AREA,
       seed.JOB_DESC, seed.JOB_ENDTIME, 0, NULL, NOW(), NULL
FROM (
    SELECT '锦城云聘科技有限公司' COMPANY_NAME, 'Java开发工程师' JOB_NAME, 6 JOB_HIRINGNUM, '12k-18k/月' JOB_SALARY, '成都' JOB_AREA,
           '负责招聘平台后端接口、权限模块和简历检索服务开发。' JOB_DESC, DATE_ADD(NOW(), INTERVAL 90 DAY) JOB_ENDTIME UNION ALL
    SELECT '锦城云聘科技有限公司', '产品经理', 3, '13k-20k/月', '成都',
           '负责招聘产品需求调研、原型设计和版本规划。', DATE_ADD(NOW(), INTERVAL 91 DAY) UNION ALL
    SELECT '南山云原生科技有限公司', '前端开发工程师', 5, '14k-22k/月', '深圳',
           '负责企业控制台、组件库和可视化页面开发。', DATE_ADD(NOW(), INTERVAL 92 DAY) UNION ALL
    SELECT '南山云原生科技有限公司', 'AI工程师', 4, '20k-32k/月', '深圳',
           '负责大模型应用接入、知识库检索和效果评估。', DATE_ADD(NOW(), INTERVAL 93 DAY) UNION ALL
    SELECT '青芒交互设计有限公司', '平面设计', 3, '8k-13k/月', '杭州',
           '负责品牌视觉、活动海报和运营素材设计。', DATE_ADD(NOW(), INTERVAL 94 DAY) UNION ALL
    SELECT '青芒交互设计有限公司', '设计师助理', 2, '6k-9k/月', '杭州',
           '协助完成界面规范、图标整理和设计交付。', DATE_ADD(NOW(), INTERVAL 95 DAY) UNION ALL
    SELECT '海派视觉科技有限公司', '美工', 4, '7k-11k/月', '上海',
           '负责电商页面、专题图和视觉素材制作。', DATE_ADD(NOW(), INTERVAL 96 DAY) UNION ALL
    SELECT '海派视觉科技有限公司', '活动策划执行', 3, '9k-14k/月', '上海',
           '负责展陈活动策划、供应商沟通和现场执行。', DATE_ADD(NOW(), INTERVAL 97 DAY) UNION ALL
    SELECT '秦淮文创数字有限公司', '带货主播', 5, '8k-15k/月', '南京',
           '负责直播讲解、用户互动和销售转化。', DATE_ADD(NOW(), INTERVAL 98 DAY) UNION ALL
    SELECT '秦淮文创数字有限公司', '市场营销策划', 3, '10k-16k/月', '南京',
           '负责品牌活动、内容选题和投放复盘。', DATE_ADD(NOW(), INTERVAL 99 DAY) UNION ALL
    SELECT '珠江新媒科技有限公司', '娱乐主播', 6, '7k-13k/月', '广州',
           '负责直播内容表达、粉丝维护和活动配合。', DATE_ADD(NOW(), INTERVAL 100 DAY) UNION ALL
    SELECT '珠江新媒科技有限公司', '运营专员', 4, '8k-12k/月', '广州',
           '负责内容排期、数据统计和账号运营。', DATE_ADD(NOW(), INTERVAL 101 DAY) UNION ALL
    SELECT '华西云康医疗科技有限公司', '护士', 8, '7k-12k/月', '成都',
           '负责健康随访、用户建档和护理服务支持。', DATE_ADD(NOW(), INTERVAL 102 DAY) UNION ALL
    SELECT '华西云康医疗科技有限公司', '导医', 5, '5k-8k/月', '成都',
           '负责患者咨询、流程引导和院内服务协调。', DATE_ADD(NOW(), INTERVAL 103 DAY) UNION ALL
    SELECT '同仁智诊信息有限公司', '护士长', 2, '10k-16k/月', '北京',
           '负责护理团队管理、服务质量和排班协调。', DATE_ADD(NOW(), INTERVAL 104 DAY) UNION ALL
    SELECT '同仁智诊信息有限公司', '数据分析师', 3, '14k-22k/月', '北京',
           '负责医疗数据指标、质量分析和报表建设。', DATE_ADD(NOW(), INTERVAL 105 DAY) UNION ALL
    SELECT '滨江新材科技有限公司', '光伏系统工程师', 3, '13k-20k/月', '杭州',
           '负责材料实验系统、光伏方案和技术文档。', DATE_ADD(NOW(), INTERVAL 106 DAY) UNION ALL
    SELECT '滨江新材科技有限公司', '水利工程师', 2, '11k-18k/月', '杭州',
           '负责工程数据整理、方案评审和项目支持。', DATE_ADD(NOW(), INTERVAL 107 DAY) UNION ALL
    SELECT '松江化研智能有限公司', '风电/光伏运维工程师', 4, '10k-16k/月', '上海',
           '负责能源设备巡检、故障记录和运维报告。', DATE_ADD(NOW(), INTERVAL 108 DAY) UNION ALL
    SELECT '松江化研智能有限公司', '实验室助理', 3, '6k-9k/月', '上海',
           '负责样品登记、实验记录和仪器维护。', DATE_ADD(NOW(), INTERVAL 109 DAY) UNION ALL
    SELECT '番禺智教科技有限公司', '英语教师', 5, '8k-13k/月', '广州',
           '负责英语课程授课、教案准备和学员反馈。', DATE_ADD(NOW(), INTERVAL 110 DAY) UNION ALL
    SELECT '番禺智教科技有限公司', '教务管理', 3, '6k-10k/月', '广州',
           '负责排课、学员服务和教学数据维护。', DATE_ADD(NOW(), INTERVAL 111 DAY) UNION ALL
    SELECT '东湖研学软件有限公司', '理科教师', 4, '7k-12k/月', '武汉',
           '负责理科课程设计、课堂授课和学习跟进。', DATE_ADD(NOW(), INTERVAL 112 DAY) UNION ALL
    SELECT '东湖研学软件有限公司', '家教', 6, '5k-9k/月', '武汉',
           '负责一对一辅导、作业答疑和家长沟通。', DATE_ADD(NOW(), INTERVAL 113 DAY) UNION ALL
    SELECT '两江智维信息有限公司', '客服专员', 10, '5k-8k/月', '重庆',
           '负责客户咨询、工单处理和服务回访。', DATE_ADD(NOW(), INTERVAL 114 DAY) UNION ALL
    SELECT '两江智维信息有限公司', '客服主管', 2, '8k-12k/月', '重庆',
           '负责客服团队排班、质检和服务流程优化。', DATE_ADD(NOW(), INTERVAL 115 DAY) UNION ALL
    SELECT '蓉城到家服务有限公司', '店员/营业员', 8, '4k-7k/月', '成都',
           '负责门店接待、商品整理和会员服务。', DATE_ADD(NOW(), INTERVAL 116 DAY) UNION ALL
    SELECT '蓉城到家服务有限公司', '物流专员', 4, '6k-9k/月', '成都',
           '负责订单跟进、配送协调和异常处理。', DATE_ADD(NOW(), INTERVAL 117 DAY) UNION ALL
    SELECT '蜀都数科信息有限公司', '会计', 3, '7k-11k/月', '成都',
           '负责账务处理、费用审核和财务报表整理。', DATE_ADD(NOW(), INTERVAL 118 DAY) UNION ALL
    SELECT '蜀都数科信息有限公司', '成本会计', 2, '9k-14k/月', '成都',
           '负责成本核算、预算分析和经营数据支持。', DATE_ADD(NOW(), INTERVAL 119 DAY) UNION ALL
    SELECT '前海风控数据有限公司', '信贷专员', 5, '8k-15k/月', '深圳',
           '负责客户资料审核、风险识别和授信跟进。', DATE_ADD(NOW(), INTERVAL 120 DAY) UNION ALL
    SELECT '前海风控数据有限公司', '银行大堂经理', 3, '7k-12k/月', '深圳',
           '负责客户引导、业务咨询和厅堂服务管理。', DATE_ADD(NOW(), INTERVAL 121 DAY) UNION ALL
    SELECT '姑苏精工系统有限公司', '嵌入式软件工程师', 4, '14k-22k/月', '苏州',
           '负责设备通信、固件调试和产线系统接入。', DATE_ADD(NOW(), INTERVAL 122 DAY) UNION ALL
    SELECT '姑苏精工系统有限公司', '采购工程师', 3, '9k-14k/月', '苏州',
           '负责供应商管理、物料询价和采购交付跟进。', DATE_ADD(NOW(), INTERVAL 123 DAY) UNION ALL
    SELECT '岭南智造装备有限公司', '普工/操作工', 12, '5k-8k/月', '深圳',
           '负责产线操作、设备点检和质量记录。', DATE_ADD(NOW(), INTERVAL 124 DAY) UNION ALL
    SELECT '岭南智造装备有限公司', '硬件工程师', 4, '15k-24k/月', '深圳',
           '负责硬件方案设计、样机调试和测试验证。', DATE_ADD(NOW(), INTERVAL 125 DAY) UNION ALL
    SELECT '蜀山软研信息有限公司', '销售专员', 6, '6k-12k/月', '南京',
           '负责客户开发、方案介绍和商机跟进。', DATE_ADD(NOW(), INTERVAL 126 DAY) UNION ALL
    SELECT '蜀山软研信息有限公司', '人力资源专员/助理', 3, '6k-9k/月', '南京',
           '负责招聘协助、入离职流程和员工档案管理。', DATE_ADD(NOW(), INTERVAL 127 DAY) UNION ALL
    SELECT '星城综合服务有限公司', '项目经理/主管', 3, '12k-18k/月', '长沙',
           '负责项目计划、进度协调和交付验收。', DATE_ADD(NOW(), INTERVAL 128 DAY) UNION ALL
    SELECT '星城综合服务有限公司', '总助/CEO助理/董事长助理', 1, '10k-16k/月', '长沙',
           '负责会议安排、经营材料整理和跨部门协调。', DATE_ADD(NOW(), INTERVAL 129 DAY)
) AS seed
JOIN tb_company c ON c.COMPANY_NAME = seed.COMPANY_NAME
WHERE NOT EXISTS (
    SELECT 1
    FROM tb_job j
    WHERE j.COMPANY_ID = c.COMPANY_ID
      AND j.JOB_NAME = seed.JOB_NAME
);

COMMIT;

-- Verification:
-- SELECT c.COMPANY_INDUSTRY, COUNT(*) AS job_count
-- FROM tb_job j
-- JOIN tb_company c ON c.COMPANY_ID = j.COMPANY_ID
-- WHERE c.COMPANY_NAME IN ('锦城云聘科技有限公司','南山云原生科技有限公司','青芒交互设计有限公司','海派视觉科技有限公司','秦淮文创数字有限公司','珠江新媒科技有限公司','华西云康医疗科技有限公司','同仁智诊信息有限公司','滨江新材科技有限公司','松江化研智能有限公司','番禺智教科技有限公司','东湖研学软件有限公司','两江智维信息有限公司','蓉城到家服务有限公司','蜀都数科信息有限公司','前海风控数据有限公司','姑苏精工系统有限公司','岭南智造装备有限公司','蜀山软研信息有限公司','星城综合服务有限公司')
-- GROUP BY c.COMPANY_INDUSTRY;

-- Rollback:
-- DELETE j
-- FROM tb_job j
-- JOIN tb_company c ON c.COMPANY_ID = j.COMPANY_ID
-- WHERE c.COMPANY_NAME IN ('锦城云聘科技有限公司','南山云原生科技有限公司','青芒交互设计有限公司','海派视觉科技有限公司','秦淮文创数字有限公司','珠江新媒科技有限公司','华西云康医疗科技有限公司','同仁智诊信息有限公司','滨江新材科技有限公司','松江化研智能有限公司','番禺智教科技有限公司','东湖研学软件有限公司','两江智维信息有限公司','蓉城到家服务有限公司','蜀都数科信息有限公司','前海风控数据有限公司','姑苏精工系统有限公司','岭南智造装备有限公司','蜀山软研信息有限公司','星城综合服务有限公司');
