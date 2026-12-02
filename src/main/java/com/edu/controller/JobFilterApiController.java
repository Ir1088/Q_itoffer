package com.edu.controller;

import com.edu.common.rbac.ApplicantPortalRbacService;
import com.edu.dto.JobFilterExecuteDTO;
import com.edu.service.JobFilterService;
import com.edu.vo.JobFilterResultVO;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/job-filters")
public class JobFilterApiController {
    private final JobFilterService filterService;
    private final ApplicantPortalRbacService rbacService;

    public JobFilterApiController(JobFilterService filterService,
                                  ApplicantPortalRbacService rbacService) {
        this.filterService = filterService;
        this.rbacService = rbacService;
    }

    @GetMapping("/execute")
    public ResponseEntity<JobFilterResultVO> execute(@ModelAttribute JobFilterExecuteDTO dto,
                                                     HttpSession session) {
        Integer applicantId = ApplicantSession.currentApplicantId(session);
        if (applicantId == null
                || !rbacService.hasPermission(applicantId, ApplicantPortalRbacService.APPLICANT_FILTER_PLANS)) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(filterService.execute(applicantId, dto));
    }
}
