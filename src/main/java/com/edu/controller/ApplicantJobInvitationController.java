package com.edu.controller;

import com.edu.common.rbac.ApplicantPortalRbacService;
import com.edu.entity.CompanyJobInvitation;
import com.edu.entity.TbCompany;
import com.edu.entity.TbJob;
import com.edu.service.TalentPoolFacadeService;
import com.edu.service.TbCompanyService;
import com.edu.service.TbJobService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/applicant/job-invitations")
public class ApplicantJobInvitationController {
    private final TalentPoolFacadeService talentPoolService;
    private final TbJobService jobService;
    private final TbCompanyService companyService;
    private final ApplicantPortalRbacService rbacService;

    public ApplicantJobInvitationController(TalentPoolFacadeService talentPoolService,
                                            TbJobService jobService,
                                            TbCompanyService companyService,
                                            ApplicantPortalRbacService rbacService) {
        this.talentPoolService = talentPoolService;
        this.jobService = jobService;
        this.companyService = companyService;
        this.rbacService = rbacService;
    }

    @GetMapping
    public String list(HttpSession session, Model model) {
        Integer applicantId = ApplicantSession.currentApplicantId(session);
        if (applicantId == null || !rbacService.hasPermission(applicantId, ApplicantPortalRbacService.APPLICANT_JOB_INVITATIONS)) {
            return "redirect:/";
        }
        List<CompanyJobInvitation> invitations = talentPoolService.invitationsForCandidate(applicantId);
        List<Integer> jobIds = invitations.stream().map(CompanyJobInvitation::getJobId).distinct().toList();
        Map<Integer, TbJob> jobs = jobIds.isEmpty()
                ? Map.of()
                : jobService.listByIds(jobIds).stream().collect(Collectors.toMap(TbJob::getJobId, item -> item, (a, b) -> a));
        List<Integer> companyIds = invitations.stream().map(CompanyJobInvitation::getCompanyId).distinct().toList();
        Map<Integer, TbCompany> companies = companyIds.isEmpty()
                ? Map.of()
                : companyService.listByIds(companyIds).stream().collect(Collectors.toMap(TbCompany::getCompanyId, item -> item, (a, b) -> a));
        model.addAttribute("invitations", invitations);
        model.addAttribute("jobs", jobs);
        model.addAttribute("companies", companies);
        model.addAttribute("userEmail", session.getAttribute("applicantEmail"));
        return "template/reg/job-invitations";
    }

    @PostMapping("/{id}/accept")
    public String accept(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        Integer applicantId = ApplicantSession.currentApplicantId(session);
        if (applicantId == null || !rbacService.hasPermission(applicantId, ApplicantPortalRbacService.APPLICANT_JOB_INVITATIONS)) {
            return "redirect:/";
        }
        try {
            talentPoolService.acceptInvitation(applicantId, id);
            ra.addFlashAttribute("message", "已接受职位邀请，并完成投递");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/applicant/job-invitations";
    }

    @PostMapping("/{id}/decline")
    public String decline(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        Integer applicantId = ApplicantSession.currentApplicantId(session);
        if (applicantId == null || !rbacService.hasPermission(applicantId, ApplicantPortalRbacService.APPLICANT_JOB_INVITATIONS)) {
            return "redirect:/";
        }
        try {
            talentPoolService.declineInvitation(applicantId, id);
            ra.addFlashAttribute("message", "已拒绝职位邀请");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/applicant/job-invitations";
    }
}
