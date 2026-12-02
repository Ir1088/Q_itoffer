package com.edu.vo;

import com.edu.enums.RecruitmentStage;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class RecruitmentPipelineVO {
    private List<Column> columns = new ArrayList<>();
    private long totalCount;

    public List<Column> getColumns() { return columns; }
    public void setColumns(List<Column> columns) { this.columns = columns; }
    public long getTotalCount() { return totalCount; }
    public void setTotalCount(long totalCount) { this.totalCount = totalCount; }

    public static class Column {
        private RecruitmentStage stage;
        private List<Card> cards = new ArrayList<>();

        public RecruitmentStage getStage() { return stage; }
        public void setStage(RecruitmentStage stage) { this.stage = stage; }
        public List<Card> getCards() { return cards; }
        public void setCards(List<Card> cards) { this.cards = cards; }
    }

    public static class Card {
        private Integer applyId;
        private Integer jobId;
        private Integer applicantId;
        private String applicantName;
        private String applicantEmail;
        private String jobName;
        private String companyName;
        private String educationSchool;
        private String educationMajor;
        private RecruitmentStage stage;
        private Date applyDate;
        private Date stageUpdatedAt;

        public Integer getApplyId() { return applyId; }
        public void setApplyId(Integer applyId) { this.applyId = applyId; }
        public Integer getJobId() { return jobId; }
        public void setJobId(Integer jobId) { this.jobId = jobId; }
        public Integer getApplicantId() { return applicantId; }
        public void setApplicantId(Integer applicantId) { this.applicantId = applicantId; }
        public String getApplicantName() { return applicantName; }
        public void setApplicantName(String applicantName) { this.applicantName = applicantName; }
        public String getApplicantEmail() { return applicantEmail; }
        public void setApplicantEmail(String applicantEmail) { this.applicantEmail = applicantEmail; }
        public String getJobName() { return jobName; }
        public void setJobName(String jobName) { this.jobName = jobName; }
        public String getCompanyName() { return companyName; }
        public void setCompanyName(String companyName) { this.companyName = companyName; }
        public String getEducationSchool() { return educationSchool; }
        public void setEducationSchool(String educationSchool) { this.educationSchool = educationSchool; }
        public String getEducationMajor() { return educationMajor; }
        public void setEducationMajor(String educationMajor) { this.educationMajor = educationMajor; }
        public RecruitmentStage getStage() { return stage; }
        public void setStage(RecruitmentStage stage) { this.stage = stage; }
        public Date getApplyDate() { return applyDate; }
        public void setApplyDate(Date applyDate) { this.applyDate = applyDate; }
        public Date getStageUpdatedAt() { return stageUpdatedAt; }
        public void setStageUpdatedAt(Date stageUpdatedAt) { this.stageUpdatedAt = stageUpdatedAt; }
    }
}
