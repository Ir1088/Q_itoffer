ALTER TABLE tb_resume_basicinfo
    ADD COLUMN education_school VARCHAR(120) NULL AFTER job_experience,
    ADD COLUMN education_level VARCHAR(30) NULL AFTER education_school,
    ADD COLUMN education_major VARCHAR(100) NULL AFTER education_level,
    ADD COLUMN education_start DATE NULL AFTER education_major,
    ADD COLUMN education_end DATE NULL AFTER education_start,
    ADD COLUMN project_experience TEXT NULL AFTER education_end,
    ADD COLUMN resume_attachment VARCHAR(255) NULL AFTER project_experience,
    ADD COLUMN attachment_original_name VARCHAR(255) NULL AFTER resume_attachment;
