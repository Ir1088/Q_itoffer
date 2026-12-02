package com.edu.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.edu.common.rbac.RbacService;
import com.edu.dto.admin.CandidateSearchDTO;
import com.edu.entity.TbCompanyUser;
import com.edu.entity.TbJob;
import com.edu.entity.TbUsers;
import com.edu.mapper.TbCompanyUserMapper;
import com.edu.service.TalentPoolFacadeService;
import com.edu.service.TbJobService;
import com.edu.service.TbUsersService;
import com.edu.vo.TalentPoolPageVO;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/talent-pools")
public class AdminTalentPoolController {
    private final TalentPoolFacadeService talentPoolService;
    private final TbJobService jobService;
    private final TbUsersService usersService;
    private final TbCompanyUserMapper companyUserMapper;
    private final RbacService rbacService;

    public AdminTalentPoolController(TalentPoolFacadeService talentPoolService,
                                     TbJobService jobService,
                                     TbUsersService usersService,
                                     TbCompanyUserMapper companyUserMapper,
                                     RbacService rbacService) {
        this.talentPoolService = talentPoolService;
        this.jobService = jobService;
        this.usersService = usersService;
        this.companyUserMapper = companyUserMapper;
        this.rbacService = rbacService;
    }

    @GetMapping
    public String index(CandidateSearchDTO search,
                        @RequestParam(required = false) Integer matchJobId,
                        HttpSession session,
                        Model model,
                        RedirectAttributes ra) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        Integer companyId = tenantCompanyId(admin);
        if (companyId == null || companyId <= 0) {
            ra.addFlashAttribute("msg", "当前账号未绑定企业，无法使用企业人才库");
            return "redirect:/admin/home";
        }
        prepareModel(model, session, "企业职位管理", "企业人才库", "/admin/talent-pools");
        model.addAttribute("search", search);
        model.addAttribute("matchJobId", matchJobId);
        try {
            model.addAttribute("pools", talentPoolService.pools(companyId));
            model.addAttribute("tags", talentPoolService.tags(companyId));
            model.addAttribute("savedSearches", talentPoolService.savedSearches(companyId, admin.getUserId()));
            model.addAttribute("candidatePage", talentPoolService.candidates(companyId, search, matchJobId));
        } catch (RuntimeException ex) {
            model.addAttribute("msg", ex.getMessage() == null ? "企业人才库数据加载失败，请检查人才库相关数据库表。" : ex.getMessage());
            model.addAttribute("pools", java.util.List.of());
            model.addAttribute("tags", java.util.List.of());
            model.addAttribute("savedSearches", java.util.List.of());
            model.addAttribute("candidatePage", emptyCandidatePage(search));
        }
        model.addAttribute("stages", com.edu.enums.RecruitmentStage.values());
        model.addAttribute("openJobs", jobService.list(Wrappers.<TbJob>lambdaQuery()
                .eq(TbJob::getCompanyId, companyId)
                .eq(TbJob::getJobState, 0)
                .orderByDesc(TbJob::getJobId)));
        return "admin/talent-pools";
    }

    private TalentPoolPageVO emptyCandidatePage(CandidateSearchDTO search) {
        TalentPoolPageVO page = new TalentPoolPageVO();
        page.setRecords(java.util.List.of());
        page.setTotal(0);
        page.setPage(search == null ? 1 : search.getPage());
        page.setSize(search == null ? 12 : search.getSize());
        page.setPages(1);
        return page;
    }

    @PostMapping("/pool")
    public String createPool(@RequestParam String name,
                             @RequestParam(required = false) String description,
                             @RequestParam(defaultValue = "STATIC") String poolType,
                             HttpSession session,
                             RedirectAttributes ra) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        try {
            talentPoolService.createPool(tenantCompanyId(admin), admin.getUserId(), name, description, poolType);
            ra.addFlashAttribute("successMsg", "人才库已创建");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("msg", ex.getMessage());
        }
        return "redirect:/admin/talent-pools";
    }

    @PostMapping("/pool/delete")
    public String deletePool(@RequestParam Long poolId, HttpSession session, RedirectAttributes ra) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        try {
            talentPoolService.deletePool(tenantCompanyId(admin), poolId);
            ra.addFlashAttribute("successMsg", "人才库已删除");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("msg", ex.getMessage());
        }
        return "redirect:/admin/talent-pools";
    }

    @PostMapping("/candidate/add")
    public String addCandidate(@RequestParam Long poolId,
                               @RequestParam Integer candidateId,
                               @RequestParam(required = false) Integer applicationId,
                               @RequestParam(required = false) String remark,
                               @RequestParam(required = false) String returnTo,
                               HttpSession session,
                               RedirectAttributes ra) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        try {
            talentPoolService.addCandidateToPool(tenantCompanyId(admin), admin.getUserId(), poolId, candidateId, applicationId, remark);
            ra.addFlashAttribute("successMsg", "候选人已加入人才库");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("msg", ex.getMessage());
        }
        return redirectTo(returnTo, "/admin/talent-pools");
    }

    @PostMapping("/candidate/remove")
    public String removeCandidate(@RequestParam Long poolId,
                                  @RequestParam Integer candidateId,
                                  HttpSession session,
                                  RedirectAttributes ra) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        try {
            talentPoolService.removeCandidateFromPool(tenantCompanyId(admin), admin.getUserId(), poolId, candidateId);
            ra.addFlashAttribute("successMsg", "候选人已移出人才库");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("msg", ex.getMessage());
        }
        return "redirect:/admin/talent-pools?poolId=" + poolId;
    }

    @PostMapping("/tag")
    public String createTag(@RequestParam String name,
                            @RequestParam(defaultValue = "mint") String color,
                            HttpSession session,
                            RedirectAttributes ra) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        try {
            talentPoolService.createTag(tenantCompanyId(admin), admin.getUserId(), name, color);
            ra.addFlashAttribute("successMsg", "标签已创建");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("msg", ex.getMessage());
        }
        return "redirect:/admin/talent-pools";
    }

    @PostMapping("/tag/delete")
    public String deleteTag(@RequestParam Long tagId, HttpSession session, RedirectAttributes ra) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        try {
            talentPoolService.deleteTag(tenantCompanyId(admin), tagId);
            ra.addFlashAttribute("successMsg", "标签已删除");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("msg", ex.getMessage());
        }
        return "redirect:/admin/talent-pools";
    }

    @PostMapping("/tag/assign")
    public String assignTag(@RequestParam Integer candidateId,
                            @RequestParam(required = false) Integer applicationId,
                            @RequestParam Long tagId,
                            @RequestParam(required = false) String returnTo,
                            HttpSession session,
                            RedirectAttributes ra) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        try {
            talentPoolService.assignTag(tenantCompanyId(admin), admin.getUserId(), candidateId, applicationId, tagId);
            ra.addFlashAttribute("successMsg", "标签已添加");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("msg", ex.getMessage());
        }
        return redirectTo(returnTo, "/admin/talent-pools");
    }

    @PostMapping("/tag/remove")
    public String removeTag(@RequestParam Integer candidateId,
                            @RequestParam Long tagId,
                            @RequestParam(required = false) String returnTo,
                            HttpSession session,
                            RedirectAttributes ra) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        try {
            talentPoolService.removeTag(tenantCompanyId(admin), admin.getUserId(), candidateId, tagId);
            ra.addFlashAttribute("successMsg", "标签已移除");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("msg", ex.getMessage());
        }
        return redirectTo(returnTo, "/admin/talent-pools");
    }

    @PostMapping("/invite")
    public String invite(@RequestParam Integer candidateId,
                         @RequestParam Integer jobId,
                         @RequestParam(required = false) String content,
                         @RequestParam(required = false) String returnTo,
                         HttpSession session,
                         RedirectAttributes ra) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        try {
            talentPoolService.inviteCandidate(tenantCompanyId(admin), admin.getUserId(), candidateId, jobId, content);
            ra.addFlashAttribute("successMsg", "职位邀请已发送");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("msg", ex.getMessage());
        }
        return redirectTo(returnTo, "/admin/talent-pools");
    }

    @PostMapping("/search/save")
    public String saveSearch(@RequestParam String name,
                             CandidateSearchDTO search,
                             HttpSession session,
                             RedirectAttributes ra) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        try {
            talentPoolService.saveSearch(tenantCompanyId(admin), admin.getUserId(), name, search);
            ra.addFlashAttribute("successMsg", "搜索条件已保存");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("msg", ex.getMessage());
        }
        return "redirect:/admin/talent-pools";
    }

    @PostMapping("/search/delete")
    public String deleteSearch(@RequestParam Long id, HttpSession session, RedirectAttributes ra) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        try {
            talentPoolService.deleteSavedSearch(tenantCompanyId(admin), admin.getUserId(), id);
            ra.addFlashAttribute("successMsg", "保存搜索已删除");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("msg", ex.getMessage());
        }
        return "redirect:/admin/talent-pools";
    }

    private TbUsers currentAdmin(HttpSession session) {
        Object value = session.getAttribute("adminUser");
        if (value instanceof TbUsers user) return refreshAdmin(session, user);
        value = session.getAttribute("admin");
        return value instanceof TbUsers user ? refreshAdmin(session, user) : null;
    }

    private TbUsers refreshAdmin(HttpSession session, TbUsers sessionUser) {
        if (sessionUser == null || sessionUser.getUserId() == null) {
            return sessionUser;
        }
        TbUsers freshUser = usersService.getById(sessionUser.getUserId());
        if (freshUser == null) {
            return sessionUser;
        }
        session.setAttribute("adminUser", freshUser);
        session.setAttribute("admin", freshUser);
        return freshUser;
    }

    private Integer tenantCompanyId(TbUsers user) {
        if (user == null) {
            return null;
        }
        if (!Integer.valueOf(2).equals(user.getUserRole()) && rbacService.hasFullAccess(user)) {
            return user.getCompanyId();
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

    private String redirectTo(String returnTo, String fallback) {
        if (returnTo != null && returnTo.startsWith("/admin/") && !returnTo.contains("\r") && !returnTo.contains("\n")) {
            return "redirect:" + returnTo;
        }
        return "redirect:" + fallback;
    }
}
