package com.edu.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.edu.entity.TbCompany;
import com.edu.entity.TbJob;
import com.edu.service.GreetingTemplateService;
import com.edu.service.TbCompanyService;
import com.edu.service.TbJobService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/applicant")
public class ApplicantJobController {
    private final TbJobService jobService;
    private final TbCompanyService companyService;
    private final GreetingTemplateService greetingTemplateService;

    public ApplicantJobController(TbJobService jobService,
                                  TbCompanyService companyService,
                                  GreetingTemplateService greetingTemplateService) {
        this.jobService = jobService;
        this.companyService = companyService;
        this.greetingTemplateService = greetingTemplateService;
    }

    @GetMapping("/jobs")
    public String jobs(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "") String industry,
                       RedirectAttributes redirectAttributes) {
        if (!keyword.isBlank()) redirectAttributes.addAttribute("keyword", keyword);
        if (!industry.isBlank()) redirectAttributes.addAttribute("industry", industry);
        return "redirect:/jobs";
    }

    @GetMapping("/jobs/{jobId}")
    public String jobDetail(@PathVariable Integer jobId, HttpSession session, Model model) {
        Integer applicantId = ApplicantSession.currentApplicantId(session);
        if (applicantId == null) return "redirect:/";
        TbJob job = jobService.getById(jobId);
        if (job == null || !Integer.valueOf(0).equals(job.getJobState())) return "redirect:/";
        model.addAttribute("job", job);
        model.addAttribute("company", companyService.getById(job.getCompanyId()));
        model.addAttribute("userEmail", session.getAttribute("applicantEmail"));
        model.addAttribute("greetingTemplates", greetingTemplateService.listTemplates(applicantId));
        model.addAttribute("defaultGreetingTemplate", greetingTemplateService.getDefaultTemplate(applicantId));
        model.addAttribute("greetingPreview", greetingTemplateService.renderForJob(applicantId, null, jobId));
        return "template/reg/job-detail";
    }

    @GetMapping("/companies/{companyId}")
    public String companyDetail(@PathVariable Integer companyId, HttpSession session, Model model) {
        if (ApplicantSession.currentApplicantId(session) == null) return "redirect:/";
        TbCompany company = companyService.getById(companyId);
        if (company == null || !Integer.valueOf(1).equals(company.getCompanyState())) {
            return "redirect:/";
        }
        companyService.incrementViewCount(companyId);
        company = companyService.getById(companyId);
        var companyJobs = jobService.list(Wrappers.<TbJob>lambdaQuery()
                .eq(TbJob::getCompanyId, companyId)
                .eq(TbJob::getJobState, 0));
        model.addAttribute("company", company);
        model.addAttribute("companyJobs", companyJobs);
        model.addAttribute("userEmail", session.getAttribute("applicantEmail"));
        return "template/reg/company-detail";
    }
}
