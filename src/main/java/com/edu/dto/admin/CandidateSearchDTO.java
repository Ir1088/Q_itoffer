package com.edu.dto.admin;

public class CandidateSearchDTO {
    private Long poolId;
    private String keyword;
    private String educationLevel;
    private String city;
    private String major;
    private Long tagId;
    private String stage;
    private Integer page = 1;
    private Integer size = 12;

    public Long getPoolId() { return poolId; }
    public void setPoolId(Long poolId) { this.poolId = poolId; }
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public String getEducationLevel() { return educationLevel; }
    public void setEducationLevel(String educationLevel) { this.educationLevel = educationLevel; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }
    public Long getTagId() { return tagId; }
    public void setTagId(Long tagId) { this.tagId = tagId; }
    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }
    public Integer getPage() { return page == null || page < 1 ? 1 : page; }
    public void setPage(Integer page) { this.page = page; }
    public Integer getSize() { return size == null || size < 1 ? 12 : Math.min(size, 50); }
    public void setSize(Integer size) { this.size = size; }
}
