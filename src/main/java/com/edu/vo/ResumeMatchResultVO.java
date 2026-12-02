package com.edu.vo;

import java.util.List;

public class ResumeMatchResultVO {
    private List<String> matchedSkills;
    private List<String> missingSkills;
    private List<String> recommendedSkills;
    private int matchRate;

    public List<String> getMatchedSkills() { return matchedSkills; }
    public void setMatchedSkills(List<String> matchedSkills) { this.matchedSkills = matchedSkills; }
    public List<String> getMissingSkills() { return missingSkills; }
    public void setMissingSkills(List<String> missingSkills) { this.missingSkills = missingSkills; }
    public List<String> getRecommendedSkills() { return recommendedSkills; }
    public void setRecommendedSkills(List<String> recommendedSkills) { this.recommendedSkills = recommendedSkills; }
    public int getMatchRate() { return matchRate; }
    public void setMatchRate(int matchRate) { this.matchRate = matchRate; }
}
