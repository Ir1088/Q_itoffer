-- RBAC permission seed data for Q-ITOffer admin module.
-- Permission URL supports Ant-style matching in RbacService, for example /admin/job/api/*.

INSERT INTO tb_permission (PERMISSION_ID, PERMISSION_NAME, PERMISSION_URL, REQUEST_MATHOD, PERMISSION_TYPE, PERMISSION_STATE) VALUES
(1, 'admin_home_root_view', '/admin', 'GET', 1, 1),
(2, 'admin_home_view', '/admin/home', 'GET', 1, 1),
(3, 'admin_dashboard_view', '/admin/dashboard', 'GET', 1, 1),
(4, 'admin_profile_view', '/admin/profile', 'GET', 1, 1),
(5, 'admin_profile_update', '/admin/profile/update', 'POST', 3, 1),
(10, 'company_list_view', '/admin/company/list', 'GET', 1, 1),
(11, 'company_self_view', '/admin/company', 'GET', 1, 1),
(12, 'company_image_upload', '/admin/company/image', 'POST', 3, 1),
(13, 'company_approve', '/admin/company/approve', 'POST', 3, 1),
(14, 'company_delete', '/admin/company/delete', 'POST', 3, 1),
(20, 'job_list_view', '/admin/job/list', 'GET', 1, 1),
(21, 'job_detail_api', '/admin/job/api/*', 'GET', 3, 1),
(22, 'job_create', '/admin/job/save', 'POST', 3, 1),
(23, 'job_update', '/admin/job/update', 'POST', 3, 1),
(24, 'job_delete', '/admin/job/delete', 'POST', 3, 1),
(25, 'job_toggle_state', '/admin/job/toggleState', 'POST', 3, 1),
(30, 'apply_list_view', '/admin/apply/list', 'GET', 1, 1),
(31, 'apply_delete', '/admin/apply/delete', 'POST', 3, 1),
(32, 'apply_resume_view', '/admin/apply/resume', 'GET', 1, 1),
(40, 'resume_list_view', '/admin/resume/list', 'GET', 1, 1),
(41, 'resume_detail_view', '/admin/resume/detail', 'GET', 3, 1),
(42, 'resume_delete', '/admin/resume/delete', 'POST', 3, 1),
(43, 'resume_batch_delete', '/admin/resume/batchDelete', 'POST', 3, 1),
(50, 'admin_user_list_view', '/admin/user/list', 'GET', 1, 1),
(51, 'admin_user_add_view', '/admin/user/add', 'GET', 1, 1),
(52, 'admin_user_create', '/admin/user/save', 'POST', 3, 1),
(53, 'admin_user_edit_view', '/admin/user/edit', 'GET', 1, 1),
(54, 'admin_user_update', '/admin/user/update', 'POST', 3, 1),
(55, 'admin_user_delete', '/admin/user/delete', 'POST', 3, 1),
(56, 'admin_user_toggle_state', '/admin/user/toggleState', 'POST', 3, 1),
(60, 'online_user_view', '/admin/online', 'GET', 1, 1),
(61, 'online_user_kick', '/admin/online/kick', 'GET', 3, 1),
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

INSERT INTO tb_role_permission (ROLE_ID, PERMISSION_ID)
SELECT 1, p.PERMISSION_ID FROM tb_permission p
ON DUPLICATE KEY UPDATE ROLE_ID = VALUES(ROLE_ID);

INSERT INTO tb_role_permission (ROLE_ID, PERMISSION_ID) VALUES
(2, 1), (2, 2), (2, 4), (2, 5), (2, 10), (2, 11), (2, 12),
(2, 20), (2, 21), (2, 22), (2, 23), (2, 24), (2, 25), (2, 30), (2, 31), (2, 32),
(2, 70), (2, 71), (2, 72), (2, 73), (2, 74), (2, 75), (2, 76), (2, 80), (2, 81),
(3, 1), (3, 2), (3, 4), (3, 5),
(3, 20), (3, 21), (3, 22), (3, 23), (3, 24), (3, 25), (3, 30), (3, 32),
(3, 70), (3, 71), (3, 76), (3, 80)
ON DUPLICATE KEY UPDATE ROLE_ID = VALUES(ROLE_ID);
