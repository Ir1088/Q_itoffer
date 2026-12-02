-- Q-ITOffer batch application tasks.
-- Idempotent migration for MySQL 8+.

CREATE TABLE IF NOT EXISTS batch_application_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    resume_id INT NOT NULL,
    filter_plan_id BIGINT NOT NULL,
    task_name VARCHAR(120) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'CREATED',
    total_count INT NOT NULL DEFAULT 0,
    pending_count INT NOT NULL DEFAULT 0,
    success_count INT NOT NULL DEFAULT 0,
    failed_count INT NOT NULL DEFAULT 0,
    skipped_count INT NOT NULL DEFAULT 0,
    current_index INT NOT NULL DEFAULT 0,
    greeting_template_id BIGINT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    started_at DATETIME NULL,
    paused_at DATETIME NULL,
    finished_at DATETIME NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_batch_task_user
        FOREIGN KEY (user_id) REFERENCES tb_applicant (APPLICANT_ID),
    CONSTRAINT fk_batch_task_resume
        FOREIGN KEY (resume_id) REFERENCES tb_resume_basicinfo (BASICINFO_ID),
    CONSTRAINT fk_batch_task_filter_plan
        FOREIGN KEY (filter_plan_id) REFERENCES job_filter_plan (id),
    INDEX idx_batch_task_user_created (user_id, created_at),
    INDEX idx_batch_task_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS batch_application_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id BIGINT NOT NULL,
    user_id INT NOT NULL,
    job_id INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    failure_reason VARCHAR(500) NULL,
    retry_count INT NOT NULL DEFAULT 0,
    application_id INT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    processed_at DATETIME NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_batch_item_task
        FOREIGN KEY (task_id) REFERENCES batch_application_task (id),
    CONSTRAINT fk_batch_item_user
        FOREIGN KEY (user_id) REFERENCES tb_applicant (APPLICANT_ID),
    CONSTRAINT fk_batch_item_job
        FOREIGN KEY (job_id) REFERENCES tb_job (JOB_ID),
    CONSTRAINT fk_batch_item_application
        FOREIGN KEY (application_id) REFERENCES tb_jobapply (APPLY_ID),
    UNIQUE KEY uk_batch_item_task_job (task_id, job_id),
    INDEX idx_batch_item_task_status (task_id, status),
    INDEX idx_batch_item_user_job (user_id, job_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET @jobapply_idx_exists = (
    SELECT COUNT(1)
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = 'tb_jobapply'
      AND index_name = 'uk_tb_jobapply_applicant_job'
);
SET @jobapply_dup_exists = (
    SELECT COUNT(1)
    FROM (
        SELECT APPLICANT_ID, JOB_ID, COUNT(*) c
        FROM tb_jobapply
        GROUP BY APPLICANT_ID, JOB_ID
        HAVING c > 1
    ) duplicated_apply
);
SET @jobapply_unique_sql = IF(
    @jobapply_idx_exists = 0 AND @jobapply_dup_exists = 0,
    'ALTER TABLE tb_jobapply ADD UNIQUE KEY uk_tb_jobapply_applicant_job (APPLICANT_ID, JOB_ID)',
    'SELECT ''skip uk_tb_jobapply_applicant_job'' AS message'
);
PREPARE jobapply_unique_stmt FROM @jobapply_unique_sql;
EXECUTE jobapply_unique_stmt;
DEALLOCATE PREPARE jobapply_unique_stmt;

-- Idempotency:
-- Existing single-application code checks tb_jobapply by APPLICANT_ID + JOB_ID before inserting.
-- The conditional unique index above adds database protection when there is no duplicated historical data.
-- batch_application_item also prevents duplicate job rows inside the same batch task.

-- Rollback:
-- DROP TABLE IF EXISTS batch_application_item;
-- DROP TABLE IF EXISTS batch_application_task;
