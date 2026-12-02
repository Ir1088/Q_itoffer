package com.edu.dto;

public class JobFilterPlanCreateDTO {
    private String planName;
    private String targetCity;
    private String jobNameInclude;
    private String jobNameExclude;
    private String companyNameInclude;
    private String companyNameExclude;
    private String jobDescExclude;
    private Integer salaryMin;
    private Integer salaryMax;
    private Integer companySizeMin;
    private Integer companySizeMax;
    private String educationRequirement;
    private String workExperience;
    private String industry;
    private String jobCategory;
    private Boolean excludeOutsource;
    private Boolean excludeAgency;
    private Boolean activeCompanyOnly;
    private Boolean defaultPlan;
    private Boolean enabled;

    public String getPlanName() { return planName; }
    public void setPlanName(String planName) { this.planName = planName; }
    public String getTargetCity() { return targetCity; }
    public void setTargetCity(String targetCity) { this.targetCity = targetCity; }
    public String getJobNameInclude() { return jobNameInclude; }
    public void setJobNameInclude(String jobNameInclude) { this.jobNameInclude = jobNameInclude; }
    public String getJobNameExclude() { return jobNameExclude; }
    public void setJobNameExclude(String jobNameExclude) { this.jobNameExclude = jobNameExclude; }
    public String getCompanyNameInclude() { return companyNameInclude; }
    public void setCompanyNameInclude(String companyNameInclude) { this.companyNameInclude = companyNameInclude; }
    public String getCompanyNameExclude() { return companyNameExclude; }
    public void setCompanyNameExclude(String companyNameExclude) { this.companyNameExclude = companyNameExclude; }
    public String getJobDescExclude() { return jobDescExclude; }
    public void setJobDescExclude(String jobDescExclude) { this.jobDescExclude = jobDescExclude; }
    public Integer getSalaryMin() { return salaryMin; }
    public void setSalaryMin(Integer salaryMin) { this.salaryMin = salaryMin; }
    public Integer getSalaryMax() { return salaryMax; }
    public void setSalaryMax(Integer salaryMax) { this.salaryMax = salaryMax; }
    public Integer getCompanySizeMin() { return companySizeMin; }
    public void setCompanySizeMin(Integer companySizeMin) { this.companySizeMin = companySizeMin; }
    public Integer getCompanySizeMax() { return companySizeMax; }
    public void setCompanySizeMax(Integer companySizeMax) { this.companySizeMax = companySizeMax; }
    public String getEducationRequirement() { return educationRequirement; }
    public void setEducationRequirement(String educationRequirement) { this.educationRequirement = educationRequirement; }
    public String getWorkExperience() { return workExperience; }
    public void setWorkExperience(String workExperience) { this.workExperience = workExperience; }
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    public String getJobCategory() { return jobCategory; }
    public void setJobCategory(String jobCategory) { this.jobCategory = jobCategory; }
    public Boolean getExcludeOutsource() { return excludeOutsource; }
    public void setExcludeOutsource(Boolean excludeOutsource) { this.excludeOutsource = excludeOutsource; }
    public Boolean getExcludeAgency() { return excludeAgency; }
    public void setExcludeAgency(Boolean excludeAgency) { this.excludeAgency = excludeAgency; }
    public Boolean getActiveCompanyOnly() { return activeCompanyOnly; }
    public void setActiveCompanyOnly(Boolean activeCompanyOnly) { this.activeCompanyOnly = activeCompanyOnly; }
    public Boolean getDefaultPlan() { return defaultPlan; }
    public void setDefaultPlan(Boolean defaultPlan) { this.defaultPlan = defaultPlan; }
    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
}
