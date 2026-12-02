-- dialect: MySQL
ALTER TABLE tb_resume_basicinfo
    ADD COLUMN personal_advantage TEXT NULL AFTER career_category;
