ALTER TABLE tb_company
    ADD COLUMN company_industry VARCHAR(50) NOT NULL DEFAULT '其他行业' AFTER company_type;

ALTER TABLE tb_resume_basicinfo
    ADD COLUMN career_category VARCHAR(50) NULL AFTER job_intension;

UPDATE tb_company
SET company_industry = 'IT与互联网'
WHERE company_id IN (1, 2, 3);

UPDATE tb_resume_basicinfo
SET career_category = '计算机与互联网'
WHERE career_category IS NULL AND applicant_id IN (1, 2, 3);
