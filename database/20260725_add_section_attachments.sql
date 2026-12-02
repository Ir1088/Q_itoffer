-- dialect: MySQL
ALTER TABLE tb_resume_basicinfo
    ADD COLUMN qualification_attachment VARCHAR(255) NULL AFTER project_experience,
    ADD COLUMN qualification_original_name VARCHAR(255) NULL AFTER qualification_attachment,
    ADD COLUMN training_attachment VARCHAR(255) NULL AFTER qualification_original_name,
    ADD COLUMN training_original_name VARCHAR(255) NULL AFTER training_attachment,
    ADD COLUMN skills_attachment VARCHAR(255) NULL AFTER training_original_name,
    ADD COLUMN skills_original_name VARCHAR(255) NULL AFTER skills_attachment;
