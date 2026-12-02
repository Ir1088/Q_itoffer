create table if not exists remember_me_token
(
    id          bigint auto_increment
        primary key,
    token       varchar(64)                        not null,
    user_id     int                                not null,
    user_type   varchar(10)                        not null comment 'APPLICANT or ADMIN',
    expire_time datetime                           not null,
    create_time datetime default CURRENT_TIMESTAMP null,
    constraint idx_token
        unique (token)
);

create index idx_user_type
    on remember_me_token (user_id, user_type);

create table if not exists sys_permission
(
    id          int auto_increment
        primary key,
    perm_code   varchar(50)  not null comment '权限编码',
    perm_name   varchar(50)  not null comment '权限名称',
    description varchar(200) null comment '描述',
    constraint perm_code
        unique (perm_code)
);

create table if not exists sys_role
(
    id          int auto_increment
        primary key,
    role_code   varchar(30)                        not null comment '角色编码',
    role_name   varchar(30)                        not null comment '角色名称',
    description varchar(200)                       null comment '描述',
    sort_order  int      default 0                 null comment '排序',
    create_time datetime default CURRENT_TIMESTAMP null,
    constraint role_code
        unique (role_code)
);

create table if not exists sys_role_permission
(
    id      int auto_increment
        primary key,
    role_id int not null,
    perm_id int not null,
    constraint uk_role_perm
        unique (role_id, perm_id)
);

create table if not exists sys_user_role
(
    id          int auto_increment
        primary key,
    user_id     int                                not null comment '用户ID(tb_users.userId 或 tb_applicant.applicantId)',
    role_id     int                                not null comment '关联 sys_role.id',
    user_type   varchar(10)                        not null comment 'ADMIN 或 APPLICANT',
    create_time datetime default CURRENT_TIMESTAMP null,
    constraint uk_user_role
        unique (user_id, role_id, user_type)
);

create table if not exists tb_applicant
(
    APPLICANT_ID         int auto_increment
        primary key,
    APPLICANT_EMAIL      varchar(50)                         not null,
    APPLICANT_PWD        varchar(100)                        not null,
    APPLICANT_REGISTDATE timestamp default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP
);

create table if not exists application_greeting_template
(
    id            bigint auto_increment
        primary key,
    user_id       int                                  not null,
    template_name varchar(80)                          not null,
    content       varchar(1000)                        not null,
    is_default    tinyint(1) default 0                 not null,
    created_at    datetime   default CURRENT_TIMESTAMP not null,
    updated_at    datetime   default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    constraint fk_greeting_template_applicant
        foreign key (user_id) references tb_applicant (APPLICANT_ID)
)
    collate = utf8mb4_unicode_ci;

create index idx_greeting_template_default
    on application_greeting_template (user_id, is_default);

create index idx_greeting_template_user
    on application_greeting_template (user_id);

create table if not exists job_filter_plan
(
    id                    bigint auto_increment
        primary key,
    applicant_id          int                                  not null,
    plan_name             varchar(80)                          not null,
    target_city           varchar(80)                          null,
    job_name_include      varchar(500)                         null,
    job_name_exclude      varchar(500)                         null,
    company_name_include  varchar(500)                         null,
    company_name_exclude  varchar(500)                         null,
    job_desc_exclude      varchar(500)                         null,
    salary_min            int                                  null,
    salary_max            int                                  null,
    company_size_min      int                                  null,
    company_size_max      int                                  null,
    education_requirement varchar(60)                          null,
    work_experience       varchar(60)                          null,
    industry              varchar(80)                          null,
    job_category          varchar(80)                          null,
    exclude_outsource     tinyint(1) default 0                 not null,
    exclude_agency        tinyint(1) default 0                 not null,
    active_company_only   tinyint(1) default 0                 not null,
    default_plan          tinyint(1) default 0                 not null,
    enabled               tinyint(1) default 1                 not null,
    created_at            datetime   default CURRENT_TIMESTAMP not null,
    updated_at            datetime   default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    version               int        default 0                 not null,
    constraint fk_job_filter_plan_applicant
        foreign key (applicant_id) references tb_applicant (APPLICANT_ID)
)
    collate = utf8mb4_unicode_ci;

create index idx_job_filter_plan_applicant
    on job_filter_plan (applicant_id);

create index idx_job_filter_plan_default
    on job_filter_plan (applicant_id, default_plan);

create index idx_job_filter_plan_enabled
    on job_filter_plan (applicant_id, enabled);

create table if not exists tb_company
(
    COMPANY_ID       int auto_increment
        primary key,
    COMPANY_NAME     varchar(50)                        null,
    COMPANY_AREA     varchar(50)                        null,
    COMPANY_SIZE     varchar(50)                        null,
    COMPANY_TYPE     varchar(50)                        null,
    company_industry varchar(50)                        null comment '企业所属行业',
    COMPANY_BRIEF    varchar(2000)                      null,
    COMPANY_STATE    int                                null,
    COMPANY_SORT     int                                null,
    COMPANY_VIEWNUM  text                               null,
    COMPANY_PIC      varchar(255)                       null,
    CREATE_USER_ID   int                                null comment '企业创建用户ID',
    AUDIT_STATE      int      default 1                 not null comment '审核状态',
    AUDIT_REASON     varchar(255)                       null comment '审核原因',
    CREATE_TIME      datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    UPDATE_TIME      datetime                           null on update CURRENT_TIMESTAMP comment '更新时间'
);

create table if not exists tb_job
(
    JOB_ID         int auto_increment
        primary key,
    COMPANY_ID     int                                 not null,
    JOB_NAME       varchar(100)                        null,
    JOB_HIRINGNUM  int                                 null,
    JOB_SALARY     varchar(20)                         null,
    JOB_AREA       varchar(255)                        null,
    JOB_DESC       varchar(255)                        null,
    JOB_ENDTIME    timestamp default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    JOB_STATE      int                                 null,
    CREATE_USER_ID int                                 null comment '职位发布用户ID',
    CREATE_TIME    datetime  default CURRENT_TIMESTAMP not null comment '创建时间',
    UPDATE_TIME    datetime                            null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint tb_job_ibfk_1
        foreign key (COMPANY_ID) references tb_company (COMPANY_ID)
);

create index idx_company
    on tb_job (COMPANY_ID);

create table if not exists tb_jobapply
(
    APPLY_ID          int auto_increment
        primary key,
    JOB_ID            int                                 not null,
    APPLICANT_ID      int                                 not null,
    APPLY_DATE        timestamp default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    APPLY_STATE       int                                 null,
    APPLY_GREETING    varchar(1000)                       null,
    RECRUITMENT_STAGE varchar(40)                         null comment '招聘流程阶段',
    STAGE_UPDATED_AT  datetime                            null comment '阶段更新时间',
    RECRUITER_REMARK  varchar(1000)                       null comment '企业处理备注',
    PIPELINE_VERSION  int       default 0                 not null comment '流程乐观锁版本',
    constraint uk_tb_jobapply_applicant_job
        unique (APPLICANT_ID, JOB_ID),
    constraint tb_jobapply_ibfk_1
        foreign key (JOB_ID) references tb_job (JOB_ID),
    constraint tb_jobapply_ibfk_2
        foreign key (APPLICANT_ID) references tb_applicant (APPLICANT_ID)
);

create table if not exists recruitment_activity
(
    id            bigint auto_increment
        primary key,
    apply_id      int                                not null,
    job_id        int                                not null,
    applicant_id  int                                not null,
    company_id    int                                not null,
    actor_user_id int                                null,
    activity_type varchar(40)                        not null,
    from_stage    varchar(40)                        null,
    to_stage      varchar(40)                        null,
    content       varchar(1000)                      null,
    created_at    datetime default CURRENT_TIMESTAMP not null,
    constraint fk_ra_applicant
        foreign key (applicant_id) references tb_applicant (APPLICANT_ID),
    constraint fk_ra_apply
        foreign key (apply_id) references tb_jobapply (APPLY_ID),
    constraint fk_ra_company
        foreign key (company_id) references tb_company (COMPANY_ID),
    constraint fk_ra_job
        foreign key (job_id) references tb_job (JOB_ID)
)
    comment '招聘流程活动时间线';

create index idx_ra_apply_time
    on recruitment_activity (apply_id, created_at);

create index idx_ra_company_time
    on recruitment_activity (company_id, created_at);

create table if not exists recruitment_interview
(
    id              bigint auto_increment
        primary key,
    apply_id        int                                   not null,
    job_id          int                                   not null,
    applicant_id    int                                   not null,
    company_id      int                                   not null,
    interview_title varchar(120)                          not null,
    interview_type  varchar(40)                           not null,
    start_at        datetime                              not null,
    end_at          datetime                              null,
    location        varchar(255)                          null,
    interviewer     varchar(120)                          null,
    status          varchar(40) default 'SCHEDULED'       not null,
    feedback        varchar(1000)                         null,
    score           int                                   null,
    created_by      int                                   null,
    created_at      datetime    default CURRENT_TIMESTAMP not null,
    updated_at      datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    cancelled_at    datetime                              null,
    constraint fk_ri_applicant
        foreign key (applicant_id) references tb_applicant (APPLICANT_ID),
    constraint fk_ri_apply
        foreign key (apply_id) references tb_jobapply (APPLY_ID),
    constraint fk_ri_company
        foreign key (company_id) references tb_company (COMPANY_ID),
    constraint fk_ri_job
        foreign key (job_id) references tb_job (JOB_ID)
)
    comment '招聘面试安排';

create index idx_ri_apply_time
    on recruitment_interview (apply_id, start_at);

create index idx_ri_company_time
    on recruitment_interview (company_id, start_at);

create index idx_applicant
    on tb_jobapply (APPLICANT_ID);

create index idx_job
    on tb_jobapply (JOB_ID);

create table if not exists tb_permission
(
    PERMISSION_ID    int auto_increment comment '权限ID'
        primary key,
    PERMISSION_NAME  varchar(80)       not null comment '权限名称',
    PERMISSION_URL   varchar(200)      not null comment '权限对应路径',
    REQUEST_MATHOD   varchar(20)       null comment '请求方式，如GET、POST',
    PERMISSION_TYPE  tinyint           not null comment '权限类型：1菜单，2按钮，3接口',
    PERMISSION_STATE tinyint default 1 not null comment '权限状态：1启用，0禁用'
)
    comment '权限表';

create table if not exists tb_resume_basicinfo
(
    BASICINFO_ID                int auto_increment
        primary key,
    APPLICANT_ID                int                                 not null,
    REALNAME                    varchar(50)                         not null,
    GENDER                      varchar(50)                         not null,
    BIRTHDAY                    timestamp default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    CURRENT_LOC                 varchar(255)                        null,
    RESIDENT_LOC                varchar(255)                        null,
    TELEPHONE                   varchar(50)                         null,
    EMAIL                       varchar(50)                         null,
    JOB_INTENSION               varchar(50)                         null,
    career_category             varchar(50)                         null,
    personal_advantage          text                                null,
    JOB_EXPERIENCE              varchar(255)                        null,
    education_school            varchar(120)                        null,
    education_level             varchar(30)                         null,
    education_major             varchar(100)                        null,
    education_start             date                                null,
    education_end               date                                null,
    project_experience          text                                null,
    qualification_attachment    varchar(255)                        null,
    qualification_original_name varchar(255)                        null,
    training_attachment         varchar(255)                        null,
    training_original_name      varchar(255)                        null,
    skills_attachment           varchar(255)                        null,
    skills_original_name        varchar(255)                        null,
    resume_attachment           varchar(255)                        null,
    attachment_original_name    varchar(255)                        null,
    HEAD_SHOT                   varchar(255)                        null,
    constraint tb_resume_basicinfo_ibfk_1
        foreign key (APPLICANT_ID) references tb_applicant (APPLICANT_ID)
);

create table if not exists batch_application_task
(
    id                   bigint auto_increment
        primary key,
    user_id              int                                   not null,
    resume_id            int                                   not null,
    filter_plan_id       bigint                                not null,
    task_name            varchar(120)                          not null,
    status               varchar(20) default 'CREATED'         not null,
    total_count          int         default 0                 not null,
    pending_count        int         default 0                 not null,
    success_count        int         default 0                 not null,
    failed_count         int         default 0                 not null,
    skipped_count        int         default 0                 not null,
    current_index        int         default 0                 not null,
    greeting_template_id bigint                                null,
    created_at           datetime    default CURRENT_TIMESTAMP not null,
    started_at           datetime                              null,
    paused_at            datetime                              null,
    finished_at          datetime                              null,
    updated_at           datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    version              int         default 0                 not null,
    constraint fk_batch_task_filter_plan
        foreign key (filter_plan_id) references job_filter_plan (id),
    constraint fk_batch_task_resume
        foreign key (resume_id) references tb_resume_basicinfo (BASICINFO_ID),
    constraint fk_batch_task_user
        foreign key (user_id) references tb_applicant (APPLICANT_ID)
)
    collate = utf8mb4_unicode_ci;

create table if not exists batch_application_item
(
    id             bigint auto_increment
        primary key,
    task_id        bigint                                not null,
    user_id        int                                   not null,
    job_id         int                                   not null,
    status         varchar(20) default 'PENDING'         not null,
    failure_reason varchar(500)                          null,
    retry_count    int         default 0                 not null,
    application_id int                                   null,
    created_at     datetime    default CURRENT_TIMESTAMP not null,
    processed_at   datetime                              null,
    updated_at     datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    constraint uk_batch_item_task_job
        unique (task_id, job_id),
    constraint fk_batch_item_application
        foreign key (application_id) references tb_jobapply (APPLY_ID),
    constraint fk_batch_item_job
        foreign key (job_id) references tb_job (JOB_ID),
    constraint fk_batch_item_task
        foreign key (task_id) references batch_application_task (id),
    constraint fk_batch_item_user
        foreign key (user_id) references tb_applicant (APPLICANT_ID)
)
    collate = utf8mb4_unicode_ci;

create index idx_batch_item_task_status
    on batch_application_item (task_id, status);

create index idx_batch_item_user_job
    on batch_application_item (user_id, job_id);

create index idx_batch_task_status
    on batch_application_task (status);

create index idx_batch_task_user_created
    on batch_application_task (user_id, created_at);

create index idx_applicant2
    on tb_resume_basicinfo (APPLICANT_ID);

create table if not exists tb_resume_project_experience
(
    PROJECT_ID     int          not null
        primary key,
    BASICINFO_ID   int          null,
    PROJECT_NAME   varchar(50)  null,
    PROJECT_PERIOD varchar(50)  null,
    JOB_TITLE      varchar(50)  null,
    JOB_DESC       varchar(255) null,
    constraint tb_resume_project_experience_ibfk_1
        foreign key (BASICINFO_ID) references tb_resume_basicinfo (BASICINFO_ID)
);

create index idx_basic
    on tb_resume_project_experience (BASICINFO_ID);

create table if not exists tb_role
(
    ROLE_ID    int auto_increment comment '角色ID'
        primary key,
    ROLE_NAME  varchar(50)       not null comment '角色名称',
    ROLE_STATE tinyint default 1 not null comment '角色状态：1启用，0禁用'
)
    comment '角色表';

create table if not exists tb_role_permission
(
    ROLE_PERMISSION_ID int auto_increment comment '主键ID'
        primary key,
    ROLE_ID            int not null comment '角色ID',
    PERMISSION_ID      int not null comment '权限ID',
    constraint uk_role_permission
        unique (ROLE_ID, PERMISSION_ID)
)
    comment '角色权限关联表';

create table if not exists tb_user_role
(
    UER_ROLE_ID int auto_increment comment '主键ID'
        primary key,
    USER_ID     int not null comment '用户ID',
    ROLE_ID     int not null comment '角色ID',
    constraint uk_user_role
        unique (USER_ID, ROLE_ID)
)
    comment '用户角色关联表';

create table if not exists tb_users
(
    USER_ID       int auto_increment
        primary key,
    USER_LOGNAME  varchar(50)  not null,
    USER_PWD      varchar(100) not null,
    USER_REALNAME varchar(50)  not null,
    USER_EMAIL    varchar(50)  not null,
    USER_ROLE     int          not null,
    COMPANY_ID    int          null,
    USER_STATE    int          not null,
    constraint fk_users_company
        foreign key (COMPANY_ID) references tb_company (COMPANY_ID)
);

create table if not exists tb_company_user
(
    COMPANY_USER_ID int auto_increment comment 'primary key'
        primary key,
    COMPANY_ID      int                                not null comment 'company id',
    USER_ID         int                                not null comment 'user id',
    MEMBER_ROLE     tinyint                            not null comment '1 company admin, 2 recruiter, 3 member',
    MEMBER_STATE    tinyint  default 1                 not null comment '1 active, 0 disabled',
    CREATE_TIME     datetime default CURRENT_TIMESTAMP not null comment 'created time',
    UPDATE_TIME     datetime                           null on update CURRENT_TIMESTAMP comment 'updated time',
    constraint uk_company_user
        unique (COMPANY_ID, USER_ID),
    constraint fk_company_user_company
        foreign key (COMPANY_ID) references tb_company (COMPANY_ID)
            on delete cascade,
    constraint fk_company_user_user
        foreign key (USER_ID) references tb_users (USER_ID)
            on delete cascade
)
    comment 'company user relation' collate = utf8mb4_unicode_ci;

create index idx_company_user_user_state
    on tb_company_user (USER_ID, MEMBER_STATE);

create index idx_users_company_id
    on tb_users (COMPANY_ID);


