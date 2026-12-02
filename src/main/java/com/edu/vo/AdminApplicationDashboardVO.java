package com.edu.vo;

import java.util.List;

public class AdminApplicationDashboardVO {
    private long activeApplicantCount;
    private long activeCompanyCount;
    private int applicationSuccessRate;
    private long abnormalTaskCount;
    private List<DashboardPointVO> applicationTrend;
    private List<DashboardPointVO> hotJobKeywords;
    private List<DashboardPointVO> highFrequencyFailureReasons;

    public long getActiveApplicantCount() { return activeApplicantCount; }
    public void setActiveApplicantCount(long activeApplicantCount) { this.activeApplicantCount = activeApplicantCount; }
    public long getActiveCompanyCount() { return activeCompanyCount; }
    public void setActiveCompanyCount(long activeCompanyCount) { this.activeCompanyCount = activeCompanyCount; }
    public int getApplicationSuccessRate() { return applicationSuccessRate; }
    public void setApplicationSuccessRate(int applicationSuccessRate) { this.applicationSuccessRate = applicationSuccessRate; }
    public long getAbnormalTaskCount() { return abnormalTaskCount; }
    public void setAbnormalTaskCount(long abnormalTaskCount) { this.abnormalTaskCount = abnormalTaskCount; }
    public List<DashboardPointVO> getApplicationTrend() { return applicationTrend; }
    public void setApplicationTrend(List<DashboardPointVO> applicationTrend) { this.applicationTrend = applicationTrend; }
    public List<DashboardPointVO> getHotJobKeywords() { return hotJobKeywords; }
    public void setHotJobKeywords(List<DashboardPointVO> hotJobKeywords) { this.hotJobKeywords = hotJobKeywords; }
    public List<DashboardPointVO> getHighFrequencyFailureReasons() { return highFrequencyFailureReasons; }
    public void setHighFrequencyFailureReasons(List<DashboardPointVO> highFrequencyFailureReasons) { this.highFrequencyFailureReasons = highFrequencyFailureReasons; }
}
