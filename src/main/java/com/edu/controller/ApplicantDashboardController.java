package com.edu.controller;

import com.edu.common.rbac.ApplicantPortalRbacService;
import com.edu.service.ApplicationDashboardService;
import com.edu.vo.ApplicantJobDashboardVO;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/applicant/job-dashboard")
public class ApplicantDashboardController {
    private final ApplicationDashboardService dashboardService;
    private final ApplicantPortalRbacService rbacService;

    public ApplicantDashboardController(ApplicationDashboardService dashboardService,
                                        ApplicantPortalRbacService rbacService) {
        this.dashboardService = dashboardService;
        this.rbacService = rbacService;
    }

    @GetMapping
    public String page(HttpSession session, Model model) {
        Integer applicantId = requireApplicant(session);
        if (applicantId == null) return "redirect:/login";
        model.addAttribute("userEmail", session.getAttribute("applicantEmail"));
        model.addAttribute("dashboard", dashboardService.applicantDashboard(applicantId));
        return "template/reg/job-dashboard";
    }

    @GetMapping("/api")
    @ResponseBody
    public ResponseEntity<ApplicantJobDashboardVO> api(HttpSession session) {
        Integer applicantId = requireApplicant(session);
        if (applicantId == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(dashboardService.applicantDashboard(applicantId));
    }

    private Integer requireApplicant(HttpSession session) {
        Integer applicantId = ApplicantSession.currentApplicantId(session);
        if (applicantId == null || !rbacService.hasPermission(applicantId, ApplicantPortalRbacService.APPLICANT_JOB_DASHBOARD)) {
            return null;
        }
        return applicantId;
    }
}
