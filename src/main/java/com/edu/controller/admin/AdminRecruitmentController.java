package com.edu.controller.admin;

import com.edu.common.rbac.RbacService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.edu.entity.TbCompanyUser;
import com.edu.entity.TbUsers;
import com.edu.enums.RecruitmentStage;
import com.edu.mapper.TbCompanyUserMapper;
import com.edu.service.RecruitmentPipelineService;
import com.edu.service.TalentPoolFacadeService;
import com.edu.service.TbJobService;
import com.edu.vo.RecruitmentCandidateDetailVO;
import jakarta.servlet.http.HttpSession;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/recruitment")
public class AdminRecruitmentController {
    private final RecruitmentPipelineService pipelineService;
    private final TalentPoolFacadeService talentPoolService;
    private final TbJobService jobService;
    private final TbCompanyUserMapper companyUserMapper;
    private final RbacService rbacService;

    public AdminRecruitmentController(RecruitmentPipelineService pipelineService,
                                      TalentPoolFacadeService talentPoolService,
                                      TbJobService jobService,
                                      TbCompanyUserMapper companyUserMapper,
                                      RbacService rbacService) {
        this.pipelineService = pipelineService;
        this.talentPoolService = talentPoolService;
        this.jobService = jobService;
        this.companyUserMapper = companyUserMapper;
        this.rbacService = rbacService;
    }

    @GetMapping("/pipeline")
    public String pipeline(@RequestParam(required = false) String keyword, HttpSession session, Model model) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        prepareModel(model, session, "企业招聘", "招聘流程", "/admin/recruitment/pipeline");
        model.addAttribute("pipeline", pipelineService.pipeline(tenantCompanyId(admin), keyword));
        model.addAttribute("stages", RecruitmentStage.values());
        model.addAttribute("keyword", keyword);
        return "admin/recruitment-pipeline";
    }

    @GetMapping("/candidate")
    public String candidate(@RequestParam Integer applyId, HttpSession session, Model model, RedirectAttributes ra) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        try {
            Integer companyId = tenantCompanyId(admin);
            RecruitmentCandidateDetailVO detail = pipelineService.detail(applyId, companyId);
            prepareModel(model, session, "企业招聘", "候选人详情", "/admin/recruitment/pipeline");
            model.addAttribute("detail", detail);
            model.addAttribute("stages", RecruitmentStage.values());
            if (companyId != null && companyId > 0) {
                model.addAttribute("talentPools", talentPoolService.pools(companyId));
                model.addAttribute("candidateTags", talentPoolService.tags(companyId));
                model.addAttribute("openJobs", jobService.findOpenJobs().stream()
                        .filter(job -> companyId.equals(job.getCompanyId()))
                        .toList());
            }
            return "admin/recruitment-candidate";
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("msg", ex.getMessage());
            return "redirect:/admin/recruitment/pipeline";
        }
    }

    @PostMapping("/stage")
    public String updateStage(@RequestParam Integer applyId,
                              @RequestParam String stage,
                              @RequestParam(required = false) String remark,
                              HttpSession session,
                              RedirectAttributes ra) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        try {
            pipelineService.updateStage(applyId, RecruitmentStage.fromCode(stage), remark, admin.getUserId(), tenantCompanyId(admin));
            ra.addFlashAttribute("successMsg", "招聘阶段已更新");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("msg", ex.getMessage());
        }
        return "redirect:/admin/recruitment/candidate?applyId=" + applyId;
    }

    @PostMapping("/interview/schedule")
    public String scheduleInterview(@RequestParam Integer applyId,
                                    @RequestParam(required = false) String title,
                                    @RequestParam(required = false) String type,
                                    @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") Date startAt,
                                    @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") Date endAt,
                                    @RequestParam(required = false) String location,
                                    @RequestParam(required = false) String interviewer,
                                    HttpSession session,
                                    RedirectAttributes ra) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        try {
            pipelineService.scheduleInterview(applyId, title, type, startAt, endAt, location, interviewer, admin.getUserId(), tenantCompanyId(admin));
            ra.addFlashAttribute("successMsg", "面试已安排");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("msg", ex.getMessage());
        }
        return "redirect:/admin/recruitment/candidate?applyId=" + applyId;
    }

    @PostMapping("/interview/cancel")
    public String cancelInterview(@RequestParam Long interviewId,
                                  @RequestParam Integer applyId,
                                  @RequestParam(required = false) String reason,
                                  HttpSession session,
                                  RedirectAttributes ra) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        try {
            pipelineService.cancelInterview(interviewId, reason, admin.getUserId(), tenantCompanyId(admin));
            ra.addFlashAttribute("successMsg", "面试已取消");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("msg", ex.getMessage());
        }
        return "redirect:/admin/recruitment/candidate?applyId=" + applyId;
    }

    @PostMapping("/interview/feedback")
    public String interviewFeedback(@RequestParam Long interviewId,
                                    @RequestParam Integer applyId,
                                    @RequestParam(required = false) Integer score,
                                    @RequestParam(required = false) String feedback,
                                    HttpSession session,
                                    RedirectAttributes ra) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        try {
            pipelineService.completeInterview(interviewId, score, feedback, admin.getUserId(), tenantCompanyId(admin));
            ra.addFlashAttribute("successMsg", "面试反馈已保存");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("msg", ex.getMessage());
        }
        return "redirect:/admin/recruitment/candidate?applyId=" + applyId;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        prepareModel(model, session, "企业招聘", "招聘概览", "/admin/recruitment/dashboard");
        model.addAttribute("dashboard", pipelineService.companyDashboard(tenantCompanyId(admin)));
        return "admin/recruitment-dashboard";
    }

    private TbUsers currentAdmin(HttpSession session) {
        Object value = session.getAttribute("adminUser");
        if (value instanceof TbUsers user) return user;
        value = session.getAttribute("admin");
        return value instanceof TbUsers user ? user : null;
    }

    private Integer tenantCompanyId(TbUsers user) {
        if (user == null) {
            return null;
        }
        if (!Integer.valueOf(2).equals(user.getUserRole()) && rbacService.hasFullAccess(user)) {
            return null;
        }
        Integer directCompanyId = user.getCompanyId();
        if (directCompanyId != null && directCompanyId > 0) {
            return directCompanyId;
        }
        TbCompanyUser relation = companyUserMapper.selectOne(Wrappers.<TbCompanyUser>lambdaQuery()
                .eq(TbCompanyUser::getUserId, user.getUserId())
                .eq(TbCompanyUser::getMemberState, 1)
                .last("LIMIT 1"));
        return relation == null || relation.getCompanyId() == null ? -1 : relation.getCompanyId();
    }

    private void prepareModel(Model model, HttpSession session, String breadcrumbTitle, String breadcrumbSubtitle, String currentUrl) {
        TbUsers user = currentAdmin(session);
        String displayName = user.getUserRealname() == null || user.getUserRealname().isBlank()
                ? user.getUserLogname() : user.getUserRealname();
        model.addAttribute("user", user);
        model.addAttribute("displayName", displayName);
        model.addAttribute("displayInitial", displayName == null || displayName.isEmpty() ? "" : displayName.substring(0, 1));
        model.addAttribute("roleName", roleName(user.getUserRole()));
        model.addAttribute("menus", AdminController.menusFor(user.getUserRole()));
        model.addAttribute("breadcrumbTitle", breadcrumbTitle);
        model.addAttribute("breadcrumbSubtitle", breadcrumbSubtitle);
        model.addAttribute("currentUrl", currentUrl);
    }

    private String roleName(Integer role) {
        if (role == null) return "普通管理员";
        return switch (role) {
            case 1 -> "教师用户";
            case 2 -> "企业管理员";
            case 3 -> "系统管理员";
            default -> "系统管理员";
        };
    }
}
