package com.edu.vo;

import java.util.List;

public class ApplicantJobDashboardVO {
    private long todayApplyCount;
    private long totalApplyCount;
    private long pendingCount;
    private long viewedCount;
    private long interviewInviteCount;
    private long rejectedCount;
    private int batchSuccessRate;
    private List<DashboardPointVO> sevenDayTrend;
    private List<DashboardPointVO> categoryDistribution;
    private List<DashboardPointVO> cityDistribution;
    private List<DashboardPointVO> filteredReasonDistribution;

    public long getTodayApplyCount() { return todayApplyCount; }
    public void setTodayApplyCount(long todayApplyCount) { this.todayApplyCount = todayApplyCount; }
    public long getTotalApplyCount() { return totalApplyCount; }
    public void setTotalApplyCount(long totalApplyCount) { this.totalApplyCount = totalApplyCount; }
    public long getPendingCount() { return pendingCount; }
    public void setPendingCount(long pendingCount) { this.pendingCount = pendingCount; }
    public long getViewedCount() { return viewedCount; }
    public void setViewedCount(long viewedCount) { this.viewedCount = viewedCount; }
    public long getInterviewInviteCount() { return interviewInviteCount; }
    public void setInterviewInviteCount(long interviewInviteCount) { this.interviewInviteCount = interviewInviteCount; }
    public long getRejectedCount() { return rejectedCount; }
    public void setRejectedCount(long rejectedCount) { this.rejectedCount = rejectedCount; }
    public int getBatchSuccessRate() { return batchSuccessRate; }
    public void setBatchSuccessRate(int batchSuccessRate) { this.batchSuccessRate = batchSuccessRate; }
    public List<DashboardPointVO> getSevenDayTrend() { return sevenDayTrend; }
    public void setSevenDayTrend(List<DashboardPointVO> sevenDayTrend) { this.sevenDayTrend = sevenDayTrend; }
    public List<DashboardPointVO> getCategoryDistribution() { return categoryDistribution; }
    public void setCategoryDistribution(List<DashboardPointVO> categoryDistribution) { this.categoryDistribution = categoryDistribution; }
    public List<DashboardPointVO> getCityDistribution() { return cityDistribution; }
    public void setCityDistribution(List<DashboardPointVO> cityDistribution) { this.cityDistribution = cityDistribution; }
    public List<DashboardPointVO> getFilteredReasonDistribution() { return filteredReasonDistribution; }
    public void setFilteredReasonDistribution(List<DashboardPointVO> filteredReasonDistribution) { this.filteredReasonDistribution = filteredReasonDistribution; }
}
