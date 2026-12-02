package com.edu.common.rbac;

import com.edu.service.TbApplicantService;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class ApplicantPortalRbacService {
    public static final String APPLICANT_HOME_SIDEBAR = "APPLICANT_HOME_SIDEBAR";
    public static final String APPLICANT_RESUME = "APPLICANT_RESUME";
    public static final String APPLICANT_APPLICATIONS = "APPLICANT_APPLICATIONS";
    public static final String APPLICANT_FILTER_PLANS = "APPLICANT_FILTER_PLANS";
    public static final String APPLICANT_BATCH_APPLICATIONS = "APPLICANT_BATCH_APPLICATIONS";
    public static final String APPLICANT_GREETING_TEMPLATES = "APPLICANT_GREETING_TEMPLATES";
    public static final String APPLICANT_JOB_DASHBOARD = "APPLICANT_JOB_DASHBOARD";
    public static final String APPLICANT_JOB_INVITATIONS = "APPLICANT_JOB_INVITATIONS";

    private final TbApplicantService applicantService;

    public ApplicantPortalRbacService(TbApplicantService applicantService) {
        this.applicantService = applicantService;
    }

    public Set<String> permissionsFor(Integer applicantId) {
        if (applicantId == null || applicantService.getById(applicantId) == null) {
            return Set.of();
        }
        return Set.of(APPLICANT_HOME_SIDEBAR, APPLICANT_RESUME, APPLICANT_APPLICATIONS,
                APPLICANT_FILTER_PLANS, APPLICANT_BATCH_APPLICATIONS, APPLICANT_GREETING_TEMPLATES,
                APPLICANT_JOB_DASHBOARD, APPLICANT_JOB_INVITATIONS);
    }

    public boolean hasPermission(Integer applicantId, String permission) {
        return permissionsFor(applicantId).contains(permission);
    }
}
