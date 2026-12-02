package com.edu.vo;

import java.util.List;

public class JobFilterResultVO {
    private long total;
    private int page;
    private int size;
    private List<JobSummary> jobs;

    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }
    public List<JobSummary> getJobs() { return jobs; }
    public void setJobs(List<JobSummary> jobs) { this.jobs = jobs; }

    public static class JobSummary {
        private Integer jobId;
        private String jobName;
        private String jobSalary;
        private String jobArea;
        private String jobDesc;
        private Integer companyId;
        private String companyName;
        private String companyArea;
        private String companySize;
        private String companyIndustry;

        public Integer getJobId() { return jobId; }
        public void setJobId(Integer jobId) { this.jobId = jobId; }
        public String getJobName() { return jobName; }
        public void setJobName(String jobName) { this.jobName = jobName; }
        public String getJobSalary() { return jobSalary; }
        public void setJobSalary(String jobSalary) { this.jobSalary = jobSalary; }
        public String getJobArea() { return jobArea; }
        public void setJobArea(String jobArea) { this.jobArea = jobArea; }
        public String getJobDesc() { return jobDesc; }
        public void setJobDesc(String jobDesc) { this.jobDesc = jobDesc; }
        public Integer getCompanyId() { return companyId; }
        public void setCompanyId(Integer companyId) { this.companyId = companyId; }
        public String getCompanyName() { return companyName; }
        public void setCompanyName(String companyName) { this.companyName = companyName; }
        public String getCompanyArea() { return companyArea; }
        public void setCompanyArea(String companyArea) { this.companyArea = companyArea; }
        public String getCompanySize() { return companySize; }
        public void setCompanySize(String companySize) { this.companySize = companySize; }
        public String getCompanyIndustry() { return companyIndustry; }
        public void setCompanyIndustry(String companyIndustry) { this.companyIndustry = companyIndustry; }
    }
}
