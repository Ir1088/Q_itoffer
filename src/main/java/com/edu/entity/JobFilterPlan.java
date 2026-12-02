package com.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

@TableName("job_filter_plan")
@Data
public class JobFilterPlan {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    @TableField("applicant_id")
    private Integer applicantId;
    @TableField("plan_name")
    private String planName;
    @TableField("target_city")
    private String targetCity;
    @TableField("job_name_include")
    private String jobNameInclude;
    @TableField("job_name_exclude")
    private String jobNameExclude;
    @TableField("company_name_include")
    private String companyNameInclude;
    @TableField("company_name_exclude")
    private String companyNameExclude;
    @TableField("job_desc_exclude")
    private String jobDescExclude;
    @TableField("salary_min")
    private Integer salaryMin;
    @TableField("salary_max")
    private Integer salaryMax;
    @TableField("company_size_min")
    private Integer companySizeMin;
    @TableField("company_size_max")
    private Integer companySizeMax;
    @TableField("education_requirement")
    private String educationRequirement;
    @TableField("work_experience")
    private String workExperience;
    @TableField("industry")
    private String industry;
    @TableField("job_category")
    private String jobCategory;
    @TableField("exclude_outsource")
    private Boolean excludeOutsource;
    @TableField("exclude_agency")
    private Boolean excludeAgency;
    @TableField("active_company_only")
    private Boolean activeCompanyOnly;
    @TableField("default_plan")
    private Boolean defaultPlan;
    @TableField("enabled")
    private Boolean enabled;
    @TableField("created_at")
    private Date createdAt;
    @TableField("updated_at")
    private Date updatedAt;
    @TableField("version")
    private Integer version;
}
