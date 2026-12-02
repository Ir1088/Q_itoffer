package com.edu.dto;

public class JobFilterExecuteDTO extends JobFilterPlanCreateDTO {
    private Long planId;
    private Integer page = 1;
    private Integer size = 20;
    private String keyword;

    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }
    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }
    public Integer getSize() { return size; }
    public void setSize(Integer size) { this.size = size; }
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
}
