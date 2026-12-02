-- dialect: MySQL
-- 企业管理员与企业的归属关系。一个企业管理员只能维护其关联企业的图片。
ALTER TABLE tb_users
    ADD COLUMN company_id INT NULL AFTER user_role,
    ADD INDEX idx_users_company_id (company_id),
    ADD CONSTRAINT fk_users_company FOREIGN KEY (company_id) REFERENCES tb_company (company_id);

-- 迁移后请由系统管理员为已有企业管理员绑定企业，例如：
-- UPDATE tb_users SET company_id = 1 WHERE user_id = 2 AND user_role = 2;
