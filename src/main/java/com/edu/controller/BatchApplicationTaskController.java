package com.edu.controller;

import com.edu.dto.BatchApplicationCreateDTO;
import com.edu.entity.BatchApplicationItem;
import com.edu.entity.BatchApplicationTask;
import com.edu.entity.TbCompany;
import com.edu.entity.TbJob;
import com.edu.entity.TbResumeBasicinfo;
import com.edu.service.BatchApplicationTaskService;
import com.edu.service.TbCompanyService;
import com.edu.service.TbJobService;
import com.edu.service.TbResumeBasicinfoService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/applicant/batch-applications")
public class BatchApplicationTaskController {
    private final BatchApplicationTaskService taskService;
    private final TbResumeBasicinfoService resumeService;
    private final TbJobService jobService;
    private final TbCompanyService companyService;

    public BatchApplicationTaskController(BatchApplicationTaskService taskService,
                                          TbResumeBasicinfoService resumeService,
                                          TbJobService jobService,
                                          TbCompanyService companyService) {
        this.taskService = taskService;
        this.resumeService = resumeService;
        this.jobService = jobService;
        this.companyService = companyService;
    }

    @GetMapping
    public String list(HttpSession session, Model model) {
        Integer applicantId = currentApplicantId(session);
        if (applicantId == null) return "redirect:/login";
        addUser(model, session);
        model.addAttribute("tasks", taskService.listTasks(applicantId));
        return "template/reg/batch-application-tasks";
    }

    @PostMapping
    public String create(@ModelAttribute BatchApplicationCreateDTO dto,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        Integer applicantId = currentApplicantId(session);
        if (applicantId == null) return "redirect:/login";
        try {
            BatchApplicationTask task = taskService.createTask(applicantId, dto);
            BatchApplicationTask processedTask = taskService.processNextChunk(applicantId, task.getId());
            redirectAttributes.addFlashAttribute("message", buildCreateMessage(processedTask));
            return "redirect:/applicant/batch-applications/" + processedTask.getId();
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return dto.getFilterPlanId() == null
                    ? "redirect:/applicant/filter-plans"
                    : "redirect:/applicant/filter-plans/" + dto.getFilterPlanId() + "/results";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, HttpSession session, Model model) {
        Integer applicantId = currentApplicantId(session);
        if (applicantId == null) return "redirect:/login";
        BatchApplicationTask task = taskService.getOwnedTask(applicantId, id);
        List<BatchApplicationItem> items = taskService.listItems(applicantId, id);
        Map<Integer, TbJob> jobs = loadJobs(items);
        Map<Integer, TbCompany> companies = loadCompanies(jobs);
        addUser(model, session);
        model.addAttribute("task", task);
        model.addAttribute("items", items);
        model.addAttribute("jobs", jobs);
        model.addAttribute("companies", companies);
        return "template/reg/batch-application-detail";
    }

    @PostMapping("/{id}/process")
    public String process(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        Integer applicantId = currentApplicantId(session);
        if (applicantId == null) return "redirect:/login";
        taskService.processNextChunk(applicantId, id);
        redirectAttributes.addFlashAttribute("message", "已处理下一批任务项");
        return "redirect:/applicant/batch-applications/" + id;
    }

    @PostMapping("/{id}/pause")
    public String pause(@PathVariable Long id, HttpSession session) {
        Integer applicantId = currentApplicantId(session);
        if (applicantId == null) return "redirect:/login";
        taskService.pause(applicantId, id);
        return "redirect:/applicant/batch-applications/" + id;
    }

    @PostMapping("/{id}/resume")
    public String resume(@PathVariable Long id, HttpSession session) {
        Integer applicantId = currentApplicantId(session);
        if (applicantId == null) return "redirect:/login";
        taskService.resume(applicantId, id);
        return "redirect:/applicant/batch-applications/" + id;
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, HttpSession session) {
        Integer applicantId = currentApplicantId(session);
        if (applicantId == null) return "redirect:/login";
        taskService.cancel(applicantId, id);
        return "redirect:/applicant/batch-applications/" + id;
    }

    @GetMapping("/{id}/status")
    @ResponseBody
    public ResponseEntity<BatchApplicationTask> status(@PathVariable Long id, HttpSession session) {
        Integer applicantId = currentApplicantId(session);
        if (applicantId == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(taskService.getOwnedTask(applicantId, id));
    }

    private Map<Integer, TbJob> loadJobs(List<BatchApplicationItem> items) {
        List<Integer> ids = items.stream().map(BatchApplicationItem::getJobId).distinct().toList();
        return ids.isEmpty() ? Map.of() : jobService.listByIds(ids).stream()
                .collect(Collectors.toMap(TbJob::getJobId, Function.identity(), (a, b) -> a));
    }

    private Map<Integer, TbCompany> loadCompanies(Map<Integer, TbJob> jobs) {
        List<Integer> ids = jobs.values().stream().map(TbJob::getCompanyId).distinct().toList();
        return ids.isEmpty() ? Map.of() : companyService.listByIds(ids).stream()
                .collect(Collectors.toMap(TbCompany::getCompanyId, Function.identity(), (a, b) -> a));
    }

    private void addUser(Model model, HttpSession session) {
        model.addAttribute("userEmail", session.getAttribute("applicantEmail"));
        Integer applicantId = currentApplicantId(session);
        TbResumeBasicinfo resume = applicantId == null ? null : resumeService.findByApplicantId(applicantId);
        model.addAttribute("resume", resume);
    }

    private Integer currentApplicantId(HttpSession session) {
        return ApplicantSession.currentApplicantId(session);
    }

    private String buildCreateMessage(BatchApplicationTask task) {
        if (task == null) {
            return "批量投递任务已创建";
        }
        if ("COMPLETED".equals(task.getStatus())) {
            return "批量投递任务已创建并处理完成";
        }
        if ("FAILED".equals(task.getStatus())) {
            return "批量投递任务已创建，部分任务项处理失败，请查看结果";
        }
        return "批量投递任务已创建并处理第一批，可继续处理剩余任务";
    }
}
