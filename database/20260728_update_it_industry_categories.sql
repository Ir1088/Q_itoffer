-- Align portal industry and resume career categories with the IT-focused product positioning.

UPDATE tb_company
SET COMPANY_INDUSTRY = CASE
    WHEN COMPANY_INDUSTRY IN ('IT与互联网', '互联网/AI') THEN '软件开发'
    WHEN COMPANY_INDUSTRY = '智能制造' THEN '物联网/嵌入式'
    WHEN COMPANY_INDUSTRY = '金融服务' THEN '金融科技'
    WHEN COMPANY_INDUSTRY = '教育培训' THEN '企业服务/SaaS'
    WHEN COMPANY_INDUSTRY = '文化传媒' THEN '电商/互联网平台'
    WHEN COMPANY_INDUSTRY = '医疗健康' THEN '大数据'
    WHEN COMPANY_INDUSTRY = '化学与材料' THEN '芯片/半导体'
    WHEN COMPANY_INDUSTRY = '艺术与设计' THEN '游戏开发'
    WHEN COMPANY_INDUSTRY = '生活服务' THEN '云计算/DevOps'
    WHEN COMPANY_INDUSTRY = '其他行业' THEN '网络安全'
    WHEN COMPANY_INDUSTRY IS NULL OR COMPANY_INDUSTRY = '' THEN '软件开发'
    ELSE COMPANY_INDUSTRY
END;

UPDATE tb_resume_basicinfo
SET career_category = CASE
    WHEN career_category IN ('互联网/AI', '计算机与互联网') THEN '后端开发'
    WHEN career_category IN ('电子/电气/通信', '制造与工程', '技工/普工', '采购/贸易') THEN '硬件/嵌入式'
    WHEN career_category IN ('产品', '项目管理') THEN '产品/项目'
    WHEN career_category IN ('设计', '艺术与设计') THEN 'UI/UX设计'
    WHEN career_category IN ('客服/运营', '服务业', '物流/仓储/司机', '酒店/旅游') THEN '技术支持/实施'
    WHEN career_category IN ('金融', '金融与财会', '财务/审计/税务') THEN '数据开发/分析'
    WHEN career_category IN ('医疗健康', '医学与健康', '市场/公关/广告', '直播') THEN '算法/AI'
    WHEN career_category IN ('教育培训', '教育行业', '人力/行政/法务', '咨询/翻译/法律') THEN '测试/质量'
    WHEN career_category IN ('能源/环保/农业', '化学与材料', '房地产/建筑') THEN '运维/DevOps'
    WHEN career_category IS NULL OR career_category = '' THEN career_category
    ELSE career_category
END;

UPDATE job_filter_plan
SET industry = CASE
    WHEN industry IN ('IT与互联网', '互联网/AI') THEN '软件开发'
    WHEN industry = '智能制造' THEN '物联网/嵌入式'
    WHEN industry = '金融服务' THEN '金融科技'
    WHEN industry = '教育培训' THEN '企业服务/SaaS'
    WHEN industry = '文化传媒' THEN '电商/互联网平台'
    WHEN industry = '医疗健康' THEN '大数据'
    WHEN industry = '化学与材料' THEN '芯片/半导体'
    WHEN industry = '艺术与设计' THEN '游戏开发'
    WHEN industry = '生活服务' THEN '云计算/DevOps'
    WHEN industry = '其他行业' THEN '网络安全'
    WHEN industry IN ('产品', '项目管理') THEN '企业服务/SaaS'
    WHEN industry IN ('电子/电气/通信', '采购/贸易') THEN '物联网/嵌入式'
    WHEN industry IN ('设计') THEN '游戏开发'
    WHEN industry IN ('金融', '财务/审计/税务') THEN '金融科技'
    WHEN industry IN ('市场/公关/广告') THEN '电商/互联网平台'
    WHEN industry IN ('房地产/建筑', '人力/行政/法务') THEN '网络安全'
    WHEN industry IS NULL OR industry = '' THEN industry
    ELSE industry
END;

UPDATE job_filter_plan
SET job_category = CASE
    WHEN job_category IN ('互联网/AI', 'Java', '后端开发', 'C/C++', 'PHP') THEN '后端开发'
    WHEN job_category IN ('前端开发') THEN '前端开发'
    WHEN job_category IN ('算法工程师', 'AI工程师', '医疗健康', '市场/公关/广告', '直播') THEN '算法/AI'
    WHEN job_category IN ('电子/电气/通信', '技工/普工', '采购/贸易') THEN '硬件/嵌入式'
    WHEN job_category IN ('产品', '项目管理') THEN '产品/项目'
    WHEN job_category IN ('设计') THEN 'UI/UX设计'
    WHEN job_category IN ('客服/运营', '酒店/旅游', '物流/仓储/司机') THEN '技术支持/实施'
    WHEN job_category IN ('教育培训', '人力/行政/法务') THEN '测试/质量'
    WHEN job_category IN ('金融', '财务/审计/税务') THEN '数据开发/分析'
    WHEN job_category IN ('能源/环保/农业', '房地产/建筑') THEN '运维/DevOps'
    WHEN job_category IS NULL OR job_category = '' THEN job_category
    ELSE job_category
END;
