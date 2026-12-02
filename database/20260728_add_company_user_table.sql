-- dialect: MySQL
-- Ensure enterprise users can be resolved by recruitment pages.
-- Idempotent: safe to re-run.

CREATE TABLE IF NOT EXISTS tb_company_user (
    COMPANY_USER_ID INT NOT NULL AUTO_INCREMENT COMMENT 'primary key',
    COMPANY_ID INT NOT NULL COMMENT 'company id',
    USER_ID INT NOT NULL COMMENT 'user id',
    MEMBER_ROLE TINYINT NOT NULL COMMENT '1 company admin, 2 recruiter, 3 member',
    MEMBER_STATE TINYINT NOT NULL DEFAULT 1 COMMENT '1 active, 0 disabled',
    CREATE_TIME DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'created time',
    UPDATE_TIME DATETIME NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT 'updated time',
    PRIMARY KEY (COMPANY_USER_ID),
    UNIQUE KEY uk_company_user (COMPANY_ID, USER_ID),
    KEY idx_company_user_user_state (USER_ID, MEMBER_STATE),
    CONSTRAINT fk_company_user_company
        FOREIGN KEY (COMPANY_ID) REFERENCES tb_company (COMPANY_ID)
        ON DELETE CASCADE,
    CONSTRAINT fk_company_user_user
        FOREIGN KEY (USER_ID) REFERENCES tb_users (USER_ID)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='company user relation';

INSERT INTO tb_company_user (COMPANY_ID, USER_ID, MEMBER_ROLE, MEMBER_STATE, CREATE_TIME)
SELECT u.COMPANY_ID, u.USER_ID, 1, 1, NOW()
FROM tb_users u
WHERE u.USER_ROLE = 2
  AND u.COMPANY_ID IS NOT NULL
  AND u.COMPANY_ID > 0
  AND EXISTS (
      SELECT 1
      FROM tb_company c
      WHERE c.COMPANY_ID = u.COMPANY_ID
  )
  AND NOT EXISTS (
      SELECT 1
      FROM tb_company_user cu
      WHERE cu.COMPANY_ID = u.COMPANY_ID
        AND cu.USER_ID = u.USER_ID
  );

-- Verification:
-- SHOW TABLES LIKE 'tb_company_user';
-- SELECT * FROM tb_company_user;
--
-- Optional local test binding, choose the company you want this enterprise admin to manage:
-- UPDATE tb_users SET COMPANY_ID = 252 WHERE USER_ID = 1 AND USER_ROLE = 2;
-- INSERT INTO tb_company_user (COMPANY_ID, USER_ID, MEMBER_ROLE, MEMBER_STATE, CREATE_TIME)
-- VALUES (252, 1, 1, 1, NOW())
-- ON DUPLICATE KEY UPDATE MEMBER_STATE = 1, MEMBER_ROLE = 1, UPDATE_TIME = NOW();
