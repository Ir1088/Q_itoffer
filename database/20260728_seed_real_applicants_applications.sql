-- dialect: MySQL
-- Q-ITOffer realistic applicant, resume, application and recruitment pipeline seed data.
-- Encoding: UTF-8 / utf8mb4.
-- The personal names/emails are synthetic. They are built from common resume patterns and matched to existing real-company jobs.

SOURCE database/20260728_add_application_greeting_template.sql;
SOURCE database/20260728_add_job_filter_plan.sql;
SOURCE database/20260728_add_batch_application_task.sql;
SOURCE database/20260728_add_recruitment_pipeline.sql;

START TRANSACTION;
CREATE TEMPORARY TABLE seed_applicant_email (email VARCHAR(50) PRIMARY KEY) ENGINE=MEMORY;
INSERT INTO seed_applicant_email(email) VALUES ('lin.yutong@outlook.com'), ('chenhaoran@163.com'), ('zhangxinyi@qq.com'), ('wangzihan@foxmail.com'), ('liangshu@outlook.com'), ('gaoyuan@126.com'), ('hanyue@qq.com'), ('xumengyao@163.com'), ('songjiale@outlook.com'), ('tangyi@foxmail.com'), ('zhoumin@126.com'), ('mawenjing@qq.com'), ('yangfan@outlook.com'), ('luqing@163.com'), ('zhengke@foxmail.com'), ('caixiao@126.com'), ('pengrui@outlook.com'), ('dengnan@163.com'), ('hexi@foxmail.com'), ('qiaonan@126.com'), ('fanzhe@outlook.com'), ('sunqian@163.com'), ('jiangning@foxmail.com'), ('luoyan@126.com'), ('xieyuan@outlook.com'), ('shenyichen@163.com'), ('yuting@foxmail.com'), ('guoxiang@126.com'), ('mengli@outlook.com'), ('huangyi@163.com');

DELETE bai FROM batch_application_item bai JOIN tb_applicant a ON a.APPLICANT_ID=bai.user_id JOIN seed_applicant_email se ON se.email=a.APPLICANT_EMAIL;
DELETE bat FROM batch_application_task bat JOIN tb_applicant a ON a.APPLICANT_ID=bat.user_id JOIN seed_applicant_email se ON se.email=a.APPLICANT_EMAIL;
DELETE agt FROM application_greeting_template agt JOIN tb_applicant a ON a.APPLICANT_ID=agt.user_id JOIN seed_applicant_email se ON se.email=a.APPLICANT_EMAIL;
DELETE jfp FROM job_filter_plan jfp JOIN tb_applicant a ON a.APPLICANT_ID=jfp.applicant_id JOIN seed_applicant_email se ON se.email=a.APPLICANT_EMAIL;
DELETE ri FROM recruitment_interview ri JOIN tb_applicant a ON a.APPLICANT_ID=ri.applicant_id JOIN seed_applicant_email se ON se.email=a.APPLICANT_EMAIL;
DELETE ra FROM recruitment_activity ra JOIN tb_applicant a ON a.APPLICANT_ID=ra.applicant_id JOIN seed_applicant_email se ON se.email=a.APPLICANT_EMAIL;
DELETE ja FROM tb_jobapply ja JOIN tb_applicant a ON a.APPLICANT_ID=ja.APPLICANT_ID JOIN seed_applicant_email se ON se.email=a.APPLICANT_EMAIL;
DELETE rpe FROM tb_resume_project_experience rpe JOIN tb_resume_basicinfo r ON r.BASICINFO_ID=rpe.BASICINFO_ID JOIN tb_applicant a ON a.APPLICANT_ID=r.APPLICANT_ID JOIN seed_applicant_email se ON se.email=a.APPLICANT_EMAIL;
DELETE r FROM tb_resume_basicinfo r JOIN tb_applicant a ON a.APPLICANT_ID=r.APPLICANT_ID JOIN seed_applicant_email se ON se.email=a.APPLICANT_EMAIL;
DELETE a FROM tb_applicant a JOIN seed_applicant_email se ON se.email=a.APPLICANT_EMAIL;

INSERT INTO tb_applicant (APPLICANT_EMAIL, APPLICANT_PWD, APPLICANT_REGISTDATE) VALUES
    ('lin.yutong@outlook.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 90 DAY)),
    ('chenhaoran@163.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 89 DAY)),
    ('zhangxinyi@qq.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 88 DAY)),
    ('wangzihan@foxmail.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 87 DAY)),
    ('liangshu@outlook.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 86 DAY)),
    ('gaoyuan@126.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 85 DAY)),
    ('hanyue@qq.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 84 DAY)),
    ('xumengyao@163.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 83 DAY)),
    ('songjiale@outlook.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 82 DAY)),
    ('tangyi@foxmail.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 81 DAY)),
    ('zhoumin@126.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 80 DAY)),
    ('mawenjing@qq.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 79 DAY)),
    ('yangfan@outlook.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 78 DAY)),
    ('luqing@163.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 77 DAY)),
    ('zhengke@foxmail.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 76 DAY)),
    ('caixiao@126.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 75 DAY)),
    ('pengrui@outlook.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 74 DAY)),
    ('dengnan@163.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 73 DAY)),
    ('hexi@foxmail.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 72 DAY)),
    ('qiaonan@126.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 71 DAY)),
    ('fanzhe@outlook.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 70 DAY)),
    ('sunqian@163.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 69 DAY)),
    ('jiangning@foxmail.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 68 DAY)),
    ('luoyan@126.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 67 DAY)),
    ('xieyuan@outlook.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 66 DAY)),
    ('shenyichen@163.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 65 DAY)),
    ('yuting@foxmail.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 64 DAY)),
    ('guoxiang@126.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 63 DAY)),
    ('mengli@outlook.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 62 DAY)),
    ('huangyi@163.com', 'Qitoffer2026', DATE_SUB(NOW(), INTERVAL 61 DAY));

INSERT INTO tb_resume_basicinfo (APPLICANT_ID, REALNAME, GENDER, BIRTHDAY, CURRENT_LOC, RESIDENT_LOC, TELEPHONE, EMAIL, JOB_INTENSION, career_category, personal_advantage, JOB_EXPERIENCE, education_school, education_level, education_major, education_start, education_end, project_experience)
SELECT a.APPLICANT_ID, seed.REALNAME, seed.GENDER, seed.BIRTHDAY, seed.CURRENT_LOC, seed.RESIDENT_LOC, seed.TELEPHONE, seed.EMAIL, seed.JOB_INTENSION, seed.career_category, seed.personal_advantage, seed.JOB_EXPERIENCE, seed.education_school, seed.education_level, seed.education_major, seed.education_start, seed.education_end, seed.project_experience FROM (
    SELECT 'lin.yutong@outlook.com' EMAIL_KEY, '林雨桐' REALNAME, '女' GENDER, '1999-04-12' BIRTHDAY, '深圳' CURRENT_LOC, '广东广州' RESIDENT_LOC, '13800010001' TELEPHONE, 'lin.yutong@outlook.com' EMAIL, 'Java' JOB_INTENSION, '互联网/AI' career_category, '熟悉Java、Spring Boot和MySQL，做过招聘系统、订单系统和权限模块。' personal_advantage, '3年互联网后端开发经验，参与过用户中心、岗位检索和数据看板建设。' JOB_EXPERIENCE, '华南理工大学' education_school, '本科' education_level, '软件工程' education_major, '2017-09-01' education_start, '2021-06-30' education_end, '参与企业招聘平台后端重构，负责简历检索、投递记录和权限校验模块。' project_experience UNION ALL
    SELECT 'chenhaoran@163.com' EMAIL_KEY, '陈浩然' REALNAME, '男' GENDER, '1998-11-03' BIRTHDAY, '杭州' CURRENT_LOC, '浙江宁波' RESIDENT_LOC, '13800010002' TELEPHONE, 'chenhaoran@163.com' EMAIL, '后端开发' JOB_INTENSION, '互联网/AI' career_category, '熟悉分布式服务、Redis缓存、消息队列和接口性能优化。' personal_advantage, '4年后端研发经验，负责过交易链路、库存同步和运营后台。' JOB_EXPERIENCE, '浙江工业大学' education_school, '本科' education_level, '计算机科学与技术' education_major, '2016-09-01' education_start, '2020-06-30' education_end, '主导订单服务拆分和慢查询治理，接口平均响应时间明显下降。' project_experience UNION ALL
    SELECT 'zhangxinyi@qq.com' EMAIL_KEY, '张欣怡' REALNAME, '女' GENDER, '2000-02-18' BIRTHDAY, '北京' CURRENT_LOC, '山东济南' RESIDENT_LOC, '13800010003' TELEPHONE, 'zhangxinyi@qq.com' EMAIL, '前端开发' JOB_INTENSION, '互联网/AI' career_category, '熟悉Vue、TypeScript、组件化开发和前端性能优化。' personal_advantage, '2年前端开发经验，参与过企业后台、数据可视化和移动端适配。' JOB_EXPERIENCE, '北京邮电大学' education_school, '本科' education_level, '数字媒体技术' education_major, '2018-09-01' education_start, '2022-06-30' education_end, '负责招聘门户职位搜索页和个人中心页面组件化改造。' project_experience UNION ALL
    SELECT 'wangzihan@foxmail.com' EMAIL_KEY, '王子涵' REALNAME, '男' GENDER, '1997-07-26' BIRTHDAY, '北京' CURRENT_LOC, '河北石家庄' RESIDENT_LOC, '13800010004' TELEPHONE, 'wangzihan@foxmail.com' EMAIL, '算法工程师' JOB_INTENSION, '互联网/AI' career_category, '熟悉机器学习、推荐排序、特征工程和模型评估。' personal_advantage, '2年推荐算法经验，参与过内容推荐、搜索召回和A/B实验。' JOB_EXPERIENCE, '北京航空航天大学' education_school, '硕士' education_level, '人工智能' education_major, '2019-09-01' education_start, '2022-06-30' education_end, '搭建职位推荐召回实验，结合用户画像提升点击和投递转化。' project_experience UNION ALL
    SELECT 'liangshu@outlook.com' EMAIL_KEY, '梁舒' REALNAME, '女' GENDER, '1998-09-09' BIRTHDAY, '上海' CURRENT_LOC, '江苏苏州' RESIDENT_LOC, '13800010005' TELEPHONE, 'liangshu@outlook.com' EMAIL, '产品经理' JOB_INTENSION, '产品' career_category, '擅长需求调研、原型设计、指标拆解和跨部门推进。' personal_advantage, '4年产品经验，负责过用户增长、后台权限和数据分析产品。' JOB_EXPERIENCE, '上海大学' education_school, '本科' education_level, '信息管理与信息系统' education_major, '2016-09-01' education_start, '2020-06-30' education_end, '规划智能投递工具，完成筛选条件、批量任务和结果看板设计。' project_experience UNION ALL
    SELECT 'gaoyuan@126.com' EMAIL_KEY, '高远' REALNAME, '男' GENDER, '1997-12-21' BIRTHDAY, '深圳' CURRENT_LOC, '湖北武汉' RESIDENT_LOC, '13800010006' TELEPHONE, 'gaoyuan@126.com' EMAIL, 'C/C++' JOB_INTENSION, '互联网/AI' career_category, '熟悉C/C++、Linux、多线程和性能调优。' personal_advantage, '3年基础平台研发经验，负责过网关组件、日志库和性能分析工具。' JOB_EXPERIENCE, '华中科技大学' education_school, '硕士' education_level, '软件工程' education_major, '2018-09-01' education_start, '2021-06-30' education_end, '优化高并发服务内存占用和链路追踪，提升问题定位效率。' project_experience UNION ALL
    SELECT 'hanyue@qq.com' EMAIL_KEY, '韩月' REALNAME, '女' GENDER, '1999-05-16' BIRTHDAY, '北京' CURRENT_LOC, '辽宁沈阳' RESIDENT_LOC, '13800010007' TELEPHONE, 'hanyue@qq.com' EMAIL, '英语教师' JOB_INTENSION, '教育培训' career_category, '具备英语教学、课程设计和班级服务经验。' personal_advantage, '3年英语教学经验，负责小班课、试听转化和学习反馈。' JOB_EXPERIENCE, '北京师范大学' education_school, '本科' education_level, '英语教育' education_major, '2017-09-01' education_start, '2021-06-30' education_end, '设计初高中英语阅读提升课程，建立阶段测评和错题跟踪机制。' project_experience UNION ALL
    SELECT 'xumengyao@163.com' EMAIL_KEY, '许梦瑶' REALNAME, '女' GENDER, '1998-03-08' BIRTHDAY, '北京' CURRENT_LOC, '河南郑州' RESIDENT_LOC, '13800010008' TELEPHONE, 'xumengyao@163.com' EMAIL, '理科教师' JOB_INTENSION, '教育培训' career_category, '熟悉初高中数学知识体系，擅长课堂节奏控制和家校沟通。' personal_advantage, '4年数学授课经验，带过中考冲刺和高一衔接课程。' JOB_EXPERIENCE, '首都师范大学' education_school, '本科' education_level, '数学与应用数学' education_major, '2016-09-01' education_start, '2020-06-30' education_end, '搭建学员知识点诊断表，帮助教研组优化课后练习。' project_experience UNION ALL
    SELECT 'songjiale@outlook.com' EMAIL_KEY, '宋佳乐' REALNAME, '男' GENDER, '1996-10-01' BIRTHDAY, '深圳' CURRENT_LOC, '福建厦门' RESIDENT_LOC, '13800010009' TELEPHONE, 'songjiale@outlook.com' EMAIL, '电池工程师' JOB_INTENSION, '电子/电气/通信' career_category, '熟悉动力电池材料、工艺验证和试验数据分析。' personal_advantage, '3年新能源电池研发测试经验，参与过电芯验证和失效分析。' JOB_EXPERIENCE, '中南大学' education_school, '硕士' education_level, '材料科学与工程' education_major, '2018-09-01' education_start, '2021-06-30' education_end, '参与电池循环寿命测试平台建设，输出试验报告和改进建议。' project_experience UNION ALL
    SELECT 'tangyi@foxmail.com' EMAIL_KEY, '唐一' REALNAME, '男' GENDER, '1998-01-19' BIRTHDAY, '宁德' CURRENT_LOC, '江西南昌' RESIDENT_LOC, '13800010010' TELEPHONE, 'tangyi@foxmail.com' EMAIL, '采购工程师' JOB_INTENSION, '采购/贸易' career_category, '熟悉供应商管理、询价比价、订单跟进和交付风险预警。' personal_advantage, '4年制造业采购经验，负责电子料、结构件和设备备件采购。' JOB_EXPERIENCE, '福州大学' education_school, '本科' education_level, '物流管理' education_major, '2016-09-01' education_start, '2020-06-30' education_end, '建立供应商交付跟踪表，降低紧急采购和延期交付比例。' project_experience UNION ALL
    SELECT 'zhoumin@126.com' EMAIL_KEY, '周敏' REALNAME, '女' GENDER, '1999-08-14' BIRTHDAY, '成都' CURRENT_LOC, '四川绵阳' RESIDENT_LOC, '13800010011' TELEPHONE, 'zhoumin@126.com' EMAIL, '护士' JOB_INTENSION, '医疗健康' career_category, '具备临床护理、患者沟通、护理记录和健康宣教经验。' personal_advantage, '3年综合病区护理经验，熟悉医嘱执行和患者观察。' JOB_EXPERIENCE, '四川大学' education_school, '本科' education_level, '护理学' education_major, '2017-09-01' education_start, '2021-06-30' education_end, '参与病区护理质控改进，优化交接班记录和风险提示流程。' project_experience UNION ALL
    SELECT 'mawenjing@qq.com' EMAIL_KEY, '马文静' REALNAME, '女' GENDER, '2000-06-02' BIRTHDAY, '北京' CURRENT_LOC, '山西太原' RESIDENT_LOC, '13800010012' TELEPHONE, 'mawenjing@qq.com' EMAIL, '导医' JOB_INTENSION, '医疗健康' career_category, '熟悉患者接待、预约分诊、流程引导和服务协调。' personal_advantage, '2年门诊服务经验，负责咨询台、分诊和检查预约协助。' JOB_EXPERIENCE, '山西医科大学' education_school, '大专' education_level, '护理' education_major, '2018-09-01' education_start, '2021-06-30' education_end, '参与门诊导诊动线优化，减少患者等待和重复咨询。' project_experience UNION ALL
    SELECT 'yangfan@outlook.com' EMAIL_KEY, '杨帆' REALNAME, '男' GENDER, '1998-04-28' BIRTHDAY, '上海' CURRENT_LOC, '安徽合肥' RESIDENT_LOC, '13800010013' TELEPHONE, 'yangfan@outlook.com' EMAIL, '平面设计' JOB_INTENSION, '设计' career_category, '熟悉品牌视觉、运营物料、字体排版和活动海报设计。' personal_advantage, '4年视觉设计经验，服务过互联网运营活动和品牌升级项目。' JOB_EXPERIENCE, '中国美术学院' education_school, '本科' education_level, '视觉传达设计' education_major, '2016-09-01' education_start, '2020-06-30' education_end, '负责招聘活动视觉系统设计，完成海报、落地页和社媒素材。' project_experience UNION ALL
    SELECT 'luqing@163.com' EMAIL_KEY, '陆晴' REALNAME, '女' GENDER, '1999-09-23' BIRTHDAY, '北京' CURRENT_LOC, '江苏南京' RESIDENT_LOC, '13800010014' TELEPHONE, 'luqing@163.com' EMAIL, '市场营销策划' JOB_INTENSION, '市场/公关/广告' career_category, '熟悉整合营销、内容策划、活动执行和投放复盘。' personal_advantage, '3年品牌营销经验，参与过内容种草、直播活动和线下发布会。' JOB_EXPERIENCE, '中国传媒大学' education_school, '本科' education_level, '广告学' education_major, '2017-09-01' education_start, '2021-06-30' education_end, '策划校园招聘传播活动，完成选题、素材、排期和复盘报告。' project_experience UNION ALL
    SELECT 'zhengke@foxmail.com' EMAIL_KEY, '郑珂' REALNAME, '男' GENDER, '1998-12-11' BIRTHDAY, '上海' CURRENT_LOC, '浙江温州' RESIDENT_LOC, '13800010015' TELEPHONE, 'zhengke@foxmail.com' EMAIL, '会计' JOB_INTENSION, '财务/审计/税务' career_category, '熟悉总账核算、费用审核、报表整理和税务申报。' personal_advantage, '4年企业财务经验，负责费用、往来和月结报表。' JOB_EXPERIENCE, '上海财经大学' education_school, '本科' education_level, '会计学' education_major, '2016-09-01' education_start, '2020-06-30' education_end, '参与财务共享报表优化，提升月结数据核对效率。' project_experience UNION ALL
    SELECT 'caixiao@126.com' EMAIL_KEY, '蔡晓' REALNAME, '女' GENDER, '2000-01-06' BIRTHDAY, '深圳' CURRENT_LOC, '广东佛山' RESIDENT_LOC, '13800010016' TELEPHONE, 'caixiao@126.com' EMAIL, '柜员' JOB_INTENSION, '金融' career_category, '熟悉银行基础业务、客户服务和风险合规要求。' personal_advantage, '1年银行实习和厅堂服务经验，参与客户引导与资料审核。' JOB_EXPERIENCE, '广东财经大学' education_school, '本科' education_level, '金融学' education_major, '2018-09-01' education_start, '2022-06-30' education_end, '参与网点客户分流和业务资料整理，协助提升业务办理效率。' project_experience UNION ALL
    SELECT 'pengrui@outlook.com' EMAIL_KEY, '彭睿' REALNAME, '男' GENDER, '1997-03-17' BIRTHDAY, '武汉' CURRENT_LOC, '湖北襄阳' RESIDENT_LOC, '13800010017' TELEPHONE, 'pengrui@outlook.com' EMAIL, '建筑施工项目经理' JOB_INTENSION, '房地产/建筑' career_category, '熟悉施工计划、现场协调、质量安全和资料管理。' personal_advantage, '5年工程项目管理经验，参与住宅和公共建筑项目施工管理。' JOB_EXPERIENCE, '武汉理工大学' education_school, '本科' education_level, '土木工程' education_major, '2015-09-01' education_start, '2019-06-30' education_end, '负责施工进度跟踪和质量整改闭环，协调甲方、监理和分包单位。' project_experience UNION ALL
    SELECT 'dengnan@163.com' EMAIL_KEY, '邓楠' REALNAME, '女' GENDER, '1999-02-05' BIRTHDAY, '北京' CURRENT_LOC, '天津' RESIDENT_LOC, '13800010018' TELEPHONE, 'dengnan@163.com' EMAIL, '人力资源专员/助理' JOB_INTENSION, '人力/行政/法务' career_category, '熟悉招聘执行、员工档案、入离职流程和考勤数据。' personal_advantage, '2年HRBP助理经验，支持招聘、员工关系和数据报表。' JOB_EXPERIENCE, '首都经济贸易大学' education_school, '本科' education_level, '人力资源管理' education_major, '2017-09-01' education_start, '2021-06-30' education_end, '参与校招流程优化，维护候选人台账和面试安排。' project_experience UNION ALL
    SELECT 'hexi@foxmail.com' EMAIL_KEY, '何熙' REALNAME, '男' GENDER, '1998-07-30' BIRTHDAY, '上海' CURRENT_LOC, '浙江杭州' RESIDENT_LOC, '13800010019' TELEPHONE, 'hexi@foxmail.com' EMAIL, '物流专员' JOB_INTENSION, '物流/仓储/司机' career_category, '熟悉仓配协同、运输跟踪、异常处理和数据复盘。' personal_advantage, '3年物流运营经验，负责仓储排班、运输监控和客户异常处理。' JOB_EXPERIENCE, '上海海事大学' education_school, '本科' education_level, '物流管理' education_major, '2016-09-01' education_start, '2020-06-30' education_end, '优化配送异常处理流程，缩短工单响应时间。' project_experience UNION ALL
    SELECT 'qiaonan@126.com' EMAIL_KEY, '乔南' REALNAME, '女' GENDER, '2000-10-20' BIRTHDAY, '北京' CURRENT_LOC, '吉林长春' RESIDENT_LOC, '13800010020' TELEPHONE, 'qiaonan@126.com' EMAIL, '客服专员' JOB_INTENSION, '客服/运营' career_category, '熟悉在线客服、工单处理、客户安抚和服务质检。' personal_advantage, '2年客服运营经验，负责售前咨询、售后跟进和满意度回访。' JOB_EXPERIENCE, '吉林财经大学' education_school, '本科' education_level, '电子商务' education_major, '2018-09-01' education_start, '2022-06-30' education_end, '参与客服知识库建设，整理高频问题和标准回复。' project_experience UNION ALL
    SELECT 'fanzhe@outlook.com' EMAIL_KEY, '范哲' REALNAME, '男' GENDER, '1996-06-18' BIRTHDAY, '烟台' CURRENT_LOC, '山东青岛' RESIDENT_LOC, '13800010021' TELEPHONE, 'fanzhe@outlook.com' EMAIL, '光伏系统工程师' JOB_INTENSION, '能源/环保/农业' career_category, '熟悉光伏系统设计、设备选型、发电数据分析和现场问题排查。' personal_advantage, '3年新能源项目经验，参与分布式光伏方案和运维诊断。' JOB_EXPERIENCE, '山东大学' education_school, '硕士' education_level, '能源与动力工程' education_major, '2018-09-01' education_start, '2021-06-30' education_end, '完成园区光伏电站发电评估和故障分析报告。' project_experience UNION ALL
    SELECT 'sunqian@163.com' EMAIL_KEY, '孙茜' REALNAME, '女' GENDER, '1999-11-27' BIRTHDAY, '长沙' CURRENT_LOC, '湖南岳阳' RESIDENT_LOC, '13800010022' TELEPHONE, 'sunqian@163.com' EMAIL, '带货主播' JOB_INTENSION, '直播' career_category, '具备直播表达、产品讲解、互动控场和复盘意识。' personal_advantage, '3年直播运营和主播经验，参与过食品、图书和教育产品直播。' JOB_EXPERIENCE, '湖南师范大学' education_school, '本科' education_level, '播音与主持艺术' education_major, '2017-09-01' education_start, '2021-06-30' education_end, '参与直播间话术优化和商品排期，提高转化和停留时长。' project_experience UNION ALL
    SELECT 'jiangning@foxmail.com' EMAIL_KEY, '蒋宁' REALNAME, '男' GENDER, '1998-08-08' BIRTHDAY, '佛山' CURRENT_LOC, '广西南宁' RESIDENT_LOC, '13800010023' TELEPHONE, 'jiangning@foxmail.com' EMAIL, '电子工程师' JOB_INTENSION, '电子/电气/通信' career_category, '熟悉电路调试、硬件测试、EMC问题定位和量产支持。' personal_advantage, '4年电子硬件测试经验，参与家电控制板和传感器模块验证。' JOB_EXPERIENCE, '电子科技大学' education_school, '本科' education_level, '电子信息工程' education_major, '2016-09-01' education_start, '2020-06-30' education_end, '负责控制板样机测试和问题闭环，输出量产测试规范。' project_experience UNION ALL
    SELECT 'luoyan@126.com' EMAIL_KEY, '罗妍' REALNAME, '女' GENDER, '1997-01-22' BIRTHDAY, '北京' CURRENT_LOC, '重庆' RESIDENT_LOC, '13800010024' TELEPHONE, 'luoyan@126.com' EMAIL, '知识产权/专利/商标代理人' JOB_INTENSION, '咨询/翻译/法律' career_category, '熟悉专利检索、商标申请、知识产权流程和客户沟通。' personal_advantage, '2年知识产权代理经验，支持互联网和制造客户申请材料。' JOB_EXPERIENCE, '中国政法大学' education_school, '硕士' education_level, '知识产权法' education_major, '2019-09-01' education_start, '2022-06-30' education_end, '参与企业专利布局梳理，完成检索报告和申请文件准备。' project_experience UNION ALL
    SELECT 'xieyuan@outlook.com' EMAIL_KEY, '谢源' REALNAME, '男' GENDER, '1999-06-06' BIRTHDAY, '深圳' CURRENT_LOC, '江西九江' RESIDENT_LOC, '13800010025' TELEPHONE, 'xieyuan@outlook.com' EMAIL, '信贷专员' JOB_INTENSION, '金融' career_category, '熟悉客户资料收集、贷前调查、风险识别和贷后跟踪。' personal_advantage, '2年金融客户经理助理经验，参与小微客户授信资料整理。' JOB_EXPERIENCE, '江西财经大学' education_school, '本科' education_level, '金融工程' education_major, '2017-09-01' education_start, '2021-06-30' education_end, '搭建客户资料完整性检查表，降低退件率。' project_experience UNION ALL
    SELECT 'shenyichen@163.com' EMAIL_KEY, '沈亦辰' REALNAME, '男' GENDER, '1997-05-15' BIRTHDAY, '北京' CURRENT_LOC, '江苏无锡' RESIDENT_LOC, '13800010026' TELEPHONE, 'shenyichen@163.com' EMAIL, 'AI工程师' JOB_INTENSION, '互联网/AI' career_category, '熟悉NLP、大模型应用、向量检索和评测体系。' personal_advantage, '2年AI应用开发经验，负责知识库问答、简历解析和效果评估。' JOB_EXPERIENCE, '南京大学' education_school, '硕士' education_level, '计算机科学与技术' education_major, '2019-09-01' education_start, '2022-06-30' education_end, '实现简历文本抽取与结构化识别，支持字段校验和人工确认。' project_experience UNION ALL
    SELECT 'yuting@foxmail.com' EMAIL_KEY, '于婷' REALNAME, '女' GENDER, '2001-03-12' BIRTHDAY, '上海' CURRENT_LOC, '江苏常州' RESIDENT_LOC, '13800010027' TELEPHONE, 'yuting@foxmail.com' EMAIL, '酒店前台' JOB_INTENSION, '酒店/旅游' career_category, '熟悉入住办理、客诉沟通、客房协调和账务核对。' personal_advantage, '2年酒店前厅经验，负责接待、预订和会员服务。' JOB_EXPERIENCE, '上海旅游高等专科学校' education_school, '大专' education_level, '酒店管理' education_major, '2019-09-01' education_start, '2022-06-30' education_end, '参与前台接待流程标准化，提升入住高峰期处理效率。' project_experience UNION ALL
    SELECT 'guoxiang@126.com' EMAIL_KEY, '郭翔' REALNAME, '男' GENDER, '2000-12-04' BIRTHDAY, '苏州' CURRENT_LOC, '江苏盐城' RESIDENT_LOC, '13800010028' TELEPHONE, 'guoxiang@126.com' EMAIL, '普工/操作工' JOB_INTENSION, '技工/普工' career_category, '熟悉产线作业、设备点检、品质记录和现场安全规范。' personal_advantage, '3年制造产线操作经验，参与设备维护和质量改善。' JOB_EXPERIENCE, '江苏省盐城技师学院' education_school, '大专' education_level, '机电一体化' education_major, '2018-09-01' education_start, '2021-06-30' education_end, '参与产线5S改善和异常记录规范化，减少交接遗漏。' project_experience UNION ALL
    SELECT 'mengli@outlook.com' EMAIL_KEY, '孟莉' REALNAME, '女' GENDER, '1999-07-11' BIRTHDAY, '南京' CURRENT_LOC, '安徽芜湖' RESIDENT_LOC, '13800010029' TELEPHONE, 'mengli@outlook.com' EMAIL, '语文教师' JOB_INTENSION, '教育培训' career_category, '熟悉阅读写作教学、课堂互动和作文批改。' personal_advantage, '3年语文教学经验，负责小学高年级和初中阅读写作课程。' JOB_EXPERIENCE, '南京师范大学' education_school, '本科' education_level, '汉语言文学' education_major, '2017-09-01' education_start, '2021-06-30' education_end, '整理阅读题型训练资料，形成阶段测评和讲评模板。' project_experience
) seed JOIN tb_applicant a ON a.APPLICANT_EMAIL = seed.EMAIL_KEY;

INSERT INTO tb_resume_project_experience (PROJECT_ID, BASICINFO_ID, PROJECT_NAME, PROJECT_PERIOD, JOB_TITLE, JOB_DESC)
SELECT seed.PROJECT_ID, r.BASICINFO_ID, seed.PROJECT_NAME, seed.PROJECT_PERIOD, seed.JOB_TITLE, seed.JOB_DESC FROM (
    SELECT 900001 PROJECT_ID, 'lin.yutong@outlook.com' EMAIL_KEY, 'Java能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, 'Java' JOB_TITLE, '参与企业招聘平台后端重构，负责简历检索、投递记录和权限校验模块。' JOB_DESC UNION ALL
    SELECT 900002 PROJECT_ID, 'lin.yutong@outlook.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, 'Java' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900003 PROJECT_ID, 'chenhaoran@163.com' EMAIL_KEY, '后端开发能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '后端开发' JOB_TITLE, '主导订单服务拆分和慢查询治理，接口平均响应时间明显下降。' JOB_DESC UNION ALL
    SELECT 900004 PROJECT_ID, 'chenhaoran@163.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '后端开发' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900005 PROJECT_ID, 'zhangxinyi@qq.com' EMAIL_KEY, '前端开发能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '前端开发' JOB_TITLE, '负责招聘门户职位搜索页和个人中心页面组件化改造。' JOB_DESC UNION ALL
    SELECT 900006 PROJECT_ID, 'zhangxinyi@qq.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '前端开发' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900007 PROJECT_ID, 'wangzihan@foxmail.com' EMAIL_KEY, '算法工程师能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '算法工程师' JOB_TITLE, '搭建职位推荐召回实验，结合用户画像提升点击和投递转化。' JOB_DESC UNION ALL
    SELECT 900008 PROJECT_ID, 'wangzihan@foxmail.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '算法工程师' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900009 PROJECT_ID, 'liangshu@outlook.com' EMAIL_KEY, '产品经理能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '产品经理' JOB_TITLE, '规划智能投递工具，完成筛选条件、批量任务和结果看板设计。' JOB_DESC UNION ALL
    SELECT 900010 PROJECT_ID, 'liangshu@outlook.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '产品经理' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900011 PROJECT_ID, 'gaoyuan@126.com' EMAIL_KEY, 'C/C++能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, 'C/C++' JOB_TITLE, '优化高并发服务内存占用和链路追踪，提升问题定位效率。' JOB_DESC UNION ALL
    SELECT 900012 PROJECT_ID, 'gaoyuan@126.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, 'C/C++' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900013 PROJECT_ID, 'hanyue@qq.com' EMAIL_KEY, '英语教师能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '英语教师' JOB_TITLE, '设计初高中英语阅读提升课程，建立阶段测评和错题跟踪机制。' JOB_DESC UNION ALL
    SELECT 900014 PROJECT_ID, 'hanyue@qq.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '英语教师' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900015 PROJECT_ID, 'xumengyao@163.com' EMAIL_KEY, '理科教师能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '理科教师' JOB_TITLE, '搭建学员知识点诊断表，帮助教研组优化课后练习。' JOB_DESC UNION ALL
    SELECT 900016 PROJECT_ID, 'xumengyao@163.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '理科教师' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900017 PROJECT_ID, 'songjiale@outlook.com' EMAIL_KEY, '电池工程师能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '电池工程师' JOB_TITLE, '参与电池循环寿命测试平台建设，输出试验报告和改进建议。' JOB_DESC UNION ALL
    SELECT 900018 PROJECT_ID, 'songjiale@outlook.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '电池工程师' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900019 PROJECT_ID, 'tangyi@foxmail.com' EMAIL_KEY, '采购工程师能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '采购工程师' JOB_TITLE, '建立供应商交付跟踪表，降低紧急采购和延期交付比例。' JOB_DESC UNION ALL
    SELECT 900020 PROJECT_ID, 'tangyi@foxmail.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '采购工程师' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900021 PROJECT_ID, 'zhoumin@126.com' EMAIL_KEY, '护士能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '护士' JOB_TITLE, '参与病区护理质控改进，优化交接班记录和风险提示流程。' JOB_DESC UNION ALL
    SELECT 900022 PROJECT_ID, 'zhoumin@126.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '护士' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900023 PROJECT_ID, 'mawenjing@qq.com' EMAIL_KEY, '导医能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '导医' JOB_TITLE, '参与门诊导诊动线优化，减少患者等待和重复咨询。' JOB_DESC UNION ALL
    SELECT 900024 PROJECT_ID, 'mawenjing@qq.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '导医' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900025 PROJECT_ID, 'yangfan@outlook.com' EMAIL_KEY, '平面设计能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '平面设计' JOB_TITLE, '负责招聘活动视觉系统设计，完成海报、落地页和社媒素材。' JOB_DESC UNION ALL
    SELECT 900026 PROJECT_ID, 'yangfan@outlook.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '平面设计' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900027 PROJECT_ID, 'luqing@163.com' EMAIL_KEY, '市场营销策划能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '市场营销策划' JOB_TITLE, '策划校园招聘传播活动，完成选题、素材、排期和复盘报告。' JOB_DESC UNION ALL
    SELECT 900028 PROJECT_ID, 'luqing@163.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '市场营销策划' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900029 PROJECT_ID, 'zhengke@foxmail.com' EMAIL_KEY, '会计能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '会计' JOB_TITLE, '参与财务共享报表优化，提升月结数据核对效率。' JOB_DESC UNION ALL
    SELECT 900030 PROJECT_ID, 'zhengke@foxmail.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '会计' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900031 PROJECT_ID, 'caixiao@126.com' EMAIL_KEY, '柜员能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '柜员' JOB_TITLE, '参与网点客户分流和业务资料整理，协助提升业务办理效率。' JOB_DESC UNION ALL
    SELECT 900032 PROJECT_ID, 'caixiao@126.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '柜员' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900033 PROJECT_ID, 'pengrui@outlook.com' EMAIL_KEY, '建筑施工项目经理能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '建筑施工项目经理' JOB_TITLE, '负责施工进度跟踪和质量整改闭环，协调甲方、监理和分包单位。' JOB_DESC UNION ALL
    SELECT 900034 PROJECT_ID, 'pengrui@outlook.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '建筑施工项目经理' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900035 PROJECT_ID, 'dengnan@163.com' EMAIL_KEY, '人力资源专员/助理能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '人力资源专员/助理' JOB_TITLE, '参与校招流程优化，维护候选人台账和面试安排。' JOB_DESC UNION ALL
    SELECT 900036 PROJECT_ID, 'dengnan@163.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '人力资源专员/助理' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900037 PROJECT_ID, 'hexi@foxmail.com' EMAIL_KEY, '物流专员能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '物流专员' JOB_TITLE, '优化配送异常处理流程，缩短工单响应时间。' JOB_DESC UNION ALL
    SELECT 900038 PROJECT_ID, 'hexi@foxmail.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '物流专员' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900039 PROJECT_ID, 'qiaonan@126.com' EMAIL_KEY, '客服专员能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '客服专员' JOB_TITLE, '参与客服知识库建设，整理高频问题和标准回复。' JOB_DESC UNION ALL
    SELECT 900040 PROJECT_ID, 'qiaonan@126.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '客服专员' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900041 PROJECT_ID, 'fanzhe@outlook.com' EMAIL_KEY, '光伏系统工程师能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '光伏系统工程师' JOB_TITLE, '完成园区光伏电站发电评估和故障分析报告。' JOB_DESC UNION ALL
    SELECT 900042 PROJECT_ID, 'fanzhe@outlook.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '光伏系统工程师' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900043 PROJECT_ID, 'sunqian@163.com' EMAIL_KEY, '带货主播能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '带货主播' JOB_TITLE, '参与直播间话术优化和商品排期，提高转化和停留时长。' JOB_DESC UNION ALL
    SELECT 900044 PROJECT_ID, 'sunqian@163.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '带货主播' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900045 PROJECT_ID, 'jiangning@foxmail.com' EMAIL_KEY, '电子工程师能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '电子工程师' JOB_TITLE, '负责控制板样机测试和问题闭环，输出量产测试规范。' JOB_DESC UNION ALL
    SELECT 900046 PROJECT_ID, 'jiangning@foxmail.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '电子工程师' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900047 PROJECT_ID, 'luoyan@126.com' EMAIL_KEY, '知识产权/专利/商标代理人能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '知识产权/专利/商标代理人' JOB_TITLE, '参与企业专利布局梳理，完成检索报告和申请文件准备。' JOB_DESC UNION ALL
    SELECT 900048 PROJECT_ID, 'luoyan@126.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '知识产权/专利/商标代理人' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900049 PROJECT_ID, 'xieyuan@outlook.com' EMAIL_KEY, '信贷专员能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '信贷专员' JOB_TITLE, '搭建客户资料完整性检查表，降低退件率。' JOB_DESC UNION ALL
    SELECT 900050 PROJECT_ID, 'xieyuan@outlook.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '信贷专员' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900051 PROJECT_ID, 'shenyichen@163.com' EMAIL_KEY, 'AI工程师能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, 'AI工程师' JOB_TITLE, '实现简历文本抽取与结构化识别，支持字段校验和人工确认。' JOB_DESC UNION ALL
    SELECT 900052 PROJECT_ID, 'shenyichen@163.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, 'AI工程师' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900053 PROJECT_ID, 'yuting@foxmail.com' EMAIL_KEY, '酒店前台能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '酒店前台' JOB_TITLE, '参与前台接待流程标准化，提升入住高峰期处理效率。' JOB_DESC UNION ALL
    SELECT 900054 PROJECT_ID, 'yuting@foxmail.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '酒店前台' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900055 PROJECT_ID, 'guoxiang@126.com' EMAIL_KEY, '普工/操作工能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '普工/操作工' JOB_TITLE, '参与产线5S改善和异常记录规范化，减少交接遗漏。' JOB_DESC UNION ALL
    SELECT 900056 PROJECT_ID, 'guoxiang@126.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '普工/操作工' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC UNION ALL
    SELECT 900057 PROJECT_ID, 'mengli@outlook.com' EMAIL_KEY, '语文教师能力提升项目' PROJECT_NAME, '2023.03-2023.12' PROJECT_PERIOD, '语文教师' JOB_TITLE, '整理阅读题型训练资料，形成阶段测评和讲评模板。' JOB_DESC UNION ALL
    SELECT 900058 PROJECT_ID, 'mengli@outlook.com' EMAIL_KEY, '业务协作与数据复盘项目' PROJECT_NAME, '2024.01-2024.12' PROJECT_PERIOD, '语文教师' JOB_TITLE, '围绕目标岗位完成需求沟通、过程记录、结果分析和改进复盘，形成可复用工作模板。' JOB_DESC
) seed JOIN tb_applicant a ON a.APPLICANT_EMAIL=seed.EMAIL_KEY JOIN tb_resume_basicinfo r ON r.APPLICANT_ID=a.APPLICANT_ID;

INSERT INTO application_greeting_template (user_id, template_name, content, is_default, created_at, updated_at) SELECT a.APPLICANT_ID, seed.template_name, seed.content, 1, NOW(), NOW() FROM (
    SELECT 'lin.yutong@outlook.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的Java方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'chenhaoran@163.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的后端开发方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'zhangxinyi@qq.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的前端开发方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'wangzihan@foxmail.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的算法工程师方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'liangshu@outlook.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的产品经理方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'gaoyuan@126.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的C/C++方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'hanyue@qq.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的英语教师方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'xumengyao@163.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的理科教师方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'songjiale@outlook.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的电池工程师方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'tangyi@foxmail.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的采购工程师方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'zhoumin@126.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的护士方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'mawenjing@qq.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的导医方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'yangfan@outlook.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的平面设计方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'luqing@163.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的市场营销策划方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'zhengke@foxmail.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的会计方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'caixiao@126.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的柜员方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'pengrui@outlook.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的建筑施工项目经理方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'dengnan@163.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的人力资源专员/助理方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'hexi@foxmail.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的物流专员方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'qiaonan@126.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的客服专员方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'fanzhe@outlook.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的光伏系统工程师方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'sunqian@163.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的带货主播方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'jiangning@foxmail.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的电子工程师方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'luoyan@126.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的知识产权/专利/商标代理人方向较匹配，已附上完整简历，期待进一步沟通。' content UNION ALL
    SELECT 'xieyuan@outlook.com' EMAIL_KEY, '正式投递问候' template_name, '您好，我关注到贵公司的岗位与我的信贷专员方向较匹配，已附上完整简历，期待进一步沟通。' content
) seed JOIN tb_applicant a ON a.APPLICANT_EMAIL=seed.EMAIL_KEY;

INSERT INTO job_filter_plan (applicant_id, plan_name, target_city, job_name_include, salary_min, salary_max, education_requirement, work_experience, industry, job_category, exclude_outsource, exclude_agency, active_company_only, default_plan, enabled, created_at, updated_at, version) SELECT a.APPLICANT_ID, seed.plan_name, seed.target_city, seed.job_name_include, seed.salary_min, seed.salary_max, seed.education_requirement, seed.work_experience, seed.industry, seed.job_category, 1, 1, 1, seed.default_plan, 1, NOW(), NOW(), 0 FROM (
    SELECT 'lin.yutong@outlook.com' EMAIL_KEY, 'Java优先方案' plan_name, '深圳' target_city, 'Java' job_name_include, 12 salary_min, 32 salary_max, '本科' education_requirement, '1-5年' work_experience, '互联网/AI' industry, 'Java' job_category, 1 default_plan UNION ALL
    SELECT 'chenhaoran@163.com' EMAIL_KEY, '后端开发优先方案' plan_name, '杭州' target_city, '后端开发' job_name_include, 12 salary_min, 32 salary_max, '本科' education_requirement, '1-5年' work_experience, '互联网/AI' industry, '后端开发' job_category, 0 default_plan UNION ALL
    SELECT 'zhangxinyi@qq.com' EMAIL_KEY, '前端开发优先方案' plan_name, '北京' target_city, '前端开发' job_name_include, 12 salary_min, 32 salary_max, '本科' education_requirement, '1-5年' work_experience, '互联网/AI' industry, '前端开发' job_category, 0 default_plan UNION ALL
    SELECT 'wangzihan@foxmail.com' EMAIL_KEY, '算法工程师优先方案' plan_name, '北京' target_city, '算法工程师' job_name_include, 12 salary_min, 32 salary_max, '硕士' education_requirement, '1-5年' work_experience, '互联网/AI' industry, '算法工程师' job_category, 1 default_plan UNION ALL
    SELECT 'liangshu@outlook.com' EMAIL_KEY, '产品经理优先方案' plan_name, '上海' target_city, '产品经理' job_name_include, 12 salary_min, 32 salary_max, '本科' education_requirement, '1-5年' work_experience, '产品' industry, '产品经理' job_category, 0 default_plan UNION ALL
    SELECT 'gaoyuan@126.com' EMAIL_KEY, 'C/C++优先方案' plan_name, '深圳' target_city, 'C/C++' job_name_include, 12 salary_min, 32 salary_max, '硕士' education_requirement, '1-5年' work_experience, '互联网/AI' industry, 'C/C++' job_category, 0 default_plan UNION ALL
    SELECT 'hanyue@qq.com' EMAIL_KEY, '英语教师优先方案' plan_name, '北京' target_city, '英语教师' job_name_include, 6 salary_min, 26 salary_max, '本科' education_requirement, '1-5年' work_experience, '教育培训' industry, '英语教师' job_category, 1 default_plan UNION ALL
    SELECT 'xumengyao@163.com' EMAIL_KEY, '理科教师优先方案' plan_name, '北京' target_city, '理科教师' job_name_include, 6 salary_min, 26 salary_max, '本科' education_requirement, '1-5年' work_experience, '教育培训' industry, '理科教师' job_category, 0 default_plan UNION ALL
    SELECT 'songjiale@outlook.com' EMAIL_KEY, '电池工程师优先方案' plan_name, '深圳' target_city, '电池工程师' job_name_include, 6 salary_min, 26 salary_max, '硕士' education_requirement, '1-5年' work_experience, '电子/电气/通信' industry, '电池工程师' job_category, 0 default_plan UNION ALL
    SELECT 'tangyi@foxmail.com' EMAIL_KEY, '采购工程师优先方案' plan_name, '宁德' target_city, '采购工程师' job_name_include, 6 salary_min, 26 salary_max, '本科' education_requirement, '1-5年' work_experience, '采购/贸易' industry, '采购工程师' job_category, 1 default_plan UNION ALL
    SELECT 'zhoumin@126.com' EMAIL_KEY, '护士优先方案' plan_name, '成都' target_city, '护士' job_name_include, 6 salary_min, 26 salary_max, '本科' education_requirement, '1-5年' work_experience, '医疗健康' industry, '护士' job_category, 0 default_plan UNION ALL
    SELECT 'mawenjing@qq.com' EMAIL_KEY, '导医优先方案' plan_name, '北京' target_city, '导医' job_name_include, 6 salary_min, 26 salary_max, '大专' education_requirement, '1-5年' work_experience, '医疗健康' industry, '导医' job_category, 0 default_plan UNION ALL
    SELECT 'yangfan@outlook.com' EMAIL_KEY, '平面设计优先方案' plan_name, '上海' target_city, '平面设计' job_name_include, 8 salary_min, 28 salary_max, '本科' education_requirement, '1-5年' work_experience, '设计' industry, '平面设计' job_category, 1 default_plan UNION ALL
    SELECT 'luqing@163.com' EMAIL_KEY, '市场营销策划优先方案' plan_name, '北京' target_city, '市场营销策划' job_name_include, 8 salary_min, 28 salary_max, '本科' education_requirement, '1-5年' work_experience, '市场/公关/广告' industry, '市场营销策划' job_category, 0 default_plan UNION ALL
    SELECT 'zhengke@foxmail.com' EMAIL_KEY, '会计优先方案' plan_name, '上海' target_city, '会计' job_name_include, 8 salary_min, 28 salary_max, '本科' education_requirement, '1-5年' work_experience, '财务/审计/税务' industry, '会计' job_category, 0 default_plan UNION ALL
    SELECT 'caixiao@126.com' EMAIL_KEY, '柜员优先方案' plan_name, '深圳' target_city, '柜员' job_name_include, 8 salary_min, 28 salary_max, '本科' education_requirement, '1-5年' work_experience, '金融' industry, '柜员' job_category, 1 default_plan UNION ALL
    SELECT 'pengrui@outlook.com' EMAIL_KEY, '建筑施工项目经理优先方案' plan_name, '武汉' target_city, '建筑施工项目经理' job_name_include, 8 salary_min, 28 salary_max, '本科' education_requirement, '1-5年' work_experience, '房地产/建筑' industry, '建筑施工项目经理' job_category, 0 default_plan UNION ALL
    SELECT 'dengnan@163.com' EMAIL_KEY, '人力资源专员/助理优先方案' plan_name, '北京' target_city, '人力资源专员/助理' job_name_include, 8 salary_min, 28 salary_max, '本科' education_requirement, '1-5年' work_experience, '人力/行政/法务' industry, '人力资源专员/助理' job_category, 0 default_plan
) seed JOIN tb_applicant a ON a.APPLICANT_EMAIL=seed.EMAIL_KEY;

INSERT INTO tb_jobapply (JOB_ID, APPLICANT_ID, APPLY_DATE, APPLY_STATE, APPLY_GREETING, RECRUITMENT_STAGE, STAGE_UPDATED_AT, RECRUITER_REMARK, PIPELINE_VERSION)
SELECT j.JOB_ID, a.APPLICANT_ID, DATE_SUB(NOW(), INTERVAL seed.days_ago DAY), CASE seed.stage WHEN 'OFFERED' THEN 2 WHEN 'HIRED' THEN 2 WHEN 'CANDIDATE_DECLINED' THEN 3 WHEN 'COMPANY_REJECTED' THEN 3 WHEN 'APPLIED' THEN 0 ELSE 1 END, CONCAT('您好，我对', c.COMPANY_NAME, '的', j.JOB_NAME, '岗位很感兴趣，简历中包含与岗位相关的项目经历，期待获得沟通机会。'), seed.stage, DATE_SUB(NOW(), INTERVAL GREATEST(seed.days_ago - 1, 0) DAY), CASE seed.stage WHEN 'APPLIED' THEN NULL WHEN 'SCREENING' THEN '简历已收到，正在筛选匹配度' WHEN 'WRITTEN_TEST' THEN '已进入笔试评估' WHEN 'INTERVIEW_PENDING' THEN '已安排面试，请候选人确认时间' WHEN 'INTERVIEWING' THEN '面试反馈记录中' WHEN 'OFFERED' THEN '综合评价通过，已发出录用意向' WHEN 'HIRED' THEN '候选人已确认入职' WHEN 'CANDIDATE_DECLINED' THEN '候选人因个人安排放弃' ELSE '岗位匹配度不足，流程结束' END, CASE seed.stage WHEN 'APPLIED' THEN 0 ELSE 1 END FROM (
    SELECT 'lin.yutong@outlook.com' EMAIL_KEY, '腾讯科技（深圳）有限公司' COMPANY_NAME, 'Java' JOB_NAME, 'APPLIED' stage, 35 days_ago UNION ALL
    SELECT 'chenhaoran@163.com' EMAIL_KEY, '阿里巴巴（中国）有限公司' COMPANY_NAME, 'C/C++' JOB_NAME, 'SCREENING' stage, 34 days_ago UNION ALL
    SELECT 'zhangxinyi@qq.com' EMAIL_KEY, '北京字节跳动科技有限公司' COMPANY_NAME, 'PHP' JOB_NAME, 'WRITTEN_TEST' stage, 33 days_ago UNION ALL
    SELECT 'wangzihan@foxmail.com' EMAIL_KEY, '百度在线网络技术（北京）有限公司' COMPANY_NAME, '后端开发' JOB_NAME, 'INTERVIEW_PENDING' stage, 32 days_ago UNION ALL
    SELECT 'liangshu@outlook.com' EMAIL_KEY, '北京京东世纪贸易有限公司' COMPANY_NAME, '前端开发' JOB_NAME, 'INTERVIEWING' stage, 31 days_ago UNION ALL
    SELECT 'gaoyuan@126.com' EMAIL_KEY, '北京洛可可科技有限公司' COMPANY_NAME, '设计师助理' JOB_NAME, 'OFFERED' stage, 30 days_ago UNION ALL
    SELECT 'hanyue@qq.com' EMAIL_KEY, '北京站酷网络科技有限公司' COMPANY_NAME, '平面设计' JOB_NAME, 'HIRED' stage, 29 days_ago UNION ALL
    SELECT 'xumengyao@163.com' EMAIL_KEY, '汉仪字库科技股份有限公司' COMPANY_NAME, '美工' JOB_NAME, 'CANDIDATE_DECLINED' stage, 28 days_ago UNION ALL
    SELECT 'songjiale@outlook.com' EMAIL_KEY, '深圳市嘉兰图设计股份有限公司' COMPANY_NAME, '设计师助理' JOB_NAME, 'COMPANY_REJECTED' stage, 27 days_ago UNION ALL
    SELECT 'tangyi@foxmail.com' EMAIL_KEY, '北京东道形象设计制作有限责任公司' COMPANY_NAME, '平面设计' JOB_NAME, 'APPLIED' stage, 26 days_ago UNION ALL
    SELECT 'zhoumin@126.com' EMAIL_KEY, '分众传媒信息技术股份有限公司' COMPANY_NAME, '海外市场' JOB_NAME, 'SCREENING' stage, 25 days_ago UNION ALL
    SELECT 'mawenjing@qq.com' EMAIL_KEY, '北京蓝色光标数据科技股份有限公司' COMPANY_NAME, '活动策划执行' JOB_NAME, 'WRITTEN_TEST' stage, 24 days_ago UNION ALL
    SELECT 'yangfan@outlook.com' EMAIL_KEY, '芒果超媒股份有限公司' COMPANY_NAME, '带货主播' JOB_NAME, 'INTERVIEW_PENDING' stage, 23 days_ago UNION ALL
    SELECT 'luqing@163.com' EMAIL_KEY, '上海哔哩哔哩科技有限公司' COMPANY_NAME, '语音主播' JOB_NAME, 'INTERVIEWING' stage, 22 days_ago UNION ALL
    SELECT 'zhengke@foxmail.com' EMAIL_KEY, '东方甄选控股有限公司' COMPANY_NAME, '娱乐主播' JOB_NAME, 'OFFERED' stage, 21 days_ago UNION ALL
    SELECT 'caixiao@126.com' EMAIL_KEY, '北京协和医院' COMPANY_NAME, '护士' JOB_NAME, 'HIRED' stage, 20 days_ago UNION ALL
    SELECT 'pengrui@outlook.com' EMAIL_KEY, '四川大学华西医院' COMPANY_NAME, '导医' JOB_NAME, 'CANDIDATE_DECLINED' stage, 19 days_ago UNION ALL
    SELECT 'dengnan@163.com' EMAIL_KEY, '深圳迈瑞生物医疗电子股份有限公司' COMPANY_NAME, '护士长' JOB_NAME, 'COMPANY_REJECTED' stage, 18 days_ago UNION ALL
    SELECT 'hexi@foxmail.com' EMAIL_KEY, '上海联影医疗科技股份有限公司' COMPANY_NAME, '护士' JOB_NAME, 'APPLIED' stage, 17 days_ago UNION ALL
    SELECT 'qiaonan@126.com' EMAIL_KEY, '爱尔眼科医院集团股份有限公司' COMPANY_NAME, '导医' JOB_NAME, 'SCREENING' stage, 16 days_ago UNION ALL
    SELECT 'fanzhe@outlook.com' EMAIL_KEY, '无锡药明康德新药开发股份有限公司' COMPANY_NAME, '水利工程师' JOB_NAME, 'WRITTEN_TEST' stage, 15 days_ago UNION ALL
    SELECT 'sunqian@163.com' EMAIL_KEY, '隆基绿能科技股份有限公司' COMPANY_NAME, '光伏系统工程师' JOB_NAME, 'INTERVIEW_PENDING' stage, 14 days_ago UNION ALL
    SELECT 'jiangning@foxmail.com' EMAIL_KEY, '万华化学集团股份有限公司' COMPANY_NAME, '风电/光伏运维工程师' JOB_NAME, 'INTERVIEWING' stage, 13 days_ago UNION ALL
    SELECT 'luoyan@126.com' EMAIL_KEY, '中国石油化工股份有限公司' COMPANY_NAME, '水利工程师' JOB_NAME, 'OFFERED' stage, 12 days_ago UNION ALL
    SELECT 'xieyuan@outlook.com' EMAIL_KEY, '通威股份有限公司' COMPANY_NAME, '光伏系统工程师' JOB_NAME, 'HIRED' stage, 11 days_ago UNION ALL
    SELECT 'lin.yutong@outlook.com' EMAIL_KEY, '新东方教育科技集团有限公司' COMPANY_NAME, '家教' JOB_NAME, 'CANDIDATE_DECLINED' stage, 10 days_ago UNION ALL
    SELECT 'chenhaoran@163.com' EMAIL_KEY, '好未来教育集团' COMPANY_NAME, '教师' JOB_NAME, 'COMPANY_REJECTED' stage, 9 days_ago UNION ALL
    SELECT 'zhangxinyi@qq.com' EMAIL_KEY, '北京学而思教育科技有限公司' COMPANY_NAME, '英语教师' JOB_NAME, 'APPLIED' stage, 8 days_ago UNION ALL
    SELECT 'wangzihan@foxmail.com' EMAIL_KEY, '作业帮教育科技（北京）有限公司' COMPANY_NAME, '语文教师' JOB_NAME, 'SCREENING' stage, 7 days_ago UNION ALL
    SELECT 'liangshu@outlook.com' EMAIL_KEY, '北京猿力教育科技有限公司' COMPANY_NAME, '教务管理' JOB_NAME, 'WRITTEN_TEST' stage, 6 days_ago UNION ALL
    SELECT 'gaoyuan@126.com' EMAIL_KEY, '海底捞国际控股有限公司' COMPANY_NAME, '收银' JOB_NAME, 'INTERVIEW_PENDING' stage, 5 days_ago UNION ALL
    SELECT 'hanyue@qq.com' EMAIL_KEY, '顺丰速运有限公司' COMPANY_NAME, '导购' JOB_NAME, 'INTERVIEWING' stage, 4 days_ago UNION ALL
    SELECT 'xumengyao@163.com' EMAIL_KEY, '上海盒马网络科技有限公司' COMPANY_NAME, '服务员' JOB_NAME, 'OFFERED' stage, 35 days_ago UNION ALL
    SELECT 'songjiale@outlook.com' EMAIL_KEY, '上海携程商务有限公司' COMPANY_NAME, '礼仪/迎宾/接待' JOB_NAME, 'HIRED' stage, 34 days_ago UNION ALL
    SELECT 'tangyi@foxmail.com' EMAIL_KEY, '锦江国际酒店（集团）股份有限公司' COMPANY_NAME, '酒店前台' JOB_NAME, 'CANDIDATE_DECLINED' stage, 33 days_ago UNION ALL
    SELECT 'zhoumin@126.com' EMAIL_KEY, '招商银行股份有限公司' COMPANY_NAME, '信贷专员' JOB_NAME, 'COMPANY_REJECTED' stage, 32 days_ago UNION ALL
    SELECT 'mawenjing@qq.com' EMAIL_KEY, '平安银行股份有限公司' COMPANY_NAME, '会计' JOB_NAME, 'APPLIED' stage, 31 days_ago UNION ALL
    SELECT 'yangfan@outlook.com' EMAIL_KEY, '中国工商银行股份有限公司' COMPANY_NAME, '总账会计' JOB_NAME, 'SCREENING' stage, 30 days_ago UNION ALL
    SELECT 'luqing@163.com' EMAIL_KEY, '中国平安保险（集团）股份有限公司' COMPANY_NAME, '成本会计' JOB_NAME, 'WRITTEN_TEST' stage, 29 days_ago UNION ALL
    SELECT 'zhengke@foxmail.com' EMAIL_KEY, '东方财富信息股份有限公司' COMPANY_NAME, '柜员' JOB_NAME, 'INTERVIEW_PENDING' stage, 28 days_ago UNION ALL
    SELECT 'caixiao@126.com' EMAIL_KEY, '比亚迪股份有限公司' COMPANY_NAME, '包装工' JOB_NAME, 'INTERVIEWING' stage, 27 days_ago UNION ALL
    SELECT 'pengrui@outlook.com' EMAIL_KEY, '宁德时代新能源科技股份有限公司' COMPANY_NAME, '学徒工' JOB_NAME, 'OFFERED' stage, 26 days_ago UNION ALL
    SELECT 'dengnan@163.com' EMAIL_KEY, '富士康工业互联网股份有限公司' COMPANY_NAME, '采购专员/助理' JOB_NAME, 'HIRED' stage, 25 days_ago UNION ALL
    SELECT 'hexi@foxmail.com' EMAIL_KEY, '珠海格力电器股份有限公司' COMPANY_NAME, '采购经理/主管' JOB_NAME, 'CANDIDATE_DECLINED' stage, 24 days_ago UNION ALL
    SELECT 'qiaonan@126.com' EMAIL_KEY, '美的集团股份有限公司' COMPANY_NAME, '采购工程师' JOB_NAME, 'COMPANY_REJECTED' stage, 23 days_ago UNION ALL
    SELECT 'fanzhe@outlook.com' EMAIL_KEY, '中建三局集团有限公司' COMPANY_NAME, '项目经理/主管' JOB_NAME, 'APPLIED' stage, 22 days_ago UNION ALL
    SELECT 'sunqian@163.com' EMAIL_KEY, '万科企业股份有限公司' COMPANY_NAME, '项目专员/助理' JOB_NAME, 'SCREENING' stage, 21 days_ago UNION ALL
    SELECT 'jiangning@foxmail.com' EMAIL_KEY, '德勤华永会计师事务所（特殊普通合伙）' COMPANY_NAME, '知识产权/专利/商标代理人' JOB_NAME, 'WRITTEN_TEST' stage, 20 days_ago UNION ALL
    SELECT 'luoyan@126.com' EMAIL_KEY, '北京外企人力资源服务有限公司' COMPANY_NAME, '项目申报专员' JOB_NAME, 'INTERVIEW_PENDING' stage, 19 days_ago UNION ALL
    SELECT 'xieyuan@outlook.com' EMAIL_KEY, '中国国际技术智力合作集团有限公司' COMPANY_NAME, '咨询项目管理' JOB_NAME, 'INTERVIEWING' stage, 18 days_ago UNION ALL
    SELECT 'xumengyao@163.com' EMAIL_KEY, '腾讯科技（深圳）有限公司' COMPANY_NAME, '后端开发' JOB_NAME, 'OFFERED' stage, 17 days_ago UNION ALL
    SELECT 'songjiale@outlook.com' EMAIL_KEY, '阿里巴巴（中国）有限公司' COMPANY_NAME, '前端开发' JOB_NAME, 'HIRED' stage, 16 days_ago UNION ALL
    SELECT 'tangyi@foxmail.com' EMAIL_KEY, '北京字节跳动科技有限公司' COMPANY_NAME, '算法工程师' JOB_NAME, 'CANDIDATE_DECLINED' stage, 15 days_ago UNION ALL
    SELECT 'zhoumin@126.com' EMAIL_KEY, '百度在线网络技术（北京）有限公司' COMPANY_NAME, 'AI工程师' JOB_NAME, 'COMPANY_REJECTED' stage, 14 days_ago UNION ALL
    SELECT 'mawenjing@qq.com' EMAIL_KEY, '北京京东世纪贸易有限公司' COMPANY_NAME, '产品经理' JOB_NAME, 'APPLIED' stage, 13 days_ago UNION ALL
    SELECT 'yangfan@outlook.com' EMAIL_KEY, '北京洛可可科技有限公司' COMPANY_NAME, '设计师助理' JOB_NAME, 'SCREENING' stage, 12 days_ago UNION ALL
    SELECT 'luqing@163.com' EMAIL_KEY, '北京站酷网络科技有限公司' COMPANY_NAME, '平面设计' JOB_NAME, 'WRITTEN_TEST' stage, 11 days_ago UNION ALL
    SELECT 'zhengke@foxmail.com' EMAIL_KEY, '汉仪字库科技股份有限公司' COMPANY_NAME, '美工' JOB_NAME, 'INTERVIEW_PENDING' stage, 10 days_ago UNION ALL
    SELECT 'caixiao@126.com' EMAIL_KEY, '深圳市嘉兰图设计股份有限公司' COMPANY_NAME, '设计师助理' JOB_NAME, 'INTERVIEWING' stage, 9 days_ago UNION ALL
    SELECT 'pengrui@outlook.com' EMAIL_KEY, '北京东道形象设计制作有限责任公司' COMPANY_NAME, '平面设计' JOB_NAME, 'OFFERED' stage, 8 days_ago UNION ALL
    SELECT 'dengnan@163.com' EMAIL_KEY, '分众传媒信息技术股份有限公司' COMPANY_NAME, '语音主播' JOB_NAME, 'HIRED' stage, 7 days_ago UNION ALL
    SELECT 'hexi@foxmail.com' EMAIL_KEY, '北京蓝色光标数据科技股份有限公司' COMPANY_NAME, '娱乐主播' JOB_NAME, 'CANDIDATE_DECLINED' stage, 6 days_ago UNION ALL
    SELECT 'qiaonan@126.com' EMAIL_KEY, '芒果超媒股份有限公司' COMPANY_NAME, '市场营销策划' JOB_NAME, 'COMPANY_REJECTED' stage, 5 days_ago UNION ALL
    SELECT 'fanzhe@outlook.com' EMAIL_KEY, '上海哔哩哔哩科技有限公司' COMPANY_NAME, '海外市场' JOB_NAME, 'APPLIED' stage, 4 days_ago UNION ALL
    SELECT 'sunqian@163.com' EMAIL_KEY, '东方甄选控股有限公司' COMPANY_NAME, '活动策划执行' JOB_NAME, 'SCREENING' stage, 35 days_ago UNION ALL
    SELECT 'jiangning@foxmail.com' EMAIL_KEY, '北京协和医院' COMPANY_NAME, '护士' JOB_NAME, 'WRITTEN_TEST' stage, 34 days_ago UNION ALL
    SELECT 'luoyan@126.com' EMAIL_KEY, '四川大学华西医院' COMPANY_NAME, '导医' JOB_NAME, 'INTERVIEW_PENDING' stage, 33 days_ago UNION ALL
    SELECT 'xieyuan@outlook.com' EMAIL_KEY, '深圳迈瑞生物医疗电子股份有限公司' COMPANY_NAME, '护士长' JOB_NAME, 'INTERVIEWING' stage, 32 days_ago UNION ALL
    SELECT 'lin.yutong@outlook.com' EMAIL_KEY, '上海联影医疗科技股份有限公司' COMPANY_NAME, '护士' JOB_NAME, 'OFFERED' stage, 31 days_ago UNION ALL
    SELECT 'chenhaoran@163.com' EMAIL_KEY, '爱尔眼科医院集团股份有限公司' COMPANY_NAME, '导医' JOB_NAME, 'HIRED' stage, 30 days_ago UNION ALL
    SELECT 'zhangxinyi@qq.com' EMAIL_KEY, '无锡药明康德新药开发股份有限公司' COMPANY_NAME, '水利工程师' JOB_NAME, 'CANDIDATE_DECLINED' stage, 29 days_ago UNION ALL
    SELECT 'wangzihan@foxmail.com' EMAIL_KEY, '隆基绿能科技股份有限公司' COMPANY_NAME, '光伏系统工程师' JOB_NAME, 'COMPANY_REJECTED' stage, 28 days_ago UNION ALL
    SELECT 'liangshu@outlook.com' EMAIL_KEY, '万华化学集团股份有限公司' COMPANY_NAME, '风电/光伏运维工程师' JOB_NAME, 'APPLIED' stage, 27 days_ago UNION ALL
    SELECT 'gaoyuan@126.com' EMAIL_KEY, '中国石油化工股份有限公司' COMPANY_NAME, '水利工程师' JOB_NAME, 'SCREENING' stage, 26 days_ago UNION ALL
    SELECT 'hanyue@qq.com' EMAIL_KEY, '通威股份有限公司' COMPANY_NAME, '光伏系统工程师' JOB_NAME, 'WRITTEN_TEST' stage, 25 days_ago UNION ALL
    SELECT 'xumengyao@163.com' EMAIL_KEY, '新东方教育科技集团有限公司' COMPANY_NAME, '语文教师' JOB_NAME, 'INTERVIEW_PENDING' stage, 24 days_ago UNION ALL
    SELECT 'songjiale@outlook.com' EMAIL_KEY, '好未来教育集团' COMPANY_NAME, '教务管理' JOB_NAME, 'INTERVIEWING' stage, 23 days_ago UNION ALL
    SELECT 'tangyi@foxmail.com' EMAIL_KEY, '北京学而思教育科技有限公司' COMPANY_NAME, '理科教师' JOB_NAME, 'OFFERED' stage, 22 days_ago UNION ALL
    SELECT 'zhoumin@126.com' EMAIL_KEY, '作业帮教育科技（北京）有限公司' COMPANY_NAME, '家教' JOB_NAME, 'HIRED' stage, 21 days_ago UNION ALL
    SELECT 'mawenjing@qq.com' EMAIL_KEY, '北京猿力教育科技有限公司' COMPANY_NAME, '教师' JOB_NAME, 'CANDIDATE_DECLINED' stage, 20 days_ago UNION ALL
    SELECT 'yangfan@outlook.com' EMAIL_KEY, '海底捞国际控股有限公司' COMPANY_NAME, '礼仪/迎宾/接待' JOB_NAME, 'COMPANY_REJECTED' stage, 19 days_ago UNION ALL
    SELECT 'luqing@163.com' EMAIL_KEY, '顺丰速运有限公司' COMPANY_NAME, '酒店前台' JOB_NAME, 'APPLIED' stage, 18 days_ago UNION ALL
    SELECT 'zhengke@foxmail.com' EMAIL_KEY, '上海盒马网络科技有限公司' COMPANY_NAME, '客房服务员' JOB_NAME, 'SCREENING' stage, 17 days_ago UNION ALL
    SELECT 'caixiao@126.com' EMAIL_KEY, '上海携程商务有限公司' COMPANY_NAME, '物流专员' JOB_NAME, 'WRITTEN_TEST' stage, 16 days_ago UNION ALL
    SELECT 'pengrui@outlook.com' EMAIL_KEY, '锦江国际酒店（集团）股份有限公司' COMPANY_NAME, '物流经理' JOB_NAME, 'INTERVIEW_PENDING' stage, 15 days_ago UNION ALL
    SELECT 'dengnan@163.com' EMAIL_KEY, '招商银行股份有限公司' COMPANY_NAME, '成本会计' JOB_NAME, 'INTERVIEWING' stage, 14 days_ago UNION ALL
    SELECT 'hexi@foxmail.com' EMAIL_KEY, '平安银行股份有限公司' COMPANY_NAME, '柜员' JOB_NAME, 'OFFERED' stage, 13 days_ago UNION ALL
    SELECT 'qiaonan@126.com' EMAIL_KEY, '中国工商银行股份有限公司' COMPANY_NAME, '银行大堂经理' JOB_NAME, 'HIRED' stage, 12 days_ago UNION ALL
    SELECT 'fanzhe@outlook.com' EMAIL_KEY, '中国平安保险（集团）股份有限公司' COMPANY_NAME, '信贷专员' JOB_NAME, 'CANDIDATE_DECLINED' stage, 11 days_ago UNION ALL
    SELECT 'sunqian@163.com' EMAIL_KEY, '东方财富信息股份有限公司' COMPANY_NAME, '会计' JOB_NAME, 'COMPANY_REJECTED' stage, 10 days_ago UNION ALL
    SELECT 'jiangning@foxmail.com' EMAIL_KEY, '比亚迪股份有限公司' COMPANY_NAME, '采购经理/主管' JOB_NAME, 'APPLIED' stage, 9 days_ago UNION ALL
    SELECT 'luoyan@126.com' EMAIL_KEY, '宁德时代新能源科技股份有限公司' COMPANY_NAME, '采购工程师' JOB_NAME, 'SCREENING' stage, 8 days_ago UNION ALL
    SELECT 'xieyuan@outlook.com' EMAIL_KEY, '富士康工业互联网股份有限公司' COMPANY_NAME, '电池工程师' JOB_NAME, 'WRITTEN_TEST' stage, 7 days_ago UNION ALL
    SELECT 'lin.yutong@outlook.com' EMAIL_KEY, '珠海格力电器股份有限公司' COMPANY_NAME, '电机工程师' JOB_NAME, 'INTERVIEW_PENDING' stage, 6 days_ago UNION ALL
    SELECT 'chenhaoran@163.com' EMAIL_KEY, '美的集团股份有限公司' COMPANY_NAME, '汽车项目管理' JOB_NAME, 'INTERVIEWING' stage, 5 days_ago UNION ALL
    SELECT 'zhangxinyi@qq.com' EMAIL_KEY, '中建三局集团有限公司' COMPANY_NAME, '项目申报专员' JOB_NAME, 'OFFERED' stage, 4 days_ago UNION ALL
    SELECT 'wangzihan@foxmail.com' EMAIL_KEY, '万科企业股份有限公司' COMPANY_NAME, '咨询项目管理' JOB_NAME, 'HIRED' stage, 35 days_ago UNION ALL
    SELECT 'liangshu@outlook.com' EMAIL_KEY, '德勤华永会计师事务所（特殊普通合伙）' COMPANY_NAME, '总裁/总经理/CEO' JOB_NAME, 'CANDIDATE_DECLINED' stage, 34 days_ago UNION ALL
    SELECT 'gaoyuan@126.com' EMAIL_KEY, '北京外企人力资源服务有限公司' COMPANY_NAME, '副总裁/副总经理/VP' JOB_NAME, 'COMPANY_REJECTED' stage, 33 days_ago UNION ALL
    SELECT 'hanyue@qq.com' EMAIL_KEY, '中国国际技术智力合作集团有限公司' COMPANY_NAME, '总助/CEO助理/董事长助理' JOB_NAME, 'APPLIED' stage, 32 days_ago
) seed JOIN tb_applicant a ON a.APPLICANT_EMAIL=seed.EMAIL_KEY JOIN tb_company c ON c.COMPANY_NAME=seed.COMPANY_NAME JOIN tb_job j ON j.COMPANY_ID=c.COMPANY_ID AND j.JOB_NAME=seed.JOB_NAME;

INSERT INTO recruitment_activity (apply_id, job_id, applicant_id, company_id, actor_user_id, activity_type, from_stage, to_stage, content, created_at) SELECT ja.APPLY_ID, ja.JOB_ID, ja.APPLICANT_ID, j.COMPANY_ID, NULL, 'APPLICATION_SUBMITTED', NULL, 'APPLIED', CONCAT('候选人投递了', j.JOB_NAME, '岗位，企业已收到简历。'), ja.APPLY_DATE FROM tb_jobapply ja JOIN tb_applicant a ON a.APPLICANT_ID=ja.APPLICANT_ID JOIN seed_applicant_email se ON se.email=a.APPLICANT_EMAIL JOIN tb_job j ON j.JOB_ID=ja.JOB_ID;
INSERT INTO recruitment_activity (apply_id, job_id, applicant_id, company_id, actor_user_id, activity_type, from_stage, to_stage, content, created_at) SELECT ja.APPLY_ID, ja.JOB_ID, ja.APPLICANT_ID, j.COMPANY_ID, NULL, 'STAGE_CHANGED', 'APPLIED', ja.RECRUITMENT_STAGE, ja.RECRUITER_REMARK, ja.STAGE_UPDATED_AT FROM tb_jobapply ja JOIN tb_applicant a ON a.APPLICANT_ID=ja.APPLICANT_ID JOIN seed_applicant_email se ON se.email=a.APPLICANT_EMAIL JOIN tb_job j ON j.JOB_ID=ja.JOB_ID WHERE ja.RECRUITMENT_STAGE <> 'APPLIED';

INSERT INTO recruitment_interview (apply_id, job_id, applicant_id, company_id, interview_title, interview_type, start_at, end_at, location, interviewer, status, feedback, score, created_by, created_at, updated_at, cancelled_at) SELECT ja.APPLY_ID, ja.JOB_ID, ja.APPLICANT_ID, j.COMPANY_ID, CONCAT(j.JOB_NAME, '一面沟通'), CASE WHEN ja.RECRUITMENT_STAGE='WRITTEN_TEST' THEN '笔试说明' ELSE '综合面试' END, DATE_ADD(ja.STAGE_UPDATED_AT, INTERVAL 2 DAY), DATE_ADD(ja.STAGE_UPDATED_AT, INTERVAL 2 DAY) + INTERVAL 1 HOUR, CONCAT(c.COMPANY_AREA, '会议室/线上会议'), '招聘负责人', CASE WHEN ja.RECRUITMENT_STAGE='CANDIDATE_DECLINED' THEN 'CANCELLED' WHEN ja.RECRUITMENT_STAGE IN ('INTERVIEWING','OFFERED','HIRED','COMPANY_REJECTED') THEN 'COMPLETED' ELSE 'SCHEDULED' END, CASE WHEN ja.RECRUITMENT_STAGE='CANDIDATE_DECLINED' THEN '候选人时间冲突取消面试' WHEN ja.RECRUITMENT_STAGE IN ('INTERVIEWING','OFFERED','HIRED') THEN '沟通表达清晰，岗位理解较好，建议进入下一步' WHEN ja.RECRUITMENT_STAGE='COMPANY_REJECTED' THEN '经验方向与岗位重点不完全匹配' ELSE NULL END, CASE WHEN ja.RECRUITMENT_STAGE IN ('INTERVIEWING','OFFERED','HIRED') THEN 86 WHEN ja.RECRUITMENT_STAGE='COMPANY_REJECTED' THEN 62 ELSE NULL END, NULL, DATE_SUB(ja.STAGE_UPDATED_AT, INTERVAL 1 DAY), NOW(), CASE WHEN ja.RECRUITMENT_STAGE='CANDIDATE_DECLINED' THEN ja.STAGE_UPDATED_AT ELSE NULL END FROM tb_jobapply ja JOIN tb_applicant a ON a.APPLICANT_ID=ja.APPLICANT_ID JOIN seed_applicant_email se ON se.email=a.APPLICANT_EMAIL JOIN tb_job j ON j.JOB_ID=ja.JOB_ID JOIN tb_company c ON c.COMPANY_ID=j.COMPANY_ID WHERE ja.RECRUITMENT_STAGE IN ('WRITTEN_TEST','INTERVIEW_PENDING','INTERVIEWING','OFFERED','HIRED','CANDIDATE_DECLINED','COMPANY_REJECTED');

INSERT INTO batch_application_task (user_id, resume_id, filter_plan_id, task_name, status, total_count, pending_count, success_count, failed_count, skipped_count, current_index, greeting_template_id, created_at, started_at, paused_at, finished_at, updated_at, version) SELECT a.APPLICANT_ID, r.BASICINFO_ID, p.id, seed.task_name, seed.status, seed.total_count, seed.pending_count, seed.success_count, seed.failed_count, seed.skipped_count, seed.current_index, gt.id, DATE_SUB(NOW(), INTERVAL seed.days_ago DAY), CASE WHEN seed.status IN ('RUNNING','PAUSED','COMPLETED','FAILED','CANCELLED') THEN DATE_SUB(NOW(), INTERVAL seed.days_ago DAY) ELSE NULL END, CASE WHEN seed.status='PAUSED' THEN DATE_SUB(NOW(), INTERVAL seed.days_ago - 1 DAY) ELSE NULL END, CASE WHEN seed.status IN ('COMPLETED','FAILED','CANCELLED') THEN DATE_SUB(NOW(), INTERVAL seed.days_ago - 2 DAY) ELSE NULL END, NOW(), seed.version FROM (
    SELECT 'lin.yutong@outlook.com' EMAIL_KEY, 'Java批量投递任务' task_name, 'CREATED' status, 5 total_count, 5 pending_count, 0 success_count, 0 failed_count, 0 skipped_count, 0 current_index, 20 days_ago, 0 version UNION ALL
    SELECT 'chenhaoran@163.com' EMAIL_KEY, '后端开发批量投递任务' task_name, 'READY' status, 5 total_count, 5 pending_count, 0 success_count, 0 failed_count, 0 skipped_count, 0 current_index, 21 days_ago, 1 version UNION ALL
    SELECT 'zhangxinyi@qq.com' EMAIL_KEY, '前端开发批量投递任务' task_name, 'RUNNING' status, 5 total_count, 2 pending_count, 2 success_count, 1 failed_count, 0 skipped_count, 3 current_index, 22 days_ago, 2 version UNION ALL
    SELECT 'wangzihan@foxmail.com' EMAIL_KEY, '算法工程师批量投递任务' task_name, 'PAUSED' status, 5 total_count, 0 pending_count, 0 success_count, 0 failed_count, 0 skipped_count, 0 current_index, 23 days_ago, 3 version UNION ALL
    SELECT 'liangshu@outlook.com' EMAIL_KEY, '产品经理批量投递任务' task_name, 'COMPLETED' status, 5 total_count, 0 pending_count, 4 success_count, 0 failed_count, 1 skipped_count, 5 current_index, 24 days_ago, 4 version UNION ALL
    SELECT 'gaoyuan@126.com' EMAIL_KEY, 'C/C++批量投递任务' task_name, 'FAILED' status, 5 total_count, 0 pending_count, 2 success_count, 2 failed_count, 0 skipped_count, 4 current_index, 25 days_ago, 5 version UNION ALL
    SELECT 'hanyue@qq.com' EMAIL_KEY, '英语教师批量投递任务' task_name, 'CANCELLED' status, 5 total_count, 0 pending_count, 1 success_count, 0 failed_count, 4 skipped_count, 5 current_index, 26 days_ago, 6 version
) seed JOIN tb_applicant a ON a.APPLICANT_EMAIL=seed.EMAIL_KEY JOIN tb_resume_basicinfo r ON r.APPLICANT_ID=a.APPLICANT_ID JOIN job_filter_plan p ON p.applicant_id=a.APPLICANT_ID JOIN application_greeting_template gt ON gt.user_id=a.APPLICANT_ID;

INSERT INTO batch_application_item (task_id, user_id, job_id, status, failure_reason, retry_count, application_id, created_at, processed_at, updated_at)
SELECT bat.id, bat.user_id, seed_job.JOB_ID, seed_item.status, seed_item.failure_reason, seed_item.retry_count,
       ja.APPLY_ID, bat.created_at,
       CASE WHEN seed_item.status IN ('SUCCESS','SKIPPED','FAILED') THEN DATE_ADD(bat.created_at, INTERVAL seed_item.slot HOUR) ELSE NULL END,
       NOW()
FROM batch_application_task bat
JOIN tb_applicant a ON a.APPLICANT_ID = bat.user_id
JOIN seed_applicant_email se ON se.email = a.APPLICANT_EMAIL
JOIN (
    SELECT 'PENDING' status, NULL failure_reason, 0 retry_count, 1 slot UNION ALL
    SELECT 'PROCESSING', NULL, 0, 2 UNION ALL
    SELECT 'SUCCESS', NULL, 0, 3 UNION ALL
    SELECT 'SKIPPED', '该职位已投递或不符合筛选条件', 0, 4 UNION ALL
    SELECT 'FAILED', '网络波动导致处理失败，可稍后重试', 1, 5
) seed_item
JOIN (
    SELECT ranked.JOB_ID, ranked.rn
    FROM (
        SELECT j2.JOB_ID, ROW_NUMBER() OVER (ORDER BY j2.JOB_ID) AS rn
        FROM tb_job j2
        JOIN tb_company c2 ON c2.COMPANY_ID = j2.COMPANY_ID
        WHERE c2.COMPANY_INDUSTRY IS NOT NULL
    ) ranked
    WHERE ranked.rn BETWEEN 1 AND 5
) seed_job ON seed_job.rn = seed_item.slot
LEFT JOIN tb_jobapply ja ON ja.APPLICANT_ID = bat.user_id AND ja.JOB_ID = seed_job.JOB_ID;
COMMIT;
