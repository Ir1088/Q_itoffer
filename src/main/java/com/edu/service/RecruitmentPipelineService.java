package com.edu.service;

import com.edu.enums.RecruitmentStage;
import com.edu.vo.CompanyRecruitmentDashboardVO;
import com.edu.vo.RecruitmentCandidateDetailVO;
import com.edu.vo.RecruitmentPipelineVO;
import java.util.Date;

public interface RecruitmentPipelineService {
    RecruitmentPipelineVO pipeline(Integer tenantCompanyId, String keyword);

    RecruitmentCandidateDetailVO detail(Integer applyId, Integer tenantCompanyId);

    void updateStage(Integer applyId, RecruitmentStage stage, String remark, Integer actorUserId, Integer tenantCompanyId);

    void scheduleInterview(Integer applyId, String title, String type, Date startAt, Date endAt,
                           String location, String interviewer, Integer actorUserId, Integer tenantCompanyId);

    void cancelInterview(Long interviewId, String reason, Integer actorUserId, Integer tenantCompanyId);

    void completeInterview(Long interviewId, Integer score, String feedback, Integer actorUserId, Integer tenantCompanyId);

    CompanyRecruitmentDashboardVO companyDashboard(Integer tenantCompanyId);
}
