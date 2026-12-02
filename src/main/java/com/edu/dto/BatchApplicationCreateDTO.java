package com.edu.dto;

public class BatchApplicationCreateDTO {
    private Long filterPlanId;
    private Integer resumeId;
    private String taskName;
    private Long greetingTemplateId;

    public Long getFilterPlanId() { return filterPlanId; }
    public void setFilterPlanId(Long filterPlanId) { this.filterPlanId = filterPlanId; }
    public Integer getResumeId() { return resumeId; }
    public void setResumeId(Integer resumeId) { this.resumeId = resumeId; }
    public String getTaskName() { return taskName; }
    public void setTaskName(String taskName) { this.taskName = taskName; }
    public Long getGreetingTemplateId() { return greetingTemplateId; }
    public void setGreetingTemplateId(Long greetingTemplateId) { this.greetingTemplateId = greetingTemplateId; }
}
