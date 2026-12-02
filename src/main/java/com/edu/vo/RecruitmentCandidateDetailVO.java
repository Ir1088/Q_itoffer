package com.edu.vo;

import com.edu.entity.RecruitmentActivity;
import com.edu.entity.RecruitmentInterview;
import com.edu.entity.TbApplicant;
import com.edu.entity.TbCompany;
import com.edu.entity.TbJob;
import com.edu.entity.TbJobapply;
import com.edu.entity.TbResumeBasicinfo;
import com.edu.entity.TbResumeProjectExperience;
import com.edu.enums.RecruitmentStage;
import java.util.ArrayList;
import java.util.List;

public class RecruitmentCandidateDetailVO {
    private TbJobapply application;
    private TbJob job;
    private TbCompany company;
    private TbApplicant applicant;
    private TbResumeBasicinfo resume;
    private List<TbResumeProjectExperience> projects = new ArrayList<>();
    private List<RecruitmentActivity> activities = new ArrayList<>();
    private List<RecruitmentInterview> interviews = new ArrayList<>();
    private RecruitmentStage stage;

    public TbJobapply getApplication() { return application; }
    public void setApplication(TbJobapply application) { this.application = application; }
    public TbJob getJob() { return job; }
    public void setJob(TbJob job) { this.job = job; }
    public TbCompany getCompany() { return company; }
    public void setCompany(TbCompany company) { this.company = company; }
    public TbApplicant getApplicant() { return applicant; }
    public void setApplicant(TbApplicant applicant) { this.applicant = applicant; }
    public TbResumeBasicinfo getResume() { return resume; }
    public void setResume(TbResumeBasicinfo resume) { this.resume = resume; }
    public List<TbResumeProjectExperience> getProjects() { return projects; }
    public void setProjects(List<TbResumeProjectExperience> projects) { this.projects = projects; }
    public List<RecruitmentActivity> getActivities() { return activities; }
    public void setActivities(List<RecruitmentActivity> activities) { this.activities = activities; }
    public List<RecruitmentInterview> getInterviews() { return interviews; }
    public void setInterviews(List<RecruitmentInterview> interviews) { this.interviews = interviews; }
    public RecruitmentStage getStage() { return stage; }
    public void setStage(RecruitmentStage stage) { this.stage = stage; }
}
