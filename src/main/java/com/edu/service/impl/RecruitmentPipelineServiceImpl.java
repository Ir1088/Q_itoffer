package com.edu.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.edu.entity.RecruitmentActivity;
import com.edu.entity.RecruitmentInterview;
import com.edu.entity.TbApplicant;
import com.edu.entity.TbCompany;
import com.edu.entity.TbJob;
import com.edu.entity.TbJobapply;
import com.edu.entity.TbResumeBasicinfo;
import com.edu.entity.TbResumeProjectExperience;
import com.edu.enums.RecruitmentStage;
import com.edu.service.RecruitmentActivityService;
import com.edu.service.RecruitmentInterviewService;
import com.edu.service.RecruitmentPipelineService;
import com.edu.service.TbApplicantService;
import com.edu.service.TbCompanyService;
import com.edu.service.TbJobService;
import com.edu.service.TbJobapplyService;
import com.edu.service.TbResumeBasicinfoService;
import com.edu.service.TbResumeProjectExperienceService;
import com.edu.vo.CompanyRecruitmentDashboardVO;
import com.edu.vo.DashboardPointVO;
import com.edu.vo.RecruitmentCandidateDetailVO;
import com.edu.vo.RecruitmentPipelineVO;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecruitmentPipelineServiceImpl implements RecruitmentPipelineService {
    private static final ZoneId ZONE = ZoneId.systemDefault();
    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("MM-dd");

    private final TbJobapplyService jobapplyService;
    private final TbJobService jobService;
    private final TbCompanyService companyService;
    private final TbApplicantService applicantService;
    private final TbResumeBasicinfoService resumeBasicinfoService;
    private final TbResumeProjectExperienceService projectExperienceService;
    private final RecruitmentActivityService activityService;
    private final RecruitmentInterviewService interviewService;

    public RecruitmentPipelineServiceImpl(TbJobapplyService jobapplyService,
                                          TbJobService jobService,
                                          TbCompanyService companyService,
                                          TbApplicantService applicantService,
                                          TbResumeBasicinfoService resumeBasicinfoService,
                                          TbResumeProjectExperienceService projectExperienceService,
                                          RecruitmentActivityService activityService,
                                          RecruitmentInterviewService interviewService) {
        this.jobapplyService = jobapplyService;
        this.jobService = jobService;
        this.companyService = companyService;
        this.applicantService = applicantService;
        this.resumeBasicinfoService = resumeBasicinfoService;
        this.projectExperienceService = projectExperienceService;
        this.activityService = activityService;
        this.interviewService = interviewService;
    }

    @Override
    public RecruitmentPipelineVO pipeline(Integer tenantCompanyId, String keyword) {
        PipelineData data = loadPipelineData(tenantCompanyId);
        String needle = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        Map<RecruitmentStage, List<RecruitmentPipelineVO.Card>> grouped = Arrays.stream(RecruitmentStage.values())
                .collect(Collectors.toMap(Function.identity(), stage -> new ArrayList<>(), (a, b) -> a, LinkedHashMap::new));

        for (TbJobapply apply : data.applications()) {
            TbJob job = data.jobs().get(apply.getJobId());
            TbCompany company = job == null ? null : data.companies().get(job.getCompanyId());
            TbApplicant applicant = data.applicants().get(apply.getApplicantId());
            TbResumeBasicinfo resume = data.resumes().get(apply.getApplicantId());
            if (!matches(needle, apply, job, company, applicant, resume)) {
                continue;
            }
            RecruitmentStage stage = stageOf(apply);
            grouped.computeIfAbsent(stage, ignored -> new ArrayList<>()).add(cardOf(apply, job, company, applicant, resume, stage));
        }

        RecruitmentPipelineVO vo = new RecruitmentPipelineVO();
        List<RecruitmentPipelineVO.Column> columns = grouped.entrySet().stream().map(entry -> {
            RecruitmentPipelineVO.Column column = new RecruitmentPipelineVO.Column();
            column.setStage(entry.getKey());
            column.setCards(entry.getValue());
            return column;
        }).toList();
        vo.setColumns(columns);
        vo.setTotalCount(columns.stream().mapToLong(column -> column.getCards().size()).sum());
        return vo;
    }

    @Override
    public RecruitmentCandidateDetailVO detail(Integer applyId, Integer tenantCompanyId) {
        TbJobapply apply = requireApplication(applyId, tenantCompanyId);
        TbJob job = requireJob(apply);
        TbResumeBasicinfo resume = resumeBasicinfoService.findByApplicantId(apply.getApplicantId());

        RecruitmentCandidateDetailVO vo = new RecruitmentCandidateDetailVO();
        vo.setApplication(apply);
        vo.setJob(job);
        vo.setCompany(job.getCompanyId() == null ? null : companyService.getById(job.getCompanyId()));
        vo.setApplicant(apply.getApplicantId() == null ? null : applicantService.getById(apply.getApplicantId()));
        vo.setResume(resume);
        vo.setStage(stageOf(apply));
        if (resume != null) {
            vo.setProjects(projectExperienceService.list(Wrappers.<TbResumeProjectExperience>lambdaQuery()
                    .eq(TbResumeProjectExperience::getBasicinfoId, resume.getBasicinfoId())
                    .orderByDesc(TbResumeProjectExperience::getProjectId)));
        }
        vo.setActivities(activityService.list(Wrappers.<RecruitmentActivity>lambdaQuery()
                .eq(RecruitmentActivity::getApplyId, applyId)
                .orderByDesc(RecruitmentActivity::getCreatedAt)));
        vo.setInterviews(interviewService.list(Wrappers.<RecruitmentInterview>lambdaQuery()
                .eq(RecruitmentInterview::getApplyId, applyId)
                .orderByDesc(RecruitmentInterview::getStartAt)));
        return vo;
    }

    @Override
    @Transactional
    public void updateStage(Integer applyId, RecruitmentStage stage, String remark, Integer actorUserId, Integer tenantCompanyId) {
        if (stage == null) {
            throw new IllegalArgumentException("请选择招聘阶段");
        }
        TbJobapply apply = requireApplication(applyId, tenantCompanyId);
        RecruitmentStage previous = stageOf(apply);
        apply.setRecruitmentStage(stage.getCode());
        apply.setApplyState(stage.toLegacyState());
        apply.setStageUpdatedAt(new Date());
        apply.setRecruiterRemark(limit(remark, 1000));
        apply.setPipelineVersion(apply.getPipelineVersion() == null ? 1 : apply.getPipelineVersion() + 1);
        jobapplyService.updateById(apply);
        addActivity(apply, actorUserId, "STAGE_CHANGED", previous, stage,
                "阶段调整为：" + stage.getLabel() + optionalRemark(remark));
    }

    @Override
    @Transactional
    public void scheduleInterview(Integer applyId, String title, String type, Date startAt, Date endAt,
                                  String location, String interviewer, Integer actorUserId, Integer tenantCompanyId) {
        TbJobapply apply = requireApplication(applyId, tenantCompanyId);
        if (startAt == null) {
            throw new IllegalArgumentException("请填写面试开始时间");
        }
        RecruitmentInterview interview = new RecruitmentInterview();
        interview.setApplyId(apply.getApplyId());
        interview.setApplicantId(apply.getApplicantId());
        interview.setJobId(apply.getJobId());
        interview.setCompanyId(requireJob(apply).getCompanyId());
        interview.setInterviewTitle(text(title, "面试安排"));
        interview.setInterviewType(text(type, "综合面试"));
        interview.setStartAt(startAt);
        interview.setEndAt(endAt);
        interview.setLocation(limit(location, 255));
        interview.setInterviewer(limit(interviewer, 120));
        interview.setStatus("SCHEDULED");
        interview.setCreatedBy(actorUserId);
        Date now = new Date();
        interview.setCreatedAt(now);
        interview.setUpdatedAt(now);
        interviewService.save(interview);
        updateStage(applyId, RecruitmentStage.INTERVIEW_PENDING, "已安排面试", actorUserId, tenantCompanyId);
        addActivity(apply, actorUserId, "INTERVIEW_CREATED", null, RecruitmentStage.INTERVIEW_PENDING,
                "安排面试：" + interview.getInterviewTitle());
    }

    @Override
    @Transactional
    public void cancelInterview(Long interviewId, String reason, Integer actorUserId, Integer tenantCompanyId) {
        RecruitmentInterview interview = requireInterview(interviewId, tenantCompanyId);
        interview.setStatus("CANCELLED");
        interview.setFeedback(limit(reason, 1000));
        interview.setCancelledAt(new Date());
        interviewService.updateById(interview);
        TbJobapply apply = requireApplication(interview.getApplyId(), tenantCompanyId);
        addActivity(apply, actorUserId, "INTERVIEW_CANCELLED", null, stageOf(apply),
                "取消面试" + optionalRemark(reason));
    }

    @Override
    @Transactional
    public void completeInterview(Long interviewId, Integer score, String feedback, Integer actorUserId, Integer tenantCompanyId) {
        RecruitmentInterview interview = requireInterview(interviewId, tenantCompanyId);
        if (score != null && (score < 0 || score > 100)) {
            throw new IllegalArgumentException("面试评分应在 0 到 100 之间");
        }
        interview.setStatus("COMPLETED");
        interview.setScore(score);
        interview.setFeedback(limit(feedback, 1000));
        interviewService.updateById(interview);
        TbJobapply apply = requireApplication(interview.getApplyId(), tenantCompanyId);
        updateStage(apply.getApplyId(), RecruitmentStage.INTERVIEWING, "面试反馈已记录", actorUserId, tenantCompanyId);
        addActivity(apply, actorUserId, "INTERVIEW_FEEDBACK", null, RecruitmentStage.INTERVIEWING,
                "记录面试反馈" + optionalRemark(feedback));
    }

    @Override
    public CompanyRecruitmentDashboardVO companyDashboard(Integer tenantCompanyId) {
        PipelineData data = loadPipelineData(tenantCompanyId);
        List<TbJobapply> applications = data.applications();
        CompanyRecruitmentDashboardVO vo = new CompanyRecruitmentDashboardVO();
        vo.setTotalApplications(applications.size());
        vo.setActiveJobs(data.jobs().values().stream().filter(job -> Integer.valueOf(0).equals(job.getJobState())).count());
        vo.setPendingInterviews(interviewService.count(Wrappers.<RecruitmentInterview>lambdaQuery()
                .eq(tenantCompanyId != null, RecruitmentInterview::getCompanyId, tenantCompanyId)
                .eq(RecruitmentInterview::getStatus, "SCHEDULED")));
        vo.setHiredCount(applications.stream().filter(apply -> stageOf(apply) == RecruitmentStage.HIRED).count());
        vo.setRejectedCount(applications.stream().filter(apply -> stageOf(apply) == RecruitmentStage.COMPANY_REJECTED).count());
        long offered = applications.stream().filter(apply -> {
            RecruitmentStage stage = stageOf(apply);
            return stage == RecruitmentStage.OFFERED || stage == RecruitmentStage.HIRED;
        }).count();
        vo.setOfferRate(applications.isEmpty() ? 0 : (int) Math.round(offered * 100.0 / applications.size()));
        vo.setStageDistribution(stageDistribution(applications));
        vo.setJobDistribution(jobDistribution(applications, data.jobs()));
        vo.setSevenDayTrend(sevenDayTrend(applications));
        return vo;
    }

    private PipelineData loadPipelineData(Integer tenantCompanyId) {
        List<TbJob> jobs = jobService.list(Wrappers.<TbJob>lambdaQuery()
                .eq(tenantCompanyId != null, TbJob::getCompanyId, tenantCompanyId));
        Map<Integer, TbJob> jobMap = jobs.stream().collect(Collectors.toMap(TbJob::getJobId, Function.identity(), (a, b) -> a));
        List<Integer> jobIds = jobMap.keySet().stream().toList();
        List<TbJobapply> applications = jobIds.isEmpty() ? List.of() : jobapplyService.list(Wrappers.<TbJobapply>lambdaQuery()
                .in(TbJobapply::getJobId, jobIds)
                .orderByDesc(TbJobapply::getStageUpdatedAt)
                .orderByDesc(TbJobapply::getApplyDate));
        List<Integer> applicantIds = applications.stream().map(TbJobapply::getApplicantId).filter(Objects::nonNull).distinct().toList();
        List<Integer> companyIds = jobs.stream().map(TbJob::getCompanyId).filter(Objects::nonNull).distinct().toList();
        Map<Integer, TbApplicant> applicants = applicantIds.isEmpty() ? Map.of() : applicantService.listByIds(applicantIds).stream()
                .collect(Collectors.toMap(TbApplicant::getApplicantId, Function.identity(), (a, b) -> a));
        Map<Integer, TbCompany> companies = companyIds.isEmpty() ? Map.of() : companyService.listByIds(companyIds).stream()
                .collect(Collectors.toMap(TbCompany::getCompanyId, Function.identity(), (a, b) -> a));
        Map<Integer, TbResumeBasicinfo> resumes = applicantIds.isEmpty() ? Map.of() : resumeBasicinfoService.list(Wrappers.<TbResumeBasicinfo>lambdaQuery()
                .in(TbResumeBasicinfo::getApplicantId, applicantIds)).stream()
                .collect(Collectors.toMap(TbResumeBasicinfo::getApplicantId, Function.identity(), (a, b) -> a));
        return new PipelineData(applications, jobMap, companies, applicants, resumes);
    }

    private TbJobapply requireApplication(Integer applyId, Integer tenantCompanyId) {
        TbJobapply apply = applyId == null ? null : jobapplyService.getById(applyId);
        if (apply == null) {
            throw new IllegalArgumentException("申请记录不存在");
        }
        TbJob job = requireJob(apply);
        if (tenantCompanyId != null && !tenantCompanyId.equals(job.getCompanyId())) {
            throw new IllegalArgumentException("无权操作该申请记录");
        }
        return apply;
    }

    private RecruitmentInterview requireInterview(Long interviewId, Integer tenantCompanyId) {
        RecruitmentInterview interview = interviewId == null ? null : interviewService.getById(interviewId);
        if (interview == null) {
            throw new IllegalArgumentException("面试记录不存在");
        }
        if (tenantCompanyId != null && !tenantCompanyId.equals(interview.getCompanyId())) {
            throw new IllegalArgumentException("无权操作该面试记录");
        }
        return interview;
    }

    private TbJob requireJob(TbJobapply apply) {
        TbJob job = apply.getJobId() == null ? null : jobService.getById(apply.getJobId());
        if (job == null) {
            throw new IllegalArgumentException("申请关联职位不存在");
        }
        return job;
    }

    private RecruitmentPipelineVO.Card cardOf(TbJobapply apply, TbJob job, TbCompany company,
                                              TbApplicant applicant, TbResumeBasicinfo resume, RecruitmentStage stage) {
        RecruitmentPipelineVO.Card card = new RecruitmentPipelineVO.Card();
        card.setApplyId(apply.getApplyId());
        card.setJobId(apply.getJobId());
        card.setApplicantId(apply.getApplicantId());
        card.setApplicantEmail(applicant == null ? "" : applicant.getApplicantEmail());
        card.setApplicantName(resume == null ? "未填写姓名" : text(resume.getRealname(), "未填写姓名"));
        card.setJobName(job == null ? "职位已删除" : job.getJobName());
        card.setCompanyName(company == null ? "" : company.getCompanyName());
        card.setEducationSchool(resume == null ? "" : resume.getEducationSchool());
        card.setEducationMajor(resume == null ? "" : resume.getEducationMajor());
        card.setStage(stage);
        card.setApplyDate(apply.getApplyDate());
        card.setStageUpdatedAt(apply.getStageUpdatedAt());
        return card;
    }

    private boolean matches(String needle, TbJobapply apply, TbJob job, TbCompany company, TbApplicant applicant, TbResumeBasicinfo resume) {
        if (needle == null || needle.isBlank()) {
            return true;
        }
        String joined = String.join(" ",
                value(job == null ? null : job.getJobName()),
                value(company == null ? null : company.getCompanyName()),
                value(applicant == null ? null : applicant.getApplicantEmail()),
                value(resume == null ? null : resume.getRealname()),
                value(resume == null ? null : resume.getEducationSchool()),
                value(resume == null ? null : resume.getEducationMajor()),
                value(apply.getRecruiterRemark()));
        return joined.toLowerCase(Locale.ROOT).contains(needle);
    }

    private void addActivity(TbJobapply apply, Integer actorUserId, String type, RecruitmentStage from, RecruitmentStage to, String content) {
        TbJob job = requireJob(apply);
        RecruitmentActivity activity = new RecruitmentActivity();
        activity.setApplyId(apply.getApplyId());
        activity.setApplicantId(apply.getApplicantId());
        activity.setJobId(apply.getJobId());
        activity.setCompanyId(job.getCompanyId());
        activity.setActorUserId(actorUserId);
        activity.setActivityType(type);
        activity.setFromStage(from == null ? null : from.getCode());
        activity.setToStage(to == null ? null : to.getCode());
        activity.setContent(limit(content, 1000));
        activity.setCreatedAt(new Date());
        activityService.save(activity);
    }

    private RecruitmentStage stageOf(TbJobapply apply) {
        if (apply == null) {
            return RecruitmentStage.APPLIED;
        }
        if (apply.getRecruitmentStage() != null && !apply.getRecruitmentStage().isBlank()) {
            return RecruitmentStage.fromCode(apply.getRecruitmentStage());
        }
        return RecruitmentStage.fromLegacyState(apply.getApplyState());
    }

    private List<DashboardPointVO> stageDistribution(List<TbJobapply> applications) {
        Map<String, Long> counts = applications.stream().collect(Collectors.groupingBy(apply -> stageOf(apply).getLabel(), Collectors.counting()));
        return topPoints(counts);
    }

    private List<DashboardPointVO> jobDistribution(List<TbJobapply> applications, Map<Integer, TbJob> jobs) {
        Map<String, Long> counts = applications.stream()
                .map(apply -> jobs.get(apply.getJobId()))
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(TbJob::getJobName, Collectors.counting()));
        return topPoints(counts);
    }

    private List<DashboardPointVO> sevenDayTrend(List<TbJobapply> applications) {
        LocalDate today = LocalDate.now(ZONE);
        Map<LocalDate, Long> counts = applications.stream()
                .filter(apply -> apply.getApplyDate() != null)
                .collect(Collectors.groupingBy(apply -> apply.getApplyDate().toInstant().atZone(ZONE).toLocalDate(), Collectors.counting()));
        return java.util.stream.IntStream.rangeClosed(0, 6)
                .mapToObj(offset -> today.minusDays(6L - offset))
                .map(day -> new DashboardPointVO(day.format(DAY_FORMAT), counts.getOrDefault(day, 0L), 0))
                .toList();
    }

    private List<DashboardPointVO> topPoints(Map<String, Long> counts) {
        long max = counts.values().stream().mapToLong(Long::longValue).max().orElse(0);
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(8)
                .map(entry -> new DashboardPointVO(entry.getKey(), entry.getValue(),
                        max == 0 ? 0 : Math.max(6, (int) Math.round(entry.getValue() * 100.0 / max))))
                .toList();
    }

    private String optionalRemark(String remark) {
        return remark == null || remark.isBlank() ? "" : "；备注：" + remark.trim();
    }

    private String text(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private String value(String value) {
        return value == null ? "" : value;
    }

    private String limit(String value, int max) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.length() > max ? trimmed.substring(0, max) : trimmed;
    }

    private record PipelineData(List<TbJobapply> applications,
                                Map<Integer, TbJob> jobs,
                                Map<Integer, TbCompany> companies,
                                Map<Integer, TbApplicant> applicants,
                                Map<Integer, TbResumeBasicinfo> resumes) {
    }
}
