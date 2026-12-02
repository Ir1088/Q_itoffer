-- Recruitment pipeline first-phase migration for Q-ITOffer.
-- Idempotent: safe to run repeatedly on MySQL 8.x.

SET @schema_name := DATABASE();

SET @sql := (
    SELECT IF(
        COUNT(*) = 0,
        'ALTER TABLE tb_jobapply ADD COLUMN RECRUITMENT_STAGE VARCHAR(40) NULL COMMENT ''招聘流程阶段'' AFTER APPLY_GREETING',
        'SELECT ''skip RECRUITMENT_STAGE'' AS message'
    )
    FROM information_schema.columns
    WHERE table_schema = @schema_name
      AND table_name = 'tb_jobapply'
      AND column_name = 'RECRUITMENT_STAGE'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql := (
    SELECT IF(
        COUNT(*) = 0,
        'ALTER TABLE tb_jobapply ADD COLUMN STAGE_UPDATED_AT DATETIME NULL COMMENT ''阶段更新时间'' AFTER RECRUITMENT_STAGE',
        'SELECT ''skip STAGE_UPDATED_AT'' AS message'
    )
    FROM information_schema.columns
    WHERE table_schema = @schema_name
      AND table_name = 'tb_jobapply'
      AND column_name = 'STAGE_UPDATED_AT'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql := (
    SELECT IF(
        COUNT(*) = 0,
        'ALTER TABLE tb_jobapply ADD COLUMN RECRUITER_REMARK VARCHAR(1000) NULL COMMENT ''企业处理备注'' AFTER STAGE_UPDATED_AT',
        'SELECT ''skip RECRUITER_REMARK'' AS message'
    )
    FROM information_schema.columns
    WHERE table_schema = @schema_name
      AND table_name = 'tb_jobapply'
      AND column_name = 'RECRUITER_REMARK'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql := (
    SELECT IF(
        COUNT(*) = 0,
        'ALTER TABLE tb_jobapply ADD COLUMN PIPELINE_VERSION INT NOT NULL DEFAULT 0 COMMENT ''流程乐观锁版本'' AFTER RECRUITER_REMARK',
        'SELECT ''skip PIPELINE_VERSION'' AS message'
    )
    FROM information_schema.columns
    WHERE table_schema = @schema_name
      AND table_name = 'tb_jobapply'
      AND column_name = 'PIPELINE_VERSION'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE tb_jobapply
SET RECRUITMENT_STAGE = CASE APPLY_STATE
        WHEN 1 THEN 'SCREENING'
        WHEN 2 THEN 'OFFERED'
        WHEN 3 THEN 'COMPANY_REJECTED'
        ELSE 'APPLIED'
    END,
    STAGE_UPDATED_AT = COALESCE(STAGE_UPDATED_AT, APPLY_DATE, NOW())
WHERE RECRUITMENT_STAGE IS NULL OR RECRUITMENT_STAGE = '';

CREATE TABLE IF NOT EXISTS recruitment_activity (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    apply_id INT NOT NULL,
    job_id INT NOT NULL,
    applicant_id INT NOT NULL,
    company_id INT NOT NULL,
    actor_user_id INT NULL,
    activity_type VARCHAR(40) NOT NULL,
    from_stage VARCHAR(40) NULL,
    to_stage VARCHAR(40) NULL,
    content VARCHAR(1000) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_ra_apply_time (apply_id, created_at),
    KEY idx_ra_company_time (company_id, created_at),
    CONSTRAINT fk_ra_apply FOREIGN KEY (apply_id) REFERENCES tb_jobapply (APPLY_ID),
    CONSTRAINT fk_ra_job FOREIGN KEY (job_id) REFERENCES tb_job (JOB_ID),
    CONSTRAINT fk_ra_applicant FOREIGN KEY (applicant_id) REFERENCES tb_applicant (APPLICANT_ID),
    CONSTRAINT fk_ra_company FOREIGN KEY (company_id) REFERENCES tb_company (COMPANY_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招聘流程活动时间线';

CREATE TABLE IF NOT EXISTS recruitment_interview (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    apply_id INT NOT NULL,
    job_id INT NOT NULL,
    applicant_id INT NOT NULL,
    company_id INT NOT NULL,
    interview_title VARCHAR(120) NOT NULL,
    interview_type VARCHAR(40) NOT NULL,
    start_at DATETIME NOT NULL,
    end_at DATETIME NULL,
    location VARCHAR(255) NULL,
    interviewer VARCHAR(120) NULL,
    status VARCHAR(40) NOT NULL DEFAULT 'SCHEDULED',
    feedback VARCHAR(1000) NULL,
    score INT NULL,
    created_by INT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    cancelled_at DATETIME NULL,
    KEY idx_ri_apply_time (apply_id, start_at),
    KEY idx_ri_company_time (company_id, start_at),
    CONSTRAINT fk_ri_apply FOREIGN KEY (apply_id) REFERENCES tb_jobapply (APPLY_ID),
    CONSTRAINT fk_ri_job FOREIGN KEY (job_id) REFERENCES tb_job (JOB_ID),
    CONSTRAINT fk_ri_applicant FOREIGN KEY (applicant_id) REFERENCES tb_applicant (APPLICANT_ID),
    CONSTRAINT fk_ri_company FOREIGN KEY (company_id) REFERENCES tb_company (COMPANY_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招聘面试安排';

-- Rollback reference:
-- DROP TABLE IF EXISTS recruitment_interview;
-- DROP TABLE IF EXISTS recruitment_activity;
-- ALTER TABLE tb_jobapply DROP COLUMN PIPELINE_VERSION, DROP COLUMN RECRUITER_REMARK, DROP COLUMN STAGE_UPDATED_AT, DROP COLUMN RECRUITMENT_STAGE;
