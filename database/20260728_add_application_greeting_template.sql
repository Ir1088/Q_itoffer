-- Q-ITOffer application greeting templates.
-- Repeatable migration for applicant-owned internal application greetings.

CREATE TABLE IF NOT EXISTS application_greeting_template (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    template_name VARCHAR(80) NOT NULL,
    content VARCHAR(1000) NOT NULL,
    is_default TINYINT(1) NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_greeting_template_applicant
        FOREIGN KEY (user_id) REFERENCES tb_applicant (APPLICANT_ID),
    KEY idx_greeting_template_user (user_id),
    KEY idx_greeting_template_default (user_id, is_default)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET @apply_greeting_exists = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'tb_jobapply'
      AND column_name = 'APPLY_GREETING'
);
SET @apply_greeting_sql = IF(
    @apply_greeting_exists = 0,
    'ALTER TABLE tb_jobapply ADD COLUMN APPLY_GREETING VARCHAR(1000) NULL AFTER APPLY_STATE',
    'SELECT ''skip APPLY_GREETING'' AS message'
);
PREPARE apply_greeting_stmt FROM @apply_greeting_sql;
EXECUTE apply_greeting_stmt;
DEALLOCATE PREPARE apply_greeting_stmt;

-- Rollback:
-- ALTER TABLE tb_jobapply DROP COLUMN APPLY_GREETING;
-- DROP TABLE IF EXISTS application_greeting_template;
