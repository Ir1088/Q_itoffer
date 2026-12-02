package com.edu.vo;

import java.util.ArrayList;
import java.util.List;

public class CompanyRecruitmentDashboardVO {
    private long totalApplications;
    private long activeJobs;
    private long pendingInterviews;
    private long hiredCount;
    private long rejectedCount;
    private int offerRate;
    private List<DashboardPointVO> stageDistribution = new ArrayList<>();
    private List<DashboardPointVO> jobDistribution = new ArrayList<>();
    private List<DashboardPointVO> sevenDayTrend = new ArrayList<>();

    public long getTotalApplications() { return totalApplications; }
    public void setTotalApplications(long totalApplications) { this.totalApplications = totalApplications; }
    public long getActiveJobs() { return activeJobs; }
    public void setActiveJobs(long activeJobs) { this.activeJobs = activeJobs; }
    public long getPendingInterviews() { return pendingInterviews; }
    public void setPendingInterviews(long pendingInterviews) { this.pendingInterviews = pendingInterviews; }
    public long getHiredCount() { return hiredCount; }
    public void setHiredCount(long hiredCount) { this.hiredCount = hiredCount; }
    public long getRejectedCount() { return rejectedCount; }
    public void setRejectedCount(long rejectedCount) { this.rejectedCount = rejectedCount; }
    public int getOfferRate() { return offerRate; }
    public void setOfferRate(int offerRate) { this.offerRate = offerRate; }
    public List<DashboardPointVO> getStageDistribution() { return stageDistribution; }
    public void setStageDistribution(List<DashboardPointVO> stageDistribution) { this.stageDistribution = stageDistribution; }
    public List<DashboardPointVO> getJobDistribution() { return jobDistribution; }
    public void setJobDistribution(List<DashboardPointVO> jobDistribution) { this.jobDistribution = jobDistribution; }
    public List<DashboardPointVO> getSevenDayTrend() { return sevenDayTrend; }
    public void setSevenDayTrend(List<DashboardPointVO> sevenDayTrend) { this.sevenDayTrend = sevenDayTrend; }
}
