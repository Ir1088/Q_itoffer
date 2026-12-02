-- dialect: MySQL
-- Tighten runtime RBAC after switching the application to sys_* tables.
-- Idempotent: safe to re-run.

START TRANSACTION;

INSERT INTO sys_permission (perm_code, perm_name, description)
VALUES ('TALENT_POOL_MANAGE', '管理企业人才库', '查看和维护本企业人才库候选人')
ON DUPLICATE KEY UPDATE
    perm_name = VALUES(perm_name),
    description = VALUES(description);

-- Enterprise admin: company/job management, own recruitment data, and own-company talent pool.
DELETE rp
FROM sys_role_permission rp
JOIN sys_role r ON r.id = rp.role_id
WHERE r.role_code = 'ENTERPRISE_ADMIN';

INSERT INTO sys_role_permission (role_id, perm_id)
SELECT r.id, p.id
FROM sys_role r
JOIN sys_permission p ON p.perm_code IN (
    'COMPANY_VIEW',
    'COMPANY_EDIT',
    'JOB_VIEW',
    'JOB_CREATE',
    'JOB_EDIT',
    'JOB_DELETE',
    'RESUME_VIEW_OWN',
    'INTERVIEW_INVITE',
    'CANDIDATE_COMMUNICATE',
    'TALENT_POOL_MANAGE'
)
WHERE r.role_code = 'ENTERPRISE_ADMIN'
ON DUPLICATE KEY UPDATE role_id = VALUES(role_id);

-- Enterprise HR: recruitment workflow and talent pool only. No job create/edit/delete/toggle.
DELETE rp
FROM sys_role_permission rp
JOIN sys_role r ON r.id = rp.role_id
WHERE r.role_code = 'ENTERPRISE_HR';

INSERT INTO sys_role_permission (role_id, perm_id)
SELECT r.id, p.id
FROM sys_role r
JOIN sys_permission p ON p.perm_code IN (
    'COMPANY_VIEW',
    'JOB_VIEW',
    'RESUME_VIEW_OWN',
    'INTERVIEW_INVITE',
    'CANDIDATE_COMMUNICATE',
    'TALENT_POOL_MANAGE'
)
WHERE r.role_code = 'ENTERPRISE_HR'
ON DUPLICATE KEY UPDATE role_id = VALUES(role_id);

-- Keep current local admin users consistent with the intended role model.
DELETE FROM sys_user_role
WHERE user_type = 'ADMIN'
  AND user_id IN (SELECT user_id FROM tb_users);

INSERT INTO sys_user_role (user_id, role_id, user_type)
SELECT u.USER_ID, r.id, 'ADMIN'
FROM tb_users u
JOIN sys_role r ON r.role_code = CASE
    WHEN u.USER_ROLE = 3 THEN 'SUPER_ADMIN'
    WHEN u.USER_ROLE = 2 THEN 'ENTERPRISE_ADMIN'
    ELSE NULL
END
WHERE u.USER_STATE = 0
  AND u.USER_ROLE IN (2, 3);

COMMIT;

-- Verification:
-- SELECT r.role_code, r.role_name, p.perm_code
-- FROM sys_role r
-- JOIN sys_role_permission rp ON rp.role_id = r.id
-- JOIN sys_permission p ON p.id = rp.perm_id
-- WHERE r.role_code IN ('ENTERPRISE_ADMIN', 'ENTERPRISE_HR')
-- ORDER BY r.id, p.id;
