-- Sync historical applications to the regenerated active IT job catalog.
-- This keeps applicant/application records and moves stale applications to active jobs in the same company.

CREATE TABLE IF NOT EXISTS tb_jobapply_sync_backup_20260728 AS
SELECT ja.*
FROM tb_jobapply ja
JOIN tb_job j ON j.JOB_ID = ja.JOB_ID
JOIN tb_company c ON c.COMPANY_ID = j.COMPANY_ID
WHERE j.JOB_STATE <> 0
   OR c.COMPANY_STATE <> 1
   OR c.COMPANY_INDUSTRY NOT IN (
       '软件开发', '人工智能', '大数据', '云计算/DevOps', '网络安全', '芯片/半导体',
       '物联网/嵌入式', '游戏开发', '企业服务/SaaS', '金融科技', '电商/互联网平台', '通信/网络设备'
   );

DROP TEMPORARY TABLE IF EXISTS stale_application_map;
CREATE TEMPORARY TABLE stale_application_map AS
SELECT
    ja.APPLY_ID,
    ja.APPLICANT_ID,
    j.COMPANY_ID,
    ROW_NUMBER() OVER (
        PARTITION BY j.COMPANY_ID, ja.APPLICANT_ID
        ORDER BY ja.APPLY_ID
    ) AS applicant_seq
FROM tb_jobapply ja
JOIN tb_job j ON j.JOB_ID = ja.JOB_ID
JOIN tb_company c ON c.COMPANY_ID = j.COMPANY_ID
WHERE j.JOB_STATE <> 0
   OR c.COMPANY_STATE <> 1
   OR c.COMPANY_INDUSTRY NOT IN (
       '软件开发', '人工智能', '大数据', '云计算/DevOps', '网络安全', '芯片/半导体',
       '物联网/嵌入式', '游戏开发', '企业服务/SaaS', '金融科技', '电商/互联网平台', '通信/网络设备'
   );

DROP TEMPORARY TABLE IF EXISTS active_it_job_map;
CREATE TEMPORARY TABLE active_it_job_map AS
SELECT
    j.JOB_ID,
    j.COMPANY_ID,
    ROW_NUMBER() OVER (
        PARTITION BY j.COMPANY_ID
        ORDER BY j.JOB_ID
    ) AS job_seq,
    COUNT(*) OVER (
        PARTITION BY j.COMPANY_ID
    ) AS job_count
FROM tb_job j
JOIN tb_company c ON c.COMPANY_ID = j.COMPANY_ID
WHERE j.JOB_STATE = 0
  AND c.COMPANY_STATE = 1
  AND c.COMPANY_INDUSTRY IN (
      '软件开发', '人工智能', '大数据', '云计算/DevOps', '网络安全', '芯片/半导体',
      '物联网/嵌入式', '游戏开发', '企业服务/SaaS', '金融科技', '电商/互联网平台', '通信/网络设备'
  );

UPDATE tb_jobapply ja
JOIN stale_application_map stale ON stale.APPLY_ID = ja.APPLY_ID
JOIN active_it_job_map active
  ON active.COMPANY_ID = stale.COMPANY_ID
 AND active.job_seq = MOD(stale.applicant_seq - 1, active.job_count) + 1
SET ja.JOB_ID = active.JOB_ID,
    ja.APPLY_DATE = ja.APPLY_DATE;

UPDATE tb_jobapply ja
JOIN tb_jobapply_sync_backup_20260728 backup ON backup.APPLY_ID = ja.APPLY_ID
SET ja.APPLY_DATE = backup.APPLY_DATE;

UPDATE recruitment_activity activity
JOIN tb_jobapply ja ON ja.APPLY_ID = activity.apply_id
JOIN tb_job j ON j.JOB_ID = ja.JOB_ID
SET activity.job_id = ja.JOB_ID,
    activity.company_id = j.COMPANY_ID;

UPDATE recruitment_interview interview
JOIN tb_jobapply ja ON ja.APPLY_ID = interview.apply_id
JOIN tb_job j ON j.JOB_ID = ja.JOB_ID
SET interview.job_id = ja.JOB_ID,
    interview.company_id = j.COMPANY_ID;

DROP TEMPORARY TABLE IF EXISTS stale_application_map;
DROP TEMPORARY TABLE IF EXISTS active_it_job_map;
