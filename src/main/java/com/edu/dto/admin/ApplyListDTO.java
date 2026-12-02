package com.edu.dto.admin;

import java.util.Date;

public class ApplyListDTO {

    private Integer applyId;
    private Integer jobId;
    private String jobName;
    private String companyName;
    private String companyIndustry;
    private Integer applicantId;
    private String applicantEmail;
    private Date applyDate;
    private Integer applyState;
    private String recruitmentStage;

    public Integer getApplyId() { return applyId; }
    public void setApplyId(Integer applyId) { this.applyId = applyId; }
    public Integer getJobId() { return jobId; }
    public void setJobId(Integer jobId) { this.jobId = jobId; }
    public String getJobName() { return jobName; }
    public void setJobName(String jobName) { this.jobName = jobName; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getCompanyIndustry() { return companyIndustry; }
    public void setCompanyIndustry(String companyIndustry) { this.companyIndustry = companyIndustry; }
    public Integer getApplicantId() { return applicantId; }
    public void setApplicantId(Integer applicantId) { this.applicantId = applicantId; }
    public String getApplicantEmail() { return applicantEmail; }
    public void setApplicantEmail(String applicantEmail) { this.applicantEmail = applicantEmail; }
    public Date getApplyDate() { return applyDate; }
    public void setApplyDate(Date applyDate) { this.applyDate = applyDate; }
    public Integer getApplyState() { return applyState; }
    public void setApplyState(Integer applyState) { this.applyState = applyState; }
    public String getRecruitmentStage() { return recruitmentStage; }
    public void setRecruitmentStage(String recruitmentStage) { this.recruitmentStage = recruitmentStage; }

    public String getStateText() {
        if (applyState == null) return "未知";
        return switch (applyState) {
            case 0 -> "待处理";
            case 1 -> "已查看";
            case 2 -> "已通过";
            case 3 -> "已拒绝";
            default -> "已处理";
        };
    }
}
