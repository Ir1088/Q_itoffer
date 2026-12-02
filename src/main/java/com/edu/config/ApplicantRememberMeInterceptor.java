package com.edu.config;

import com.edu.common.ApplicantRememberMeService;
import com.edu.service.TbApplicantService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class ApplicantRememberMeInterceptor implements HandlerInterceptor {
    private final ApplicantRememberMeService rememberMeService;
    private final TbApplicantService applicantService;

    public ApplicantRememberMeInterceptor(ApplicantRememberMeService rememberMeService,
                                          TbApplicantService applicantService) {
        this.rememberMeService = rememberMeService;
        this.applicantService = applicantService;
    }

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request,
                             @NonNull HttpServletResponse response,
                             @NonNull Object handler) {
        var session = request.getSession(false);
        if (session != null && (session.getAttribute("applicantId") != null
                || session.getAttribute("adminUser") != null)) return true;
        Integer applicantId = rememberMeService.readApplicantId(request);
        if (applicantId == null) return true;
        var applicant = applicantService.getById(applicantId);
        if (applicant == null) {
            rememberMeService.forget(request, response);
            return true;
        }
        session = request.getSession(true);
        session.setAttribute("applicantId", applicant.getApplicantId());
        session.setAttribute("applicantEmail", applicant.getApplicantEmail());
        return true;
    }
}
