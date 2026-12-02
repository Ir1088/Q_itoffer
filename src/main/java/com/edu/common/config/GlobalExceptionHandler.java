package com.edu.common.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public Object handleException(Exception e, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        log.error("System exception: {}", e.getMessage(), e);
        if (isAssetRequest(request)) {
            return ResponseEntity.notFound().build();
        }
        if (isApiRequest(request)) {
            int status = apiStatus(e);
            String message = apiMessage(e);
            return ResponseEntity.status(status).body(Map.of("message", message));
        }
        redirectAttributes.addFlashAttribute("error", "\u7cfb\u7edf\u7e41\u5fd9\uff0c\u8bf7\u7a0d\u540e\u518d\u8bd5\uff01");
        String uri = request.getRequestURI();
        if (uri != null && uri.startsWith("/admin")) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.removeAttribute("adminUser");
                session.removeAttribute("admin");
            }
            return "redirect:/admin/login";
        }
        return "redirect:/";
    }

    private boolean isAssetRequest(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String accept = request.getHeader("Accept");
        return (accept != null && accept.contains("image/"))
                || (uri != null && (uri.startsWith("/portal/")
                || (uri.startsWith("/companies/") && uri.endsWith("/image"))
                || uri.startsWith("/applicant/captcha")
                || uri.startsWith("/uploads/")));
    }

    private boolean isApiRequest(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri != null && uri.startsWith("/api/");
    }

    private int apiStatus(Exception e) {
        if (e instanceof ResponseStatusException statusException) {
            return statusException.getStatusCode().value();
        }
        return e instanceof IllegalArgumentException ? 400 : 500;
    }

    private String apiMessage(Exception e) {
        if (e instanceof ResponseStatusException statusException && statusException.getReason() != null) {
            return statusException.getReason();
        }
        if (e instanceof IllegalArgumentException && e.getMessage() != null) {
            return e.getMessage();
        }
        return "系统繁忙，请稍后再试！";
    }
}
