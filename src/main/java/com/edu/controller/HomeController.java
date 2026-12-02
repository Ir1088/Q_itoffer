package com.edu.controller;

import com.edu.common.ApplicantCaptchaService;
import com.edu.common.ApplicantRememberMeService;
import com.edu.common.CategoryOptions;
import com.edu.common.CityCatalog;
import com.edu.common.JobCategoryCatalog;
import com.edu.common.rbac.ApplicantPortalRbacService;
import com.edu.entity.TbApplicant;
import com.edu.entity.TbCompany;
import com.edu.entity.TbJobapply;
import com.edu.entity.TbUsers;
import com.edu.service.TbApplicantService;
import com.edu.service.TbCompanyService;
import com.edu.service.TbJobService;
import com.edu.service.TbJobapplyService;
import com.edu.service.TbUsersService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HomeController {
    private final TbApplicantService applicantService;
    private final TbUsersService usersService;
    private final TbJobService jobService;
    private final TbJobapplyService jobapplyService;
    private final TbCompanyService companyService;
    private final ApplicantRememberMeService rememberMeService;
    private final ApplicantCaptchaService captchaService;
    private final ApplicantPortalRbacService applicantPortalRbacService;
    private final BCryptPasswordEncoder passwordEncoder;

    public HomeController(TbApplicantService applicantService, TbUsersService usersService,
                          TbJobService jobService, TbJobapplyService jobapplyService,
                          TbCompanyService companyService,
                          ApplicantRememberMeService rememberMeService,
                          ApplicantCaptchaService captchaService,
                          ApplicantPortalRbacService applicantPortalRbacService,
                          BCryptPasswordEncoder passwordEncoder) {
        this.applicantService = applicantService;
        this.usersService = usersService;
        this.jobService = jobService;
        this.jobapplyService = jobapplyService;
        this.companyService = companyService;
        this.rememberMeService = rememberMeService;
        this.captchaService = captchaService;
        this.applicantPortalRbacService = applicantPortalRbacService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/")
    public String index(@RequestParam(defaultValue = "") String keyword,
                        @RequestParam(defaultValue = "") String industry,
                        HttpSession session, Model model) {
        populateLandingPage(model, keyword, industry);
        boolean applicantLoggedIn = session.getAttribute("applicantId") instanceof Integer;
        model.addAttribute("applicantLoggedIn", applicantLoggedIn);
        model.addAttribute("loggedInEmail", session.getAttribute("applicantEmail"));
        populateApplicantPortalAccess(model, session);
        return "index";
    }

    @GetMapping("/jobs")
    public String jobs(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "") String industry,
                       @RequestParam(defaultValue = "") String city,
                       @RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(defaultValue = "recommend") String sort,
                       HttpSession session, Model model) {
        populateLandingPage(model, keyword, industry, city, page, size, sort, true);
        boolean applicantLoggedIn = session.getAttribute("applicantId") instanceof Integer;
        model.addAttribute("applicantLoggedIn", applicantLoggedIn);
        model.addAttribute("loggedInEmail", session.getAttribute("applicantEmail"));
        populateApplicantPortalAccess(model, session);
        return "jobs";
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (session.getAttribute("applicantId") != null) return "redirect:/";
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String account, @RequestParam String password,
                        @RequestParam(defaultValue = "") String captcha,
                        @RequestParam(defaultValue = "applicant") String selectedRole,
                        @RequestParam(defaultValue = "index") String loginSource,
                        @RequestParam(defaultValue = "false") boolean rememberPassword,
                        HttpServletRequest request, HttpServletResponse response,
                        HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        String captchaError = captchaService.validate(session, captcha);
        if (captchaError != null) {
            return loginFailure(model, account, selectedRole, loginSource, captchaError);
        }
        if ("applicant".equals(selectedRole)) {
            TbApplicant applicant = applicantService.login(account, password);
            if (applicant != null) {
                session.setAttribute("applicantId", applicant.getApplicantId());
                session.setAttribute("applicantEmail", applicant.getApplicantEmail());
                return "redirect:/";
            }
        } else {
            TbUsers user = usersService.login(account, password);
            boolean roleMatches = user != null && (("enterprise".equals(selectedRole) && Integer.valueOf(2).equals(user.getUserRole()))
                    || ("admin".equals(selectedRole) && Integer.valueOf(3).equals(user.getUserRole())));
            if (roleMatches) {
                setAdminSession(session, user);
                return "redirect:/admin/home";
            }
        }
        return loginFailure(model, account, selectedRole, loginSource, "账号、密码或所选身份不匹配，请检查后重试");
    }

    private String loginFailure(Model model, String account, String selectedRole, String loginSource, String error) {
        model.addAttribute("error", error);
        model.addAttribute("account", account);
        model.addAttribute("selectedRole", selectedRole);
        model.addAttribute("applicantLoggedIn", false);
        model.addAttribute("applicantPortalPermissions", Set.of());
        model.addAttribute("canViewApplicantSidebar", false);
        populateLandingPage(model, "", "");
        if ("login".equals(loginSource)) return "login";
        return "jobs".equals(loginSource) ? "jobs" : "index";
    }

    private void populateLandingPage(Model model, String keyword, String industry) {
        populateLandingPage(model, keyword, industry, "", 1, 10, "recommend", false);
    }

    private void populateLandingPage(Model model, String keyword, String industry, String city,
                                     int page, int size, String sort, boolean paginateJobs) {
        var openJobs = jobService.findOpenJobs();
        var activeCompanies = companyService.list().stream()
                .filter(company -> Integer.valueOf(1).equals(company.getCompanyState()))
                .toList();
        var companies = activeCompanies.stream()
                .collect(Collectors.toMap(TbCompany::getCompanyId, Function.identity()));
        String normalizedKeyword = keyword == null ? "" : keyword.trim().toLowerCase();
        String normalizedCity = CityCatalog.normalizeCity(city);
        String normalizedSort = normalizeJobSort(sort);
        Map<Integer, Long> applicationCounts = jobapplyService.list().stream()
                .filter(application -> application.getJobId() != null)
                .collect(Collectors.groupingBy(TbJobapply::getJobId, Collectors.counting()));
        var hotJobs = openJobs.stream()
                .filter(job -> companies.containsKey(job.getCompanyId()))
                .filter(job -> industry == null || industry.isBlank()
                        || industry.equals(companies.get(job.getCompanyId()).getCompanyIndustry()))
                .filter(job -> CityCatalog.matchesArea(job.getJobArea(), normalizedCity)
                        || CityCatalog.matchesArea(companies.get(job.getCompanyId()).getCompanyArea(), normalizedCity))
                .filter(job -> normalizedKeyword.isBlank()
                        || containsIgnoreCase(job.getJobName(), normalizedKeyword)
                        || containsIgnoreCase(job.getJobArea(), normalizedKeyword)
                        || containsIgnoreCase(companies.get(job.getCompanyId()).getCompanyName(), normalizedKeyword))
                .sorted(jobComparator(normalizedSort, applicationCounts))
                .toList();
        Set<Integer> matchedJobCompanyIds = hotJobs.stream()
                .map(com.edu.entity.TbJob::getCompanyId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        var featuredCompanies = activeCompanies.stream()
                .filter(company -> CityCatalog.matchesArea(company.getCompanyArea(), normalizedCity))
                .filter(company -> industry == null || industry.isBlank()
                        || industry.equals(company.getCompanyIndustry())
                        || matchedJobCompanyIds.contains(company.getCompanyId()))
                .filter(company -> normalizedKeyword.isBlank()
                        || containsIgnoreCase(company.getCompanyName(), normalizedKeyword)
                        || containsIgnoreCase(company.getCompanyArea(), normalizedKeyword)
                        || containsIgnoreCase(company.getCompanyIndustry(), normalizedKeyword)
                        || matchedJobCompanyIds.contains(company.getCompanyId()))
                .sorted(Comparator
                        .comparingInt((TbCompany company) -> parseViewCount(company.getCompanyViewnum())).reversed()
                        .thenComparing(company -> company.getCompanySort() == null ? Integer.MAX_VALUE : company.getCompanySort()))
                .toList();
        int safeSize = Math.min(Math.max(size, 5), 30);
        int totalItems = hotJobs.size();
        int totalPages = Math.max(1, (totalItems + safeSize - 1) / safeSize);
        int safePage = Math.min(Math.max(page, 1), totalPages);
        int fromIndex = (safePage - 1) * safeSize;
        int toIndex = Math.min(fromIndex + safeSize, totalItems);
        List<com.edu.entity.TbJob> visibleJobs = paginateJobs && totalItems > 0
                ? hotJobs.subList(fromIndex, toIndex) : hotJobs;

        model.addAttribute("hotJobs", visibleJobs);
        model.addAttribute("featuredJobs", hotJobs.stream()
                .filter(job -> isCatalogItJob(job, companies.get(job.getCompanyId())))
                .limit(6)
                .toList());
        model.addAttribute("companies", companies);
        model.addAttribute("applicationCounts", applicationCounts);
        model.addAttribute("featuredCompanies", featuredCompanies);
        model.addAttribute("popularCompanies", featuredCompanies.stream().limit(30).toList());
        model.addAttribute("openJobCount", openJobs.size());
        model.addAttribute("companyCount", companies.size());
        model.addAttribute("searchKeyword", keyword == null ? "" : keyword.trim());
        model.addAttribute("searchIndustry", industry == null ? "" : industry);
        model.addAttribute("searchCity", normalizedCity);
        model.addAttribute("currentCity", normalizedCity.isBlank() ? CityCatalog.NATIONAL : normalizedCity);
        model.addAttribute("searchSort", normalizedSort);
        model.addAttribute("searchJobCount", hotJobs.size());
        model.addAttribute("searchCompanyCount", featuredCompanies.size());
        model.addAttribute("pageCurrent", safePage);
        model.addAttribute("pageSize", safeSize);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        model.addAttribute("pageNumbers", pageNumbers(safePage, totalPages));
        model.addAttribute("cityHotList", CityCatalog.HOT_CITIES);
        model.addAttribute("cityProvinceGroups", CityCatalog.PROVINCES);
        model.addAttribute("industryCategories", CategoryOptions.INDUSTRIES);
        model.addAttribute("jobCategories", JobCategoryCatalog.GROUPS);
    }

    private String normalizeJobSort(String sort) {
        if ("newest".equals(sort) || "hiring".equals(sort)) {
            return sort;
        }
        return "recommend";
    }

    private Comparator<com.edu.entity.TbJob> jobComparator(String sort, Map<Integer, Long> applicationCounts) {
        Comparator<com.edu.entity.TbJob> newest = Comparator
                .comparing(com.edu.entity.TbJob::getJobId, Comparator.nullsLast(Comparator.reverseOrder()));
        if ("hiring".equals(sort)) {
            return Comparator
                    .comparing((com.edu.entity.TbJob job) -> job.getJobHiringnum() == null ? 0 : job.getJobHiringnum(), Comparator.reverseOrder())
                    .thenComparing(newest);
        }
        if ("newest".equals(sort)) {
            return newest;
        }
        return Comparator
                .comparingLong((com.edu.entity.TbJob job) -> applicationCounts.getOrDefault(job.getJobId(), 0L)).reversed()
                .thenComparing(job -> job.getJobHiringnum() == null ? 0 : job.getJobHiringnum(), Comparator.reverseOrder())
                .thenComparing(newest);
    }

    private List<Integer> pageNumbers(int current, int totalPages) {
        int start = Math.max(1, current - 2);
        int end = Math.min(totalPages, current + 2);
        return java.util.stream.IntStream.rangeClosed(start, end).boxed().toList();
    }

    private boolean containsIgnoreCase(String value, String normalizedKeyword) {
        return value != null && value.toLowerCase().contains(normalizedKeyword);
    }

    private boolean isCatalogItJob(com.edu.entity.TbJob job, TbCompany company) {
        if (job == null || company == null || job.getJobName() == null) {
            return false;
        }
        return JobCategoryCatalog.GROUPS.stream()
                .filter(group -> Objects.equals(group.industry(), company.getCompanyIndustry()))
                .flatMap(group -> group.jobs().stream())
                .anyMatch(catalogJob -> job.getJobName().contains(catalogJob));
    }

    private void populateApplicantPortalAccess(Model model, HttpSession session) {
        Object id = session.getAttribute("applicantId");
        Integer applicantId = id instanceof Integer ? (Integer) id : null;
        Set<String> permissions = applicantPortalRbacService.permissionsFor(applicantId);
        model.addAttribute("applicantPortalPermissions", permissions);
        model.addAttribute("canViewApplicantSidebar",
                permissions.contains(ApplicantPortalRbacService.APPLICANT_HOME_SIDEBAR));
    }

    private int parseViewCount(String value) {
        try {
            return value == null || value.isBlank() ? 0 : Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    @GetMapping("/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response, HttpSession session) {
        rememberMeService.forget(request, response);
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/account/password")
    public String passwordPage(HttpSession session, Model model) {
        if (session.getAttribute("adminUser") == null && session.getAttribute("applicantId") == null) return "redirect:/";
        boolean isAdmin = session.getAttribute("adminUser") != null;
        model.addAttribute("isAdmin", isAdmin);
        if (isAdmin) {
            addAdminLayout(model, session);
            model.addAttribute("breadcrumbTitle", "账号中心");
            model.addAttribute("breadcrumbSubtitle", "修改密码");
            model.addAttribute("currentUrl", "/account/password");
        }
        return "account/password";
    }

    @PostMapping("/account/password")
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 HttpSession session, Model model) {
        boolean isAdmin = session.getAttribute("adminUser") != null;
        model.addAttribute("isAdmin", isAdmin);
        if (isAdmin) {
            addAdminLayout(model, session);
            model.addAttribute("breadcrumbTitle", "账号中心");
            model.addAttribute("breadcrumbSubtitle", "修改密码");
            model.addAttribute("currentUrl", "/account/password");
        }
        if (newPassword.length() < 6 || !newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "新密码至少 6 位，且两次输入必须一致");
            return "account/password";
        }
        if (isAdmin) {
            TbUsers user = (TbUsers) session.getAttribute("adminUser");
            TbUsers current = usersService.getById(user.getUserId());
            if (current == null || usersService.login(current.getUserLogname(), currentPassword) == null) {
                model.addAttribute("error", "当前密码不正确");
                return "account/password";
            }
            current.setUserPwd(passwordEncoder.encode(newPassword));
            usersService.updateById(current);
            setAdminSession(session, current);
        } else {
            Object id = session.getAttribute("applicantId");
            if (!(id instanceof Integer applicantId)) return "redirect:/";
            TbApplicant applicant = applicantService.getById(applicantId);
            if (applicant == null || !Objects.equals(applicant.getApplicantPwd(), currentPassword)) {
                model.addAttribute("error", "当前密码不正确");
                return "account/password";
            }
            applicant.setApplicantPwd(newPassword);
            applicantService.updateById(applicant);
        }
        model.addAttribute("message", "密码修改成功，下次登录请使用新密码");
        return "account/password";
    }

    private void setAdminSession(HttpSession session, TbUsers user) {
        session.setAttribute("adminUser", user);
        session.setAttribute("admin", user);
    }

    private void addAdminLayout(Model model, HttpSession session) {
        TbUsers user = (TbUsers) session.getAttribute("adminUser");
        if (user == null) return;
        String displayName = user.getUserRealname() == null || user.getUserRealname().isBlank()
                ? user.getUserLogname() : user.getUserRealname();
        model.addAttribute("user", user);
        model.addAttribute("displayName", displayName);
        model.addAttribute("displayInitial", displayName == null || displayName.isEmpty()
                ? "" : displayName.substring(0, 1));
        model.addAttribute("roleName", user.getUserRole() == null ? "系统管理员" :
                switch (user.getUserRole()) {
                    case 1 -> "教师用户";
                    case 2 -> "企业管理员";
                    case 3 -> "系统管理员";
                    default -> "系统管理员";
                });
        model.addAttribute("menus", com.edu.controller.admin.AdminController.menusFor(user.getUserRole()));
    }
}
