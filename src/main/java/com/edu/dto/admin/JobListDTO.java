package com.edu.dto.admin;

import java.util.Date;

/**
 * 职位列表DTO —— 包含企业名称和申请数统计
 */
public class JobListDTO {

    private Integer jobId;
    private Integer companyId;
    private String companyName;
    private String jobName;
    private Integer jobHiringnum;
    private Integer applyCount;
    private Date jobEndtime;
    private Integer jobState;
    private String jobSalary;
    private String jobArea;
    private String jobDesc;

    public Integer getJobId() {
        return jobId;
    }

    public void setJobId(Integer jobId) {
        this.jobId = jobId;
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public Integer getJobHiringnum() {
        return jobHiringnum;
    }

    public void setJobHiringnum(Integer jobHiringnum) {
        this.jobHiringnum = jobHiringnum;
    }

    public Integer getApplyCount() {
        return applyCount;
    }

    public void setApplyCount(Integer applyCount) {
        this.applyCount = applyCount;
    }

    public Date getJobEndtime() {
        return jobEndtime;
    }

    public void setJobEndtime(Date jobEndtime) {
        this.jobEndtime = jobEndtime;
    }

    public Integer getJobState() {
        return jobState;
    }

    public void setJobState(Integer jobState) {
        this.jobState = jobState;
    }

    public String getJobSalary() {
        return jobSalary;
    }

    public void setJobSalary(String jobSalary) {
        this.jobSalary = jobSalary;
    }

    public String getJobArea() {
        return jobArea;
    }

    public void setJobArea(String jobArea) {
        this.jobArea = jobArea;
    }

    public String getJobDesc() {
        return jobDesc;
    }

    public void setJobDesc(String jobDesc) {
        this.jobDesc = jobDesc;
    }
}
