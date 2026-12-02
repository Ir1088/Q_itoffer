package com.edu.controller;

import com.edu.common.rbac.ApplicantPortalRbacService;
import com.edu.entity.ApplicationGreetingTemplate;
import com.edu.service.GreetingTemplateService;
import jakarta.servlet.http.HttpSession;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/applicant/greeting-templates")
public class GreetingTemplateController {
    private final GreetingTemplateService greetingTemplateService;
    private final ApplicantPortalRbacService rbacService;

    public GreetingTemplateController(GreetingTemplateService greetingTemplateService,
                                      ApplicantPortalRbacService rbacService) {
        this.greetingTemplateService = greetingTemplateService;
        this.rbacService = rbacService;
    }

    @GetMapping
    public String list(HttpSession session, Model model) {
        Integer applicantId = requireApplicant(session);
        if (applicantId == null) return "redirect:/login";
        addCommonModel(session, model);
        model.addAttribute("templates", greetingTemplateService.listTemplates(applicantId));
        return "template/reg/greeting-templates";
    }

    @GetMapping("/new")
    public String createForm(HttpSession session, Model model) {
        Integer applicantId = requireApplicant(session);
        if (applicantId == null) return "redirect:/login";
        addCommonModel(session, model);
        ApplicationGreetingTemplate template = new ApplicationGreetingTemplate();
        template.setContent("您好，我是{userName}，毕业于{school}{major}专业。关注到贵公司{companyName}的{jobName}岗位，我的优势是{advantages}，希望有机会进一步沟通，谢谢。");
        model.addAttribute("template", template);
        model.addAttribute("mode", "create");
        return "template/reg/greeting-template-form";
    }

    @PostMapping
    public String create(@ModelAttribute ApplicationGreetingTemplate form,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        Integer applicantId = requireApplicant(session);
        if (applicantId == null) return "redirect:/login";
        try {
            greetingTemplateService.saveTemplate(applicantId, null, form.getTemplateName(), form.getContent());
            redirectAttributes.addFlashAttribute("message", "投递附言模板已保存");
            return "redirect:/applicant/greeting-templates";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/applicant/greeting-templates/new";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, HttpSession session, Model model) {
        Integer applicantId = requireApplicant(session);
        if (applicantId == null) return "redirect:/login";
        addCommonModel(session, model);
        model.addAttribute("template", greetingTemplateService.getOwnedTemplate(applicantId, id));
        model.addAttribute("mode", "edit");
        return "template/reg/greeting-template-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute ApplicationGreetingTemplate form,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        Integer applicantId = requireApplicant(session);
        if (applicantId == null) return "redirect:/login";
        try {
            greetingTemplateService.saveTemplate(applicantId, id, form.getTemplateName(), form.getContent());
            redirectAttributes.addFlashAttribute("message", "投递附言模板已更新");
            return "redirect:/applicant/greeting-templates";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/applicant/greeting-templates/" + id + "/edit";
        }
    }

    @PostMapping("/{id}/default")
    public String setDefault(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        Integer applicantId = requireApplicant(session);
        if (applicantId == null) return "redirect:/login";
        greetingTemplateService.setDefaultTemplate(applicantId, id);
        redirectAttributes.addFlashAttribute("message", "已设为默认附言模板");
        return "redirect:/applicant/greeting-templates";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        Integer applicantId = requireApplicant(session);
        if (applicantId == null) return "redirect:/login";
        greetingTemplateService.deleteTemplate(applicantId, id);
        redirectAttributes.addFlashAttribute("message", "投递附言模板已删除");
        return "redirect:/applicant/greeting-templates";
    }

    @GetMapping("/preview")
    @ResponseBody
    public ResponseEntity<Map<String, String>> preview(@RequestParam(required = false) Long templateId,
                                                       @RequestParam(required = false) Integer jobId,
                                                       HttpSession session) {
        Integer applicantId = requireApplicant(session);
        if (applicantId == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(Map.of("content", greetingTemplateService.renderForJob(applicantId, templateId, jobId)));
    }

    private Integer requireApplicant(HttpSession session) {
        Integer applicantId = ApplicantSession.currentApplicantId(session);
        if (applicantId == null || !rbacService.hasPermission(applicantId, ApplicantPortalRbacService.APPLICANT_GREETING_TEMPLATES)) {
            return null;
        }
        return applicantId;
    }

    private void addCommonModel(HttpSession session, Model model) {
        model.addAttribute("userEmail", session.getAttribute("applicantEmail"));
    }
}
