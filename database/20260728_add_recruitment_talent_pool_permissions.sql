-- Add RBAC permissions for enterprise recruitment pipeline and talent pool pages.
-- Safe to run repeatedly on MySQL 8.x.

INSERT INTO tb_permission (PERMISSION_ID, PERMISSION_NAME, PERMISSION_URL, REQUEST_MATHOD, PERMISSION_TYPE, PERMISSION_STATE) VALUES
(32, 'apply_resume_view', '/admin/apply/resume', 'GET', 1, 1),
(70, 'recruitment_pipeline_view', '/admin/recruitment/pipeline', 'GET', 1, 1),
(71, 'recruitment_candidate_view', '/admin/recruitment/candidate', 'GET', 1, 1),
(72, 'recruitment_stage_update', '/admin/recruitment/stage', 'POST', 3, 1),
(73, 'recruitment_interview_schedule', '/admin/recruitment/interview/schedule', 'POST', 3, 1),
(74, 'recruitment_interview_cancel', '/admin/recruitment/interview/cancel', 'POST', 3, 1),
(75, 'recruitment_interview_feedback', '/admin/recruitment/interview/feedback', 'POST', 3, 1),
(76, 'recruitment_dashboard_view', '/admin/recruitment/dashboard', 'GET', 1, 1),
(80, 'talent_pool_view', '/admin/talent-pools', 'GET', 1, 1),
(81, 'talent_pool_actions', '/admin/talent-pools/**', 'POST', 3, 1)
ON DUPLICATE KEY UPDATE
PERMISSION_NAME = VALUES(PERMISSION_NAME),
PERMISSION_URL = VALUES(PERMISSION_URL),
REQUEST_MATHOD = VALUES(REQUEST_MATHOD),
PERMISSION_TYPE = VALUES(PERMISSION_TYPE),
PERMISSION_STATE = VALUES(PERMISSION_STATE);

INSERT INTO tb_role_permission (ROLE_ID, PERMISSION_ID) VALUES
(2, 32),
(2, 70), (2, 71), (2, 72), (2, 73), (2, 74), (2, 75), (2, 76), (2, 80), (2, 81),
(3, 32), (3, 70), (3, 71), (3, 76), (3, 80)
ON DUPLICATE KEY UPDATE ROLE_ID = VALUES(ROLE_ID);
