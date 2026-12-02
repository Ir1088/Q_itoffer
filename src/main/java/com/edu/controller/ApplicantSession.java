package com.edu.controller;

import jakarta.servlet.http.HttpSession;

final class ApplicantSession {
    private ApplicantSession() {
    }

    static Integer currentApplicantId(HttpSession session) {
        Object id = session.getAttribute("applicantId");
        return id instanceof Integer ? (Integer) id : null;
    }
}
