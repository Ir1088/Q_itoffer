-- Delete ended non-IT jobs and clear all resumes from resume management.
-- Backups are kept for traceability.

CREATE TABLE IF NOT EXISTS tb_job_deleted_backup_20260728 AS
SELECT j.*
FROM tb_job j
WHERE 1 = 0;

CREATE TABLE IF NOT EXISTS tb_jobapply_deleted_backup_20260728 AS
SELECT ja.*
FROM tb_jobapply ja
WHERE 1 = 0;

CREATE TABLE IF NOT EXISTS recruitment_activity_deleted_backup_20260728 AS
SELECT ra.*
FROM recruitment_activity ra
WHERE 1 = 0;

CREATE TABLE IF NOT EXISTS recruitment_interview_deleted_backup_20260728 AS
SELECT ri.*
FROM recruitment_interview ri
WHERE 1 = 0;

CREATE TABLE IF NOT EXISTS batch_application_item_deleted_backup_20260728 AS
SELECT item.*
FROM batch_application_item item
WHERE 1 = 0;

CREATE TABLE IF NOT EXISTS batch_application_task_resume_backup_20260728 AS
SELECT task.*
FROM batch_application_task task
WHERE 1 = 0;

CREATE TABLE IF NOT EXISTS tb_resume_basicinfo_deleted_backup_20260728 AS
SELECT resume.*
FROM tb_resume_basicinfo resume
WHERE 1 = 0;

CREATE TABLE IF NOT EXISTS tb_resume_project_experience_deleted_backup_20260728 AS
SELECT project.*
FROM tb_resume_project_experience project
WHERE 1 = 0;

DROP TEMPORARY TABLE IF EXISTS it_job_names;
CREATE TEMPORARY TABLE it_job_names (
    job_name VARCHAR(100) PRIMARY KEY
) ENGINE=Memory DEFAULT CHARSET=utf8mb4;

INSERT INTO it_job_names VALUES
('Java'),('C/C++'),('Go'),('Python'),('后端开发'),('前端开发'),
('算法工程师'),('AI工程师'),('机器学习'),('NLP'),('大模型应用'),
('数据开发'),('数据仓库'),('数据分析师'),('BI工程师'),('数据治理'),
('云平台工程师'),('DevOps工程师'),('SRE'),('运维开发'),('容器云'),
('安全工程师'),('攻防安全'),('安全运营'),('风控安全'),('合规安全'),
('芯片设计'),('验证工程师'),('版图工程师'),('EDA工程师'),('半导体工艺'),
('嵌入式软件工程师'),('硬件工程师'),('电子工程师'),('IoT平台'),('单片机开发'),
('Unity开发'),('游戏客户端'),('游戏服务端'),('游戏质量保障'),('技术美术'),
('SaaS产品经理'),('CRM实施'),('ERP顾问'),('售前工程师'),('技术支持'),
('支付开发'),('量化开发'),('风控模型'),('金融数据'),('区块链开发'),
('电商运营技术'),('推荐系统'),('搜索工程师'),('增长开发'),('平台产品'),
('通信算法'),('网络工程师'),('无线通信'),('5G工程师'),('网络设备研发'),
('Java后端开发工程师'),('Go服务端开发工程师'),('Python平台开发工程师'),
('前端开发工程师'),('C/C++基础软件工程师'),('机器学习算法工程师'),
('计算机视觉算法工程师'),('AI平台工程师'),('NLP算法工程师'),('大模型应用工程师'),
('数据开发工程师'),('实时数据工程师'),('云平台研发工程师'),('SRE稳定性工程师'),
('容器云工程师'),('安全研发工程师'),('云安全工程师'),('安全运营工程师'),
('数据安全工程师'),('设备自动化工程师'),('协议软件工程师'),('边缘计算工程师'),
('Android系统工程师'),('游戏服务端开发工程师'),('Unity客户端开发工程师'),
('游戏引擎工程师'),('SaaS后端开发工程师'),('客户成功技术顾问'),
('支付系统开发工程师'),('行情系统开发工程师'),('金融交易系统工程师'),
('金融数据工程师'),('电商平台后端工程师'),('通信算法工程师'),
('5G协议软件工程师'),('网络设备研发工程师'),('网络协议工程师'),('光通信软件工程师');

DROP TEMPORARY TABLE IF EXISTS jobs_to_delete;
CREATE TEMPORARY TABLE jobs_to_delete AS
SELECT j.JOB_ID
FROM tb_job j
LEFT JOIN it_job_names it ON it.job_name = j.JOB_NAME
WHERE j.JOB_STATE <> 0
  AND it.job_name IS NULL;

INSERT INTO batch_application_item_deleted_backup_20260728
SELECT item.*
FROM batch_application_item item
JOIN jobs_to_delete d ON d.JOB_ID = item.job_id
WHERE NOT EXISTS (
    SELECT 1 FROM batch_application_item_deleted_backup_20260728 backup WHERE backup.id = item.id
);

INSERT INTO recruitment_interview_deleted_backup_20260728
SELECT interview.*
FROM recruitment_interview interview
JOIN jobs_to_delete d ON d.JOB_ID = interview.job_id
WHERE NOT EXISTS (
    SELECT 1 FROM recruitment_interview_deleted_backup_20260728 backup WHERE backup.id = interview.id
);

INSERT INTO recruitment_activity_deleted_backup_20260728
SELECT activity.*
FROM recruitment_activity activity
JOIN jobs_to_delete d ON d.JOB_ID = activity.job_id
WHERE NOT EXISTS (
    SELECT 1 FROM recruitment_activity_deleted_backup_20260728 backup WHERE backup.id = activity.id
);

INSERT INTO tb_jobapply_deleted_backup_20260728
SELECT apply.*
FROM tb_jobapply apply
JOIN jobs_to_delete d ON d.JOB_ID = apply.JOB_ID
WHERE NOT EXISTS (
    SELECT 1 FROM tb_jobapply_deleted_backup_20260728 backup WHERE backup.APPLY_ID = apply.APPLY_ID
);

INSERT INTO tb_job_deleted_backup_20260728
SELECT job.*
FROM tb_job job
JOIN jobs_to_delete d ON d.JOB_ID = job.JOB_ID
WHERE NOT EXISTS (
    SELECT 1 FROM tb_job_deleted_backup_20260728 backup WHERE backup.JOB_ID = job.JOB_ID
);

DELETE item
FROM batch_application_item item
JOIN jobs_to_delete d ON d.JOB_ID = item.job_id;

DELETE interview
FROM recruitment_interview interview
JOIN jobs_to_delete d ON d.JOB_ID = interview.job_id;

DELETE activity
FROM recruitment_activity activity
JOIN jobs_to_delete d ON d.JOB_ID = activity.job_id;

DELETE apply
FROM tb_jobapply apply
JOIN jobs_to_delete d ON d.JOB_ID = apply.JOB_ID;

DELETE job
FROM tb_job job
JOIN jobs_to_delete d ON d.JOB_ID = job.JOB_ID;

DROP TEMPORARY TABLE IF EXISTS resumes_to_delete;
CREATE TEMPORARY TABLE resumes_to_delete AS
SELECT BASICINFO_ID
FROM tb_resume_basicinfo;

INSERT INTO batch_application_task_resume_backup_20260728
SELECT task.*
FROM batch_application_task task
JOIN resumes_to_delete d ON d.BASICINFO_ID = task.resume_id
WHERE NOT EXISTS (
    SELECT 1 FROM batch_application_task_resume_backup_20260728 backup WHERE backup.id = task.id
);

INSERT INTO batch_application_item_deleted_backup_20260728
SELECT item.*
FROM batch_application_item item
JOIN batch_application_task task ON task.id = item.task_id
JOIN resumes_to_delete d ON d.BASICINFO_ID = task.resume_id
WHERE NOT EXISTS (
    SELECT 1 FROM batch_application_item_deleted_backup_20260728 backup WHERE backup.id = item.id
);

INSERT INTO tb_resume_project_experience_deleted_backup_20260728
SELECT project.*
FROM tb_resume_project_experience project
JOIN resumes_to_delete d ON d.BASICINFO_ID = project.BASICINFO_ID
WHERE NOT EXISTS (
    SELECT 1 FROM tb_resume_project_experience_deleted_backup_20260728 backup WHERE backup.PROJECT_ID = project.PROJECT_ID
);

INSERT INTO tb_resume_basicinfo_deleted_backup_20260728
SELECT resume.*
FROM tb_resume_basicinfo resume
JOIN resumes_to_delete d ON d.BASICINFO_ID = resume.BASICINFO_ID
WHERE NOT EXISTS (
    SELECT 1 FROM tb_resume_basicinfo_deleted_backup_20260728 backup WHERE backup.BASICINFO_ID = resume.BASICINFO_ID
);

DELETE item
FROM batch_application_item item
JOIN batch_application_task task ON task.id = item.task_id
JOIN resumes_to_delete d ON d.BASICINFO_ID = task.resume_id;

DELETE task
FROM batch_application_task task
JOIN resumes_to_delete d ON d.BASICINFO_ID = task.resume_id;

DELETE project
FROM tb_resume_project_experience project
JOIN resumes_to_delete d ON d.BASICINFO_ID = project.BASICINFO_ID;

DELETE resume
FROM tb_resume_basicinfo resume
JOIN resumes_to_delete d ON d.BASICINFO_ID = resume.BASICINFO_ID;

DROP TEMPORARY TABLE IF EXISTS resumes_to_delete;
DROP TEMPORARY TABLE IF EXISTS jobs_to_delete;
DROP TEMPORARY TABLE IF EXISTS it_job_names;
