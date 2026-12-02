package com.edu.controller;

import com.edu.common.EmailDomainPolicy;
import com.edu.common.ApplicantCaptchaService;
import com.edu.entity.TbApplicant;
import com.edu.service.TbApplicantService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;


@Controller
@RequestMapping("/applicant")
public class ApplicantAuthController {
    private final TbApplicantService applicantService;
    private final ApplicantCaptchaService captchaService;

    public ApplicantAuthController(TbApplicantService applicantService, ApplicantCaptchaService captchaService) {
        this.applicantService = applicantService;
        this.captchaService = captchaService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "redirect:/login";
    }

    @GetMapping("/captcha")
    @ResponseBody
    public ResponseEntity<byte[]> captcha(HttpSession session) {
        byte[] image = captchaService.generatePng(session);
        return ResponseEntity.ok()
                .header("Cache-Control", "no-store, no-cache, must-revalidate")
                .header("Pragma", "no-cache")
                .contentType(MediaType.IMAGE_PNG)
                .body(image);
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("supportedEmailDomains", EmailDomainPolicy.SUPPORTED_DOMAINS);
        return "template/reg/register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String email,
                           @RequestParam String password,
                           @RequestParam String confirmPassword,
                           @RequestParam(defaultValue = "") String captcha,
                           HttpSession session,
                           Model model) {
        email = EmailDomainPolicy.normalize(email);
        model.addAttribute("email", email);
        model.addAttribute("supportedEmailDomains", EmailDomainPolicy.SUPPORTED_DOMAINS);
        String captchaError = captchaService.validate(session, captcha);
        if (captchaError != null) {
            model.addAttribute("error", captchaError);
            return "template/reg/register";
        }
        if (password.length() < 6 || !password.equals(confirmPassword)) {
            model.addAttribute("error", "密码至少6位且两次输入必须一致");
            return "template/reg/register";
        }
        try {
            applicantService.register(email, password);
            session.invalidate();
            return "redirect:/?registered=true";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "template/reg/register";
        }
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        @RequestParam String captcha,
                        HttpSession session,
                        Model model) {
        String captchaError = captchaService.validate(session, captcha);
        if (captchaError != null) {
            model.addAttribute("error", captchaError);
            return "template/reg/login";
        }
        TbApplicant applicant = applicantService.login(email, password);
        if (applicant == null) {
            model.addAttribute("error", "邮箱或密码错误");
            return "template/reg/login";
        }
        session.setAttribute("applicantId", applicant.getApplicantId());
        session.setAttribute("applicantEmail", applicant.getApplicantEmail());
        return "redirect:/applicant/jobs";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

}
