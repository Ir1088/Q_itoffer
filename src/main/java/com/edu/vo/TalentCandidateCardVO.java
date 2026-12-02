package com.edu.vo;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class TalentCandidateCardVO {
    private Integer candidateId;
    private Integer latestApplicationId;
    private String name;
    private String email;
    private String telephone;
    private String avatarUrl;
    private String school;
    private String major;
    private String educationLevel;
    private String city;
    private String advantage;
    private String latestJobName;
    private String latestStageLabel;
    private String latestStageCode;
    private Date latestApplyDate;
    private Date latestContactAt;
    private String poolNames;
    private String poolRemark;
    private List<CandidateTagVO> tags = new ArrayList<>();
    private JobMatchResultVO matchResult;

    public Integer getCandidateId() { return candidateId; }
    public void setCandidateId(Integer candidateId) { this.candidateId = candidateId; }
    public Integer getLatestApplicationId() { return latestApplicationId; }
    public void setLatestApplicationId(Integer latestApplicationId) { this.latestApplicationId = latestApplicationId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
    public String getSchool() { return school; }
    public void setSchool(String school) { this.school = school; }
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }
    public String getEducationLevel() { return educationLevel; }
    public void setEducationLevel(String educationLevel) { this.educationLevel = educationLevel; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getAdvantage() { return advantage; }
    public void setAdvantage(String advantage) { this.advantage = advantage; }
    public String getLatestJobName() { return latestJobName; }
    public void setLatestJobName(String latestJobName) { this.latestJobName = latestJobName; }
    public String getLatestStageLabel() { return latestStageLabel; }
    public void setLatestStageLabel(String latestStageLabel) { this.latestStageLabel = latestStageLabel; }
    public String getLatestStageCode() { return latestStageCode; }
    public void setLatestStageCode(String latestStageCode) { this.latestStageCode = latestStageCode; }
    public Date getLatestApplyDate() { return latestApplyDate; }
    public void setLatestApplyDate(Date latestApplyDate) { this.latestApplyDate = latestApplyDate; }
    public Date getLatestContactAt() { return latestContactAt; }
    public void setLatestContactAt(Date latestContactAt) { this.latestContactAt = latestContactAt; }
    public String getPoolNames() { return poolNames; }
    public void setPoolNames(String poolNames) { this.poolNames = poolNames; }
    public String getPoolRemark() { return poolRemark; }
    public void setPoolRemark(String poolRemark) { this.poolRemark = poolRemark; }
    public List<CandidateTagVO> getTags() { return tags; }
    public void setTags(List<CandidateTagVO> tags) { this.tags = tags; }
    public JobMatchResultVO getMatchResult() { return matchResult; }
    public void setMatchResult(JobMatchResultVO matchResult) { this.matchResult = matchResult; }
}
