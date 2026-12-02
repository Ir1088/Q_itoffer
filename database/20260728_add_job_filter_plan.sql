-- Q-ITOffer job filter plans.
-- Idempotent migration for MySQL 8+.

CREATE TABLE IF NOT EXISTS job_filter_plan (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    applicant_id INT NOT NULL,
    plan_name VARCHAR(80) NOT NULL,
    target_city VARCHAR(80) NULL,
    job_name_include VARCHAR(500) NULL,
    job_name_exclude VARCHAR(500) NULL,
    company_name_include VARCHAR(500) NULL,
    company_name_exclude VARCHAR(500) NULL,
    job_desc_exclude VARCHAR(500) NULL,
    salary_min INT NULL,
    salary_max INT NULL,
    company_size_min INT NULL,
    company_size_max INT NULL,
    education_requirement VARCHAR(60) NULL,
    work_experience VARCHAR(60) NULL,
    industry VARCHAR(80) NULL,
    job_category VARCHAR(80) NULL,
    exclude_outsource TINYINT(1) NOT NULL DEFAULT 0,
    exclude_agency TINYINT(1) NOT NULL DEFAULT 0,
    active_company_only TINYINT(1) NOT NULL DEFAULT 0,
    default_plan TINYINT(1) NOT NULL DEFAULT 0,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_job_filter_plan_applicant
        FOREIGN KEY (applicant_id) REFERENCES tb_applicant (APPLICANT_ID),
    INDEX idx_job_filter_plan_applicant (applicant_id),
    INDEX idx_job_filter_plan_default (applicant_id, default_plan),
    INDEX idx_job_filter_plan_enabled (applicant_id, enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Rollback:
-- DROP TABLE IF EXISTS job_filter_plan;
