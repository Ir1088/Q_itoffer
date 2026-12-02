package com.edu.controller;

import com.edu.common.CategoryOptions;
import com.edu.common.CityCatalog;
import com.edu.common.JobCategoryCatalog;
import com.edu.common.rbac.ApplicantPortalRbacService;
import com.edu.dto.JobFilterExecuteDTO;
import com.edu.dto.JobFilterPlanCreateDTO;
import com.edu.dto.JobFilterPlanUpdateDTO;
import com.edu.entity.JobFilterPlan;
import com.edu.service.GreetingTemplateService;
import com.edu.service.JobKeywordService;
import com.edu.service.JobFilterPlanService;
import com.edu.service.JobFilterService;
import com.edu.service.ResumeJobMatchService;
import com.edu.service.TbResumeBasicinfoService;
import com.edu.vo.JobFilterResultVO;
import com.edu.vo.JobKeywordVO;
import jakarta.servlet.http.HttpSession;
import java.util.List;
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
@RequestMapping("/applicant/filter-plans")
public class JobFilterPlanController {
    private final JobFilterPlanService planService;
    private final JobFilterService filterService;
    private final ApplicantPortalRbacService rbacService;
    private final TbResumeBasicinfoService resumeService;
    private final JobKeywordService keywordService;
    private final ResumeJobMatchService matchService;
    private final GreetingTemplateService greetingTemplateService;

    public JobFilterPlanController(JobFilterPlanService planService,
                                   JobFilterService filterService,
                                   ApplicantPortalRbacService rbacService,
                                   TbResumeBasicinfoService resumeService,
                                   JobKeywordService keywordService,
                                   ResumeJobMatchService matchService,
                                   GreetingTemplateService greetingTemplateService) {
        this.planService = planService;
        this.filterService = filterService;
        this.rbacService = rbacService;
        this.resumeService = resumeService;
        this.keywordService = keywordService;
        this.matchService = matchService;
        this.greetingTemplateService = greetingTemplateService;
    }

    @GetMapping
    public String list(HttpSession session, Model model) {
        Integer applicantId = requireApplicant(session);
        if (applicantId == null) return "redirect:/login";
        addCommonModel(session, model);
        model.addAttribute("plans", planService.listPlans(applicantId));
        return "template/reg/filter-plans";
    }

    @GetMapping("/new")
    public String createForm(HttpSession session, Model model) {
        Integer applicantId = requireApplicant(session);
        if (applicantId == null) return "redirect:/login";
        addCommonModel(session, model);
        JobFilterPlanCreateDTO plan = new JobFilterPlanCreateDTO();
        plan.setEnabled(true);
        model.addAttribute("mode", "create");
        model.addAttribute("plan", plan);
        return "template/reg/filter-plan-form";
    }

    @PostMapping
    public String create(@ModelAttribute JobFilterPlanCreateDTO dto,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        Integer applicantId = requireApplicant(session);
        if (applicantId == null) return "redirect:/login";
        try {
            JobFilterPlan plan = planService.createPlan(applicantId, dto);
            redirectAttributes.addFlashAttribute("message", "筛选方案已保存");
            return "redirect:/applicant/filter-plans/" + plan.getId() + "/results";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/applicant/filter-plans/new";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, HttpSession session, Model model) {
        Integer applicantId = requireApplicant(session);
        if (applicantId == null) return "redirect:/login";
        addCommonModel(session, model);
        model.addAttribute("mode", "edit");
        model.addAttribute("plan", planService.getOwnedPlan(applicantId, id));
        return "template/reg/filter-plan-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute JobFilterPlanUpdateDTO dto,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        Integer applicantId = requireApplicant(session);
        if (applicantId == null) return "redirect:/login";
        try {
            dto.setId(id);
            planService.updatePlan(applicantId, dto);
            redirectAttributes.addFlashAttribute("message", "筛选方案已更新");
            return "redirect:/applicant/filter-plans/" + id + "/results";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/applicant/filter-plans/" + id + "/edit";
        }
    }

    @PostMapping("/{id}/copy")
    public String copy(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        Integer applicantId = requireApplicant(session);
        if (applicantId == null) return "redirect:/login";
        planService.copyPlan(applicantId, id);
        redirectAttributes.addFlashAttribute("message", "已复制筛选方案");
        return "redirect:/applicant/filter-plans";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        Integer applicantId = requireApplicant(session);
        if (applicantId == null) return "redirect:/login";
        planService.deletePlan(applicantId, id);
        redirectAttributes.addFlashAttribute("message", "筛选方案已删除");
        return "redirect:/applicant/filter-plans";
    }

    @PostMapping("/{id}/enabled")
    public String setEnabled(@PathVariable Long id,
                             @RequestParam(defaultValue = "true") boolean enabled,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        Integer applicantId = requireApplicant(session);
        if (applicantId == null) return "redirect:/login";
        planService.setEnabled(applicantId, id, enabled);
        redirectAttributes.addFlashAttribute("message", enabled ? "筛选方案已启用" : "筛选方案已停用");
        return "redirect:/applicant/filter-plans";
    }

    @PostMapping("/{id}/default")
    public String setDefault(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        Integer applicantId = requireApplicant(session);
        if (applicantId == null) return "redirect:/login";
        planService.setDefaultPlan(applicantId, id);
        redirectAttributes.addFlashAttribute("message", "已设为默认筛选方案");
        return "redirect:/applicant/filter-plans";
    }

    @GetMapping("/{id}/results")
    public String results(@PathVariable Long id,
                          @RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "20") Integer size,
                          @RequestParam(required = false) String keyword,
                          HttpSession session,
                          Model model) {
        Integer applicantId = requireApplicant(session);
        if (applicantId == null) return "redirect:/login";
        JobFilterExecuteDTO dto = new JobFilterExecuteDTO();
        dto.setPlanId(id);
        dto.setPage(page);
        dto.setSize(size);
        dto.setKeyword(keyword);
        JobFilterResultVO result = filterService.execute(applicantId, dto);
        JobFilterResultVO analysisResult = filterService.executeForAnalysis(applicantId, dto);
        List<JobKeywordVO> keywords = keywordService.analyze(analysisResult.getJobs());
        addCommonModel(session, model);
        model.addAttribute("plan", planService.getOwnedPlan(applicantId, id));
        model.addAttribute("result", result);
        model.addAttribute("resume", resumeService.findByApplicantId(applicantId));
        model.addAttribute("keyword", keyword);
        model.addAttribute("keywords", keywords);
        model.addAttribute("resumeMatch", matchService.match(applicantId, analysisResult.getJobs(), keywords));
        model.addAttribute("greetingTemplates", greetingTemplateService.listTemplates(applicantId));
        model.addAttribute("defaultGreetingTemplate", greetingTemplateService.getDefaultTemplate(applicantId));
        model.addAttribute("totalPages", Math.max(1, (result.getTotal() + result.getSize() - 1) / result.getSize()));
        return "template/reg/filter-plan-results";
    }

    @GetMapping("/api/execute")
    @ResponseBody
    public ResponseEntity<JobFilterResultVO> execute(@ModelAttribute JobFilterExecuteDTO dto,
                                                     HttpSession session) {
        Integer applicantId = requireApplicant(session);
        if (applicantId == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(filterService.execute(applicantId, dto));
    }

    private Integer requireApplicant(HttpSession session) {
        Integer applicantId = ApplicantSession.currentApplicantId(session);
        if (applicantId == null || !rbacService.hasPermission(applicantId, ApplicantPortalRbacService.APPLICANT_FILTER_PLANS)) {
            return null;
        }
        return applicantId;
    }

    private void addCommonModel(HttpSession session, Model model) {
        model.addAttribute("userEmail", session.getAttribute("applicantEmail"));
        model.addAttribute("industryCategories", CategoryOptions.INDUSTRIES);
        model.addAttribute("jobCategories", JobCategoryCatalog.GROUPS);
        model.addAttribute("cityHotList", CityCatalog.HOT_CITIES);
    }
}
