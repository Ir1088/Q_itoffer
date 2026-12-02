package com.edu.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.edu.entity.RecruitmentInterview;
import com.edu.entity.TbCompany;
import com.edu.entity.TbJob;
import com.edu.entity.TbJobapply;
import com.edu.enums.RecruitmentStage;
import com.edu.service.GreetingTemplateService;
import com.edu.service.RecruitmentInterviewService;
import com.edu.service.TbCompanyService;
import com.edu.service.TbJobService;
import com.edu.service.TbJobapplyService;
import com.edu.service.TbResumeBasicinfoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/applicant")
public class ApplicantApplicationController {
    private final TbResumeBasicinfoService resumeService;
    private final TbJobService jobService;
    private final TbJobapplyService jobapplyService;
    private final TbCompanyService companyService;
    private final GreetingTemplateService greetingTemplateService;
    private final RecruitmentInterviewService recruitmentInterviewService;

    public ApplicantApplicationController(TbResumeBasicinfoService resumeService,
                                          TbJobService jobService,
                                          TbJobapplyService jobapplyService,
                                          TbCompanyService companyService,
                                          GreetingTemplateService greetingTemplateService,
                                          RecruitmentInterviewService recruitmentInterviewService) {
        this.resumeService = resumeService;
        this.jobService = jobService;
        this.jobapplyService = jobapplyService;
        this.companyService = companyService;
        this.greetingTemplateService = greetingTemplateService;
        this.recruitmentInterviewService = recruitmentInterviewService;
    }

    @PostMapping("/apply")
    public String apply(@RequestParam Integer jobId,
                        @RequestParam(required = false) Long greetingTemplateId,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {
        Integer id = ApplicantSession.currentApplicantId(session);
        if (id == null) return "redirect:/";
        if (resumeService.findByApplicantId(id) == null) {
            redirectAttributes.addFlashAttribute("error", "请先创建并完善简历，再申请职位");
        } else {
            try {
                String greeting = greetingTemplateService.renderForJob(id, greetingTemplateId, jobId);
                jobapplyService.submitApplication(id, jobId, greeting);
                redirectAttributes.addFlashAttribute("message", "申请成功！企业将尽快查看您的简历");
            } catch (IllegalStateException e) {
                redirectAttributes.addFlashAttribute("error", e.getMessage());
            }
        }
        return "redirect:/applicant/applications";
    }

    @GetMapping("/applications")
    public String applications(HttpSession session, Model model) {
        Integer id = ApplicantSession.currentApplicantId(session);
        if (id == null) return "redirect:/";
        var applications = jobapplyService.findByApplicantId(id);
        var jobIds = applications.stream().map(TbJobapply::getJobId).distinct().toList();
        var jobs = jobIds.isEmpty() ? List.<TbJob>of() : jobService.listByIds(jobIds);
        var jobMap = jobs.stream().collect(Collectors.toMap(TbJob::getJobId, job -> job));
        var companyIds = jobs.stream().map(TbJob::getCompanyId).distinct().toList();
        var companies = companyIds.isEmpty() ? List.<TbCompany>of() : companyService.listByIds(companyIds);
        var companyMap = companies.stream().collect(Collectors.toMap(TbCompany::getCompanyId, company -> company));
        var applyIds = applications.stream().map(TbJobapply::getApplyId).distinct().toList();
        Map<Integer, List<RecruitmentInterview>> interviewMap = applyIds.isEmpty()
                ? Map.of()
                : recruitmentInterviewService.list(Wrappers.<RecruitmentInterview>lambdaQuery()
                        .in(RecruitmentInterview::getApplyId, applyIds)
                        .orderByAsc(RecruitmentInterview::getStartAt))
                .stream().collect(Collectors.groupingBy(RecruitmentInterview::getApplyId));
        var views = applications.stream().map(application -> {
            var job = jobMap.get(application.getJobId());
            var company = job == null ? null : companyMap.get(job.getCompanyId());
            var stage = stageOf(application);
            boolean withdrawable = application.getApplyState() != null && application.getApplyState() == 0
                    && application.getApplyDate() != null
                    && application.getApplyDate().getTime() >= System.currentTimeMillis() - 10 * 60 * 1000L;
            long remainingSeconds = withdrawable
                    ? Math.max(0, (application.getApplyDate().getTime() + 10 * 60 * 1000L
                    - System.currentTimeMillis()) / 1000)
                    : 0;
            return new ApplicationView(application, job, company, stage, stage.getLabel(),
                    stage.getOrder(), stage.isTerminal(), interviewMap.getOrDefault(application.getApplyId(), List.of()),
                    withdrawable, remainingSeconds);
        }).toList();
        model.addAttribute("applications", applications);
        model.addAttribute("applicationViews", views);
        model.addAttribute("userEmail", session.getAttribute("applicantEmail"));
        return "template/reg/applications";
    }

    @PostMapping("/applications/{applyId}/withdraw")
    public String withdrawApplication(@PathVariable Integer applyId,
                                      HttpSession session,
                                      RedirectAttributes redirectAttributes) {
        Integer applicantId = ApplicantSession.currentApplicantId(session);
        if (applicantId == null) return "redirect:/";
        if (jobapplyService.withdrawApplication(applicantId, applyId)) {
            redirectAttributes.addFlashAttribute("message", "申请已成功撤回");
        } else {
            redirectAttributes.addFlashAttribute("error", "撤回失败：申请可能已超过 10 分钟、已被企业查看，或不属于当前账号");
        }
        return "redirect:/applicant/applications";
    }

    public record ApplicationView(TbJobapply application,
                                  TbJob job,
                                  TbCompany company,
                                  RecruitmentStage stage,
                                  String stageLabel,
                                  int stageOrder,
                                  boolean terminalStage,
                                  List<RecruitmentInterview> interviews,
                                  boolean withdrawable,
                                  long remainingSeconds) {
    }

    private RecruitmentStage stageOf(TbJobapply application) {
        if (application == null) {
            return RecruitmentStage.APPLIED;
        }
        if (application.getRecruitmentStage() != null && !application.getRecruitmentStage().isBlank()) {
            return RecruitmentStage.fromCode(application.getRecruitmentStage());
        }
        return RecruitmentStage.fromLegacyState(application.getApplyState());
    }
}
