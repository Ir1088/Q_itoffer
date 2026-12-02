-- Allow enterprise administrators to use the talent pool under Enterprise Job Management.
-- Safe to run repeatedly on MySQL 8.x.

START TRANSACTION;

INSERT INTO sys_permission (perm_code, perm_name, description)
VALUES ('TALENT_POOL_MANAGE', '管理企业人才库', '查看和维护本企业人才库候选人')
ON DUPLICATE KEY UPDATE
    perm_name = VALUES(perm_name),
    description = VALUES(description);

INSERT INTO sys_role_permission (role_id, perm_id)
SELECT r.id, p.id
FROM sys_role r
JOIN sys_permission p ON p.perm_code = 'TALENT_POOL_MANAGE'
WHERE r.role_code = 'ENTERPRISE_ADMIN'
ON DUPLICATE KEY UPDATE role_id = VALUES(role_id);

COMMIT;
