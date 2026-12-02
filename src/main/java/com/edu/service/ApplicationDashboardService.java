package com.edu.service;

import com.edu.vo.AdminApplicationDashboardVO;
import com.edu.vo.ApplicantJobDashboardVO;

public interface ApplicationDashboardService {
    ApplicantJobDashboardVO applicantDashboard(Integer applicantId);

    AdminApplicationDashboardVO adminDashboard();
}
