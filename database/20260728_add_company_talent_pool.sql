-- Company talent pool module. Safe to run repeatedly on MySQL 8.x.

CREATE TABLE IF NOT EXISTS company_talent_pool (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    company_id INT NOT NULL,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(1000) NULL,
    pool_type VARCHAR(20) NOT NULL DEFAULT 'STATIC',
    rule_json TEXT NULL,
    created_by INT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    KEY idx_ctp_company_deleted (company_id, deleted),
    UNIQUE KEY uk_ctp_company_name_active (company_id, name, deleted),
    CONSTRAINT fk_ctp_company FOREIGN KEY (company_id) REFERENCES tb_company (COMPANY_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业人才库';

CREATE TABLE IF NOT EXISTS company_talent_pool_candidate (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    pool_id BIGINT NOT NULL,
    candidate_id INT NOT NULL,
    application_id INT NULL,
    company_id INT NOT NULL,
    added_by INT NULL,
    remark VARCHAR(1000) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    KEY idx_ctpc_company_candidate (company_id, candidate_id, deleted),
    KEY idx_ctpc_pool_deleted (pool_id, deleted),
    UNIQUE KEY uk_ctpc_pool_candidate_active (pool_id, candidate_id, deleted),
    CONSTRAINT fk_ctpc_pool FOREIGN KEY (pool_id) REFERENCES company_talent_pool (id),
    CONSTRAINT fk_ctpc_candidate FOREIGN KEY (candidate_id) REFERENCES tb_applicant (APPLICANT_ID),
    CONSTRAINT fk_ctpc_apply FOREIGN KEY (application_id) REFERENCES tb_jobapply (APPLY_ID),
    CONSTRAINT fk_ctpc_company FOREIGN KEY (company_id) REFERENCES tb_company (COMPANY_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业人才库候选人';

CREATE TABLE IF NOT EXISTS company_candidate_tag (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    company_id INT NOT NULL,
    name VARCHAR(60) NOT NULL,
    color VARCHAR(30) NOT NULL DEFAULT 'mint',
    created_by INT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    KEY idx_cct_company_deleted (company_id, deleted),
    UNIQUE KEY uk_cct_company_name_active (company_id, name, deleted),
    CONSTRAINT fk_cct_company FOREIGN KEY (company_id) REFERENCES tb_company (COMPANY_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业候选人标签';

CREATE TABLE IF NOT EXISTS company_candidate_tag_relation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    company_id INT NOT NULL,
    candidate_id INT NOT NULL,
    tag_id BIGINT NOT NULL,
    application_id INT NULL,
    created_by INT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    KEY idx_cctr_company_candidate (company_id, candidate_id, deleted),
    KEY idx_cctr_tag_deleted (tag_id, deleted),
    UNIQUE KEY uk_cctr_candidate_tag_active (company_id, candidate_id, tag_id, deleted),
    CONSTRAINT fk_cctr_company FOREIGN KEY (company_id) REFERENCES tb_company (COMPANY_ID),
    CONSTRAINT fk_cctr_candidate FOREIGN KEY (candidate_id) REFERENCES tb_applicant (APPLICANT_ID),
    CONSTRAINT fk_cctr_tag FOREIGN KEY (tag_id) REFERENCES company_candidate_tag (id),
    CONSTRAINT fk_cctr_apply FOREIGN KEY (application_id) REFERENCES tb_jobapply (APPLY_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业候选人标签关系';

CREATE TABLE IF NOT EXISTS company_candidate_saved_search (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    company_id INT NOT NULL,
    user_id INT NOT NULL,
    name VARCHAR(120) NOT NULL,
    search_conditions TEXT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    KEY idx_ccss_company_user (company_id, user_id, deleted),
    UNIQUE KEY uk_ccss_user_name_active (company_id, user_id, name, deleted),
    CONSTRAINT fk_ccss_company FOREIGN KEY (company_id) REFERENCES tb_company (COMPANY_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业候选人保存搜索';

CREATE TABLE IF NOT EXISTS company_job_invitation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    company_id INT NOT NULL,
    candidate_id INT NOT NULL,
    job_id INT NOT NULL,
    sender_user_id INT NULL,
    title VARCHAR(160) NOT NULL,
    content VARCHAR(1000) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    is_read TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    responded_at DATETIME NULL,
    KEY idx_cji_candidate_status (candidate_id, status),
    KEY idx_cji_company_candidate (company_id, candidate_id),
    CONSTRAINT fk_cji_company FOREIGN KEY (company_id) REFERENCES tb_company (COMPANY_ID),
    CONSTRAINT fk_cji_candidate FOREIGN KEY (candidate_id) REFERENCES tb_applicant (APPLICANT_ID),
    CONSTRAINT fk_cji_job FOREIGN KEY (job_id) REFERENCES tb_job (JOB_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业职位邀请';

-- Rollback reference:
-- DROP TABLE IF EXISTS company_job_invitation;
-- DROP TABLE IF EXISTS company_candidate_saved_search;
-- DROP TABLE IF EXISTS company_candidate_tag_relation;
-- DROP TABLE IF EXISTS company_candidate_tag;
-- DROP TABLE IF EXISTS company_talent_pool_candidate;
-- DROP TABLE IF EXISTS company_talent_pool;
