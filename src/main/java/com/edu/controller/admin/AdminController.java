package com.edu.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.common.listener.AdminSessionListener;
import com.edu.common.rbac.RbacService;
import com.edu.dto.admin.ApplyListDTO;
import com.edu.dto.admin.JobListDTO;
import com.edu.dto.admin.OnlineUserDTO;
import com.edu.entity.TbApplicant;
import com.edu.entity.TbCompany;
import com.edu.entity.TbJob;
import com.edu.entity.TbJobapply;
import com.edu.entity.TbResumeBasicinfo;
import com.edu.entity.TbResumeProjectExperience;
import com.edu.entity.TbCompanyUser;
import com.edu.entity.TbUsers;
import com.edu.enums.RecruitmentStage;
import com.edu.mapper.TbCompanyUserMapper;
import com.edu.mapper.TbJobapplyMapper;
import com.edu.mapper.TbResumeBasicinfoMapper;
import com.edu.service.TbApplicantService;
import com.edu.service.ApplicationDashboardService;
import com.edu.service.TbCompanyService;
import com.edu.service.TbJobService;
import com.edu.service.TbJobapplyService;
import com.edu.service.TbResumeBasicinfoService;
import com.edu.service.TbResumeProjectExperienceService;
import com.edu.service.TbUsersService;
import com.edu.vo.AdminApplicationDashboardVO;
import jakarta.servlet.http.HttpSession;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.function.LongSupplier;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final Logger log = LoggerFactory.getLogger(AdminController.class);

    private final TbUsersService tbUsersService;
    private final TbJobService tbJobService;
    private final TbCompanyService tbCompanyService;
    private final TbApplicantService tbApplicantService;
    private final TbJobapplyService tbJobapplyService;
    private final TbResumeBasicinfoService tbResumeBasicinfoService;
    private final TbResumeProjectExperienceService tbResumeProjectExperienceService;
    private final TbJobapplyMapper tbJobapplyMapper;
    private final TbResumeBasicinfoMapper tbResumeBasicinfoMapper;
    private final TbCompanyUserMapper companyUserMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final RbacService rbacService;
    private final ApplicationDashboardService applicationDashboardService;

    @Value("${admin.profile.password-placeholder}")
    private String profilePasswordPlaceholder;

    public AdminController(TbUsersService tbUsersService, TbJobService tbJobService,
                           TbCompanyService tbCompanyService, TbApplicantService tbApplicantService,
                           TbJobapplyService tbJobapplyService,
                           TbResumeBasicinfoService tbResumeBasicinfoService,
                           TbResumeProjectExperienceService tbResumeProjectExperienceService,
                           TbJobapplyMapper tbJobapplyMapper,
                           TbResumeBasicinfoMapper tbResumeBasicinfoMapper,
                           TbCompanyUserMapper companyUserMapper,
                           BCryptPasswordEncoder passwordEncoder,
                           RbacService rbacService,
                           ApplicationDashboardService applicationDashboardService) {
        this.tbUsersService = tbUsersService;
        this.tbJobService = tbJobService;
        this.tbCompanyService = tbCompanyService;
        this.tbApplicantService = tbApplicantService;
        this.tbJobapplyService = tbJobapplyService;
        this.tbResumeBasicinfoService = tbResumeBasicinfoService;
        this.tbResumeProjectExperienceService = tbResumeProjectExperienceService;
        this.tbJobapplyMapper = tbJobapplyMapper;
        this.tbResumeBasicinfoMapper = tbResumeBasicinfoMapper;
        this.companyUserMapper = companyUserMapper;
        this.passwordEncoder = passwordEncoder;
        this.rbacService = rbacService;
        this.applicationDashboardService = applicationDashboardService;
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        return currentAdmin(session) == null ? "admin/login" : "redirect:/admin/home";
    }

    @PostMapping("/login")
    public String login(@RequestParam(required = false) String username,
                        @RequestParam(required = false) String loginName,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {
        String account = loginName != null && !loginName.isBlank() ? loginName : username;
        TbUsers user = tbUsersService.login(account, password);
        if (user == null) {
            model.addAttribute("error", "账号或密码错误，或该账号已被停用");
            model.addAttribute("loginName", account);
            return "admin/login";
        }
        setAdminSession(session, user);
        AdminSessionListener.add(session.getId(), new OnlineUserDTO(
                session.getId(), user.getUserLogname(), user.getUserId(), user.getUserRealname(), user.getUserRole()));
        return "redirect:/admin/home";
    }

    @GetMapping({ "", "/home" })
    public String home(HttpSession session, Model model) {
        TbUsers user = currentAdmin(session);
        if (user == null) return "redirect:/admin/login";
        prepareModel(model, session, "管理控制台", "系统首页", "/admin/home");
        model.addAttribute("jobCount", safeCount("job", tbJobService::count));
        model.addAttribute("companyCount", safeCount("company", tbCompanyService::count));
        model.addAttribute("applicantCount", safeCount("applicant", tbApplicantService::count));
        model.addAttribute("applyCount", safeCount("apply", tbJobapplyService::count));
        model.addAttribute("onlineCount", AdminSessionListener.count());
        model.addAttribute("dashboard", applicationDashboardService.adminDashboard());
        return "admin/home";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (currentAdmin(session) == null) return "redirect:/admin/login";
        prepareModel(model, session, "管理控制台", "运行概览", "/admin/dashboard");
        model.addAttribute("jobCount", safeCount("job", tbJobService::count));
        model.addAttribute("companyCount", safeCount("company", tbCompanyService::count));
        model.addAttribute("applicantCount", safeCount("applicant", tbApplicantService::count));
        model.addAttribute("applyCount", safeCount("apply", tbJobapplyService::count));
        model.addAttribute("onlineCount", AdminSessionListener.count());
        model.addAttribute("dashboard", applicationDashboardService.adminDashboard());
        return "admin/index";
    }

    @GetMapping("/dashboard/api")
    @ResponseBody
    public AdminApplicationDashboardVO dashboardApi(HttpSession session) {
        if (currentAdmin(session) == null) {
            throw new IllegalStateException("请先登录后台账号");
        }
        return applicationDashboardService.adminDashboard();
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        AdminSessionListener.remove(session.getId());
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/resume/list")
    public String resumeList(@RequestParam(required = false) String keyword,
                             @RequestParam(required = false) String educationLevel,
                             @RequestParam(required = false) String gender,
                             @RequestParam(defaultValue = "1") int page,
                             @RequestParam(defaultValue = "10") int size,
                             Model model, HttpSession session) {
        if (currentAdmin(session) == null) return "redirect:/admin/login";
        prepareModel(model, session, "简历管理", "简历查询", "/admin/resume/list");
        IPage<TbResumeBasicinfo> pageResult = tbResumeBasicinfoMapper.selectResumePage(
                new Page<>(page, size), keyword, educationLevel, gender);
        model.addAttribute("page", pageResult);
        model.addAttribute("keyword", keyword);
        model.addAttribute("educationLevel", educationLevel);
        model.addAttribute("gender", gender);
        return "admin/resume-list";
    }

    @GetMapping("/resume/detail")
    public String resumeDetail(@RequestParam Integer basicinfoId, Model model, HttpSession session) {
        if (currentAdmin(session) == null) return "redirect:/admin/login";
        prepareModel(model, session, "简历管理", "简历详情", "/admin/resume/list");
        TbResumeBasicinfo resume = tbResumeBasicinfoService.getById(basicinfoId);
        if (resume == null) return "redirect:/admin/resume/list";
        model.addAttribute("resume", resume);
        List<TbResumeProjectExperience> projects = tbResumeProjectExperienceService.list(
                new LambdaQueryWrapper<TbResumeProjectExperience>()
                        .eq(TbResumeProjectExperience::getBasicinfoId, basicinfoId));
        model.addAttribute("projects", projects);
        TbApplicant applicant = tbApplicantService.getById(resume.getApplicantId());
        model.addAttribute("applicant", applicant);
        return "admin/resume-detail";
    }

    @PostMapping("/resume/delete")
    public String deleteResume(@RequestParam Integer basicinfoId, RedirectAttributes ra) {
        tbResumeProjectExperienceService.remove(
                new LambdaQueryWrapper<TbResumeProjectExperience>()
                        .eq(TbResumeProjectExperience::getBasicinfoId, basicinfoId));
        tbResumeBasicinfoService.removeById(basicinfoId);
        ra.addFlashAttribute("successMsg", "简历删除成功！");
        return "redirect:/admin/resume/list";
    }

    @PostMapping("/resume/batchDelete")
    public String batchDeleteResume(@RequestParam List<Integer> ids, RedirectAttributes ra) {
        if (ids != null && !ids.isEmpty()) {
            for (Integer basicinfoId : ids) {
                tbResumeProjectExperienceService.remove(
                        new LambdaQueryWrapper<TbResumeProjectExperience>()
                                .eq(TbResumeProjectExperience::getBasicinfoId, basicinfoId));
            }
            tbResumeBasicinfoService.removeByIds(ids);
            ra.addFlashAttribute("successMsg", "已删除 " + ids.size() + " 条简历！");
        }
        return "redirect:/admin/resume/list";
    }

    @GetMapping("/user/list")
    public String userList(@RequestParam(required = false) String keyword,
                           @RequestParam(defaultValue = "1") int page,
                           @RequestParam(defaultValue = "10") int size,
                           Model model, HttpSession session) {
        if (currentAdmin(session) == null) return "redirect:/admin/login";
        prepareModel(model, session, "用户管理", "用户列表", "/admin/user/list");
        LambdaQueryWrapper<TbUsers> qw = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            qw.like(TbUsers::getUserLogname, keyword).or().like(TbUsers::getUserRealname, keyword);
        }
        qw.orderByDesc(TbUsers::getUserId);
        Page<TbUsers> pageResult = tbUsersService.page(new Page<>(page, size), qw);
        model.addAttribute("page", pageResult);
        model.addAttribute("keyword", keyword);
        return "admin/user-list";
    }

    @PostMapping("/user/toggleState")
    public String toggleUserState(@RequestParam Integer userId, @RequestParam Integer state) {
        TbUsers user = tbUsersService.getById(userId);
        if (user != null) {
            user.setUserState(state);
            tbUsersService.updateById(user);
        }
        return "redirect:/admin/user/list";
    }

    @GetMapping("/user/add")
    public String userAddPage(HttpSession session, Model model) {
        if (currentAdmin(session) == null) return "redirect:/admin/login";
        prepareModel(model, session, "用户管理", "新增管理员", "/admin/user/list");
        return "admin/user-form";
    }

    @PostMapping("/user/save")
    public String saveUser(@RequestParam String userLogname,
                           @RequestParam String userPwd,
                           @RequestParam String userRealname,
                           @RequestParam String userEmail,
                           @RequestParam Integer userRole,
                           Model model, HttpSession session) {
        if (currentAdmin(session) == null) return "redirect:/admin/login";
        prepareModel(model, session, "用户管理", "新增管理员", "/admin/user/list");
        LambdaQueryWrapper<TbUsers> qw = new LambdaQueryWrapper<>();
        qw.eq(TbUsers::getUserLogname, userLogname);
        if (tbUsersService.count(qw) > 0) {
            model.addAttribute("msg", "用户名已存在！");
            model.addAttribute("userLogname", userLogname);
            model.addAttribute("userRealname", userRealname);
            model.addAttribute("userEmail", userEmail);
            model.addAttribute("userRole", userRole);
            return "admin/user-form";
        }
        TbUsers user = new TbUsers();
        user.setUserLogname(userLogname);
        user.setUserPwd(passwordEncoder.encode(userPwd));
        user.setUserRealname(userRealname);
        user.setUserEmail(userEmail);
        user.setUserRole(userRole);
        user.setUserState(0);
        tbUsersService.save(user);
        rbacService.evictUserPermissions(user.getUserId());
        return "redirect:/admin/user/list";
    }

    @GetMapping("/user/edit")
    public String userEditPage(@RequestParam Integer userId, Model model, HttpSession session) {
        if (currentAdmin(session) == null) return "redirect:/admin/login";
        prepareModel(model, session, "用户管理", "编辑管理员", "/admin/user/list");
        TbUsers user = tbUsersService.getById(userId);
        if (user == null) return "redirect:/admin/user/list";
        model.addAttribute("editingUser", user);
        return "admin/user-form";
    }

    @PostMapping("/user/update")
    public String updateUser(@RequestParam Integer userId,
                             @RequestParam String userLogname,
                             @RequestParam(required = false) String userPwd,
                             @RequestParam String userRealname,
                             @RequestParam String userEmail,
                             @RequestParam Integer userRole,
                             Model model, HttpSession session) {
        if (currentAdmin(session) == null) return "redirect:/admin/login";
        prepareModel(model, session, "用户管理", "编辑管理员", "/admin/user/list");
        TbUsers user = tbUsersService.getById(userId);
        if (user == null) return "redirect:/admin/user/list";
        LambdaQueryWrapper<TbUsers> qw = new LambdaQueryWrapper<>();
        qw.eq(TbUsers::getUserLogname, userLogname);
        qw.ne(TbUsers::getUserId, userId);
        if (tbUsersService.count(qw) > 0) {
            model.addAttribute("msg", "用户名已被其他账号占用！");
            model.addAttribute("editingUser", user);
            return "admin/user-form";
        }
        user.setUserLogname(userLogname);
        if (userPwd != null && !userPwd.trim().isEmpty()) user.setUserPwd(passwordEncoder.encode(userPwd));
        user.setUserRealname(userRealname);
        user.setUserEmail(userEmail);
        user.setUserRole(userRole);
        tbUsersService.updateById(user);
        rbacService.evictUserPermissions(user.getUserId());
        return "redirect:/admin/user/list";
    }

    @PostMapping("/user/delete")
    public String deleteUser(@RequestParam Integer userId) {
        tbUsersService.removeById(userId);
        rbacService.evictUserPermissions(userId);
        return "redirect:/admin/user/list";
    }

    @GetMapping("/profile")
    public String profilePage(HttpSession session, Model model) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        prepareModel(model, session, "账号中心", "个人资料", "/admin/profile");
        TbUsers user = tbUsersService.getById(admin.getUserId());
        model.addAttribute("user", user);
        return "admin/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String userLogname,
                                @RequestParam String userRealname,
                                @RequestParam String userEmail,
                                HttpSession session,
                                Model model) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        prepareModel(model, session, "账号中心", "个人资料", "/admin/profile");
        TbUsers user = tbUsersService.getById(admin.getUserId());
        LambdaQueryWrapper<TbUsers> qw = new LambdaQueryWrapper<>();
        qw.eq(TbUsers::getUserLogname, userLogname);
        qw.ne(TbUsers::getUserId, user.getUserId());
        if (tbUsersService.count(qw) > 0) {
            model.addAttribute("msg", "用户名已被其他账号占用！");
            model.addAttribute("user", user);
            return "admin/profile";
        }
        user.setUserLogname(userLogname);
        user.setUserRealname(userRealname);
        user.setUserEmail(userEmail);
        tbUsersService.updateById(user);
        rbacService.evictUserPermissions(user.getUserId());
        setAdminSession(session, user);
        model.addAttribute("successMsg", "个人信息修改成功！");
        model.addAttribute("user", user);
        return "admin/profile";
    }

    @GetMapping("/apply/list")
    public String applyList(@RequestParam(required = false) String keyword,
                            @RequestParam(defaultValue = "1") int page,
                            @RequestParam(defaultValue = "10") int size,
                            Model model, HttpSession session) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        prepareModel(model, session, "企业职位管理", "职位申请查看", "/admin/apply/list");
        Integer tenantCompanyId = tenantCompanyId(admin);
        IPage<ApplyListDTO> pageResult = tbJobapplyMapper.selectApplyPage(
                new Page<>(page, size), keyword, tenantCompanyId);
        model.addAttribute("page", pageResult);
        model.addAttribute("keyword", keyword);
        return "admin/apply-list";
    }

    @PostMapping("/apply/delete")
    public String deleteApply(@RequestParam Integer applyId, HttpSession session, RedirectAttributes ra) {
        if (currentAdmin(session) == null) return "redirect:/admin/login";
        TbJobapply apply = tbJobapplyService.getById(applyId);
        Integer tenantCompanyId = tenantCompanyId(currentAdmin(session));
        if (apply == null) {
            ra.addFlashAttribute("msg", "申请记录不存在！");
            return "redirect:/admin/apply/list";
        }
        if (!canManageApply(apply, tenantCompanyId)) {
            ra.addFlashAttribute("msg", "无权操作该申请记录！");
            return "redirect:/admin/apply/list";
        }
        if (tenantCompanyId != null) {
            TbJob job = tbJobService.getById(apply.getJobId());
            if (job == null || !tenantCompanyId.equals(job.getCompanyId())) {
                ra.addFlashAttribute("msg", "无权操作该申请记录！");
                return "redirect:/admin/apply/list";
            }
        }
        tbJobapplyService.removeById(applyId);
        ra.addFlashAttribute("successMsg", "申请记录已删除！");
        return "redirect:/admin/apply/list";
    }

    @GetMapping("/apply/resume")
    public String viewApplyResume(@RequestParam Integer applyId, HttpSession session, Model model, RedirectAttributes ra) {
        if (currentAdmin(session) == null) return "redirect:/admin/login";
        TbJobapply apply = tbJobapplyService.getById(applyId);
        Integer tenantCompanyId = tenantCompanyId(currentAdmin(session));
        if (apply == null || !canManageApply(apply, tenantCompanyId)) {
            ra.addFlashAttribute("msg", "无法查看该申请对应的简历！");
            return "redirect:/admin/apply/list";
        }
        TbResumeBasicinfo resume = tbResumeBasicinfoService.findByApplicantId(apply.getApplicantId());
        if (resume == null) {
            ra.addFlashAttribute("msg", "该求职者还没有提交简历信息！");
            return "redirect:/admin/apply/list";
        }
        prepareModel(model, session, "企业职位管理", "申请简历", "/admin/apply/list");
        List<TbResumeProjectExperience> projects = tbResumeProjectExperienceService.list(
                new LambdaQueryWrapper<TbResumeProjectExperience>()
                        .eq(TbResumeProjectExperience::getBasicinfoId, resume.getBasicinfoId()));
        model.addAttribute("resume", resume);
        model.addAttribute("projects", projects);
        model.addAttribute("applicant", tbApplicantService.getById(resume.getApplicantId()));
        return "admin/resume-detail";
    }

    @PostMapping("/apply/status")
    public String updateApplyStatus(@RequestParam Integer applyId,
                                    @RequestParam Integer applyState,
                                    HttpSession session,
                                    RedirectAttributes ra) {
        if (currentAdmin(session) == null) return "redirect:/admin/login";
        TbJobapply apply = tbJobapplyService.getById(applyId);
        Integer tenantCompanyId = tenantCompanyId(currentAdmin(session));
        if (apply == null || !canManageApply(apply, tenantCompanyId)) {
            ra.addFlashAttribute("msg", "无法处理该申请记录！");
            return "redirect:/admin/apply/list";
        }
        if (applyState == null || applyState < 1 || applyState > 3) {
            ra.addFlashAttribute("msg", "申请状态不正确！");
            return "redirect:/admin/apply/list";
        }
        apply.setApplyState(applyState);
        RecruitmentStage stage = RecruitmentStage.fromLegacyState(applyState);
        apply.setRecruitmentStage(stage.getCode());
        apply.setStageUpdatedAt(new java.util.Date());
        apply.setPipelineVersion(apply.getPipelineVersion() == null ? 1 : apply.getPipelineVersion() + 1);
        tbJobapplyService.updateById(apply);
        ra.addFlashAttribute("successMsg", switch (applyState) {
            case 1 -> "已标记为企业已查看！";
            case 2 -> "已通过该申请！";
            case 3 -> "已拒绝该申请！";
            default -> "申请状态已更新！";
        });
        return "redirect:/admin/apply/list";
    }

    private boolean canManageApply(TbJobapply apply, Integer tenantCompanyId) {
        if (apply == null) return false;
        if (tenantCompanyId == null) return true;
        TbJob job = tbJobService.getById(apply.getJobId());
        return job != null && tenantCompanyId.equals(job.getCompanyId());
    }

    @GetMapping("/job/list")
    public String jobList(@RequestParam(required = false) Integer companyId,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size,
                          Model model, HttpSession session) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        prepareModel(model, session, "企业职位管理", "职位管理", "/admin/job/list");
        Integer tenantCompanyId = tenantCompanyId(admin);
        if (tenantCompanyId != null) {
            companyId = tenantCompanyId;
        }
        List<TbCompany> companies = tenantCompanyId == null
                ? tbCompanyService.list()
                : tbCompanyService.list(new LambdaQueryWrapper<TbCompany>().eq(TbCompany::getCompanyId, tenantCompanyId));
        model.addAttribute("companies", companies);
        IPage<JobListDTO> pageResult = tbJobService.selectJobPage(new Page<>(page, size), companyId, keyword, tenantCompanyId);
        model.addAttribute("page", pageResult);
        model.addAttribute("companyId", companyId);
        model.addAttribute("keyword", keyword);
        return "admin/job-list";
    }

    @GetMapping("/job/api/{jobId}")
    @ResponseBody
    public JobListDTO getJob(@PathVariable Integer jobId, HttpSession session) {
        return tbJobService.selectJobById(jobId, tenantCompanyId(currentAdmin(session)));
    }

    @PostMapping("/job/save")
    public String saveJob(@RequestParam Integer companyId,
                          @RequestParam String jobName,
                          @RequestParam Integer jobHiringnum,
                          @RequestParam String jobSalary,
                          @RequestParam String jobArea,
                          @RequestParam String jobDesc,
                          @RequestParam String jobEndtime,
                          HttpSession session,
                          RedirectAttributes ra) {
        TbUsers admin = currentAdmin(session);
        Integer tenantCompanyId = tenantCompanyId(admin);
        if (tenantCompanyId != null) {
            companyId = tenantCompanyId;
        }
        TbJob job = new TbJob();
        job.setCompanyId(companyId);
        job.setCreateUserId(admin == null ? null : admin.getUserId());
        job.setJobName(jobName);
        job.setJobHiringnum(jobHiringnum);
        job.setJobSalary(jobSalary);
        job.setJobArea(jobArea);
        job.setJobDesc(jobDesc);
        try {
            job.setJobEndtime(new SimpleDateFormat("yyyy-MM-dd").parse(jobEndtime));
        } catch (Exception e) {
            ra.addFlashAttribute("msg", "日期格式不正确！");
            return "redirect:/admin/job/list";
        }
        job.setJobState(0);
        tbJobService.save(job);
        ra.addFlashAttribute("successMsg", "职位添加成功！");
        return "redirect:/admin/job/list";
    }

    @PostMapping("/job/update")
    public String updateJob(@RequestParam Integer jobId,
                            @RequestParam Integer companyId,
                            @RequestParam String jobName,
                            @RequestParam Integer jobHiringnum,
                            @RequestParam String jobSalary,
                            @RequestParam String jobArea,
                            @RequestParam String jobDesc,
                            @RequestParam String jobEndtime,
                            @RequestParam Integer jobState,
                            HttpSession session,
                            RedirectAttributes ra) {
        TbJob job = tbJobService.getById(jobId);
        if (job == null) {
            ra.addFlashAttribute("msg", "职位不存在！");
            return "redirect:/admin/job/list";
        }
        Integer tenantCompanyId = tenantCompanyId(currentAdmin(session));
        if (tenantCompanyId != null) {
            if (!tenantCompanyId.equals(job.getCompanyId())) {
                ra.addFlashAttribute("msg", "无权操作该职位！");
                return "redirect:/admin/job/list";
            }
            companyId = tenantCompanyId;
        }
        job.setCompanyId(companyId);
        job.setJobName(jobName);
        job.setJobHiringnum(jobHiringnum);
        job.setJobSalary(jobSalary);
        job.setJobArea(jobArea);
        job.setJobDesc(jobDesc);
        try {
            job.setJobEndtime(new SimpleDateFormat("yyyy-MM-dd").parse(jobEndtime));
        } catch (Exception e) {
            ra.addFlashAttribute("msg", "日期格式不正确！");
            return "redirect:/admin/job/list";
        }
        job.setJobState(jobState);
        tbJobService.updateById(job);
        ra.addFlashAttribute("successMsg", "职位修改成功！");
        return "redirect:/admin/job/list";
    }

    @PostMapping("/job/delete")
    public String deleteJob(@RequestParam Integer jobId, HttpSession session, RedirectAttributes ra) {
        TbJob job = tbJobService.getById(jobId);
        Integer tenantCompanyId = tenantCompanyId(currentAdmin(session));
        if (job == null || (tenantCompanyId != null && !tenantCompanyId.equals(job.getCompanyId()))) {
            ra.addFlashAttribute("msg", "无权操作该职位！");
            return "redirect:/admin/job/list";
        }
        long applyCount = tbJobapplyService.count(
                new LambdaQueryWrapper<TbJobapply>().eq(TbJobapply::getJobId, jobId));
        if (applyCount > 0) {
            ra.addFlashAttribute("msg", "该职位已有 " + applyCount + " 条投递记录，无法删除！");
            return "redirect:/admin/job/list";
        }
        tbJobService.removeById(jobId);
        ra.addFlashAttribute("successMsg", "职位删除成功！");
        return "redirect:/admin/job/list";
    }

    @PostMapping("/job/toggleState")
    public String toggleJobState(@RequestParam Integer jobId, @RequestParam Integer state,
                                  HttpSession session,
                                  RedirectAttributes ra) {
        TbJob job = tbJobService.getById(jobId);
        Integer tenantCompanyId = tenantCompanyId(currentAdmin(session));
        if (job == null || (tenantCompanyId != null && !tenantCompanyId.equals(job.getCompanyId()))) {
            ra.addFlashAttribute("msg", "无权操作该职位！");
            return "redirect:/admin/job/list";
        }
        if (job != null) {
            job.setJobState(state);
            tbJobService.updateById(job);
            ra.addFlashAttribute("successMsg", state == 0 ? "职位已上架！" : "职位已下架！");
        }
        return "redirect:/admin/job/list";
    }

    @GetMapping("/company/list")
    public String companyList(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false) String area,
                              @RequestParam(required = false) String companySize,
                              @RequestParam(required = false) String companyType,
                              @RequestParam(defaultValue = "1") int page,
                              @RequestParam(defaultValue = "10") int size,
                              Model model, HttpSession session) {
        TbUsers admin = currentAdmin(session);
        if (admin == null) return "redirect:/admin/login";
        prepareModel(model, session, "企业职位管理", "企业管理", "/admin/company/list");
        LambdaQueryWrapper<TbCompany> qw = new LambdaQueryWrapper<>();
        Integer tenantCompanyId = tenantCompanyId(admin);
        if (tenantCompanyId != null) {
            qw.eq(TbCompany::getCompanyId, tenantCompanyId);
        }
        if (keyword != null && !keyword.trim().isEmpty()) qw.like(TbCompany::getCompanyName, keyword);
        if (area != null && !area.trim().isEmpty()) qw.eq(TbCompany::getCompanyArea, area);
        if (companySize != null && !companySize.trim().isEmpty()) qw.eq(TbCompany::getCompanySize, companySize);
        if (companyType != null && !companyType.trim().isEmpty()) qw.eq(TbCompany::getCompanyType, companyType);
        qw.orderByDesc(TbCompany::getCompanyId);
        Page<TbCompany> pageResult = tbCompanyService.page(new Page<>(page, size), qw);
        model.addAttribute("page", pageResult);
        model.addAttribute("keyword", keyword);
        model.addAttribute("area", area);
        model.addAttribute("companySize", companySize);
        model.addAttribute("companyType", companyType);
        // 供筛选下拉列表使用（一次查询）
        List<TbCompany> allCompanies = tenantCompanyId == null ? tbCompanyService.list() : pageResult.getRecords();
        model.addAttribute("areas", allCompanies.stream().map(TbCompany::getCompanyArea).filter(a -> a != null && !a.isBlank()).distinct().sorted().collect(java.util.stream.Collectors.toList()));
        model.addAttribute("allSizes", allCompanies.stream().map(TbCompany::getCompanySize).filter(s -> s != null && !s.isBlank()).distinct().sorted().collect(java.util.stream.Collectors.toList()));
        model.addAttribute("allTypes", allCompanies.stream().map(TbCompany::getCompanyType).filter(t -> t != null && !t.isBlank()).distinct().sorted().collect(java.util.stream.Collectors.toList()));
        return "admin/company-list";
    }

    @PostMapping("/company/approve")
    public String approveCompany(@RequestParam Integer companyId, @RequestParam Integer state,
                                  HttpSession session,
                                  RedirectAttributes ra) {
        if (!rbacService.hasFullAccess(currentAdmin(session))) {
            ra.addFlashAttribute("msg", "无权审核企业！");
            return "redirect:/admin/company/list";
        }
        TbCompany company = tbCompanyService.getById(companyId);
        if (company != null) {
            company.setCompanyState(state);
            tbCompanyService.updateById(company);
            ra.addFlashAttribute("successMsg", state == 1 ? "企业已通过审核！" : "企业已拒绝！");
        }
        return "redirect:/admin/company/list";
    }

    @PostMapping("/company/delete")
    public String deleteCompany(@RequestParam Integer companyId, HttpSession session, RedirectAttributes ra) {
        if (!rbacService.hasFullAccess(currentAdmin(session))) {
            ra.addFlashAttribute("msg", "无权删除企业！");
            return "redirect:/admin/company/list";
        }
        long jobCount = tbJobService.count(
                new LambdaQueryWrapper<TbJob>().eq(TbJob::getCompanyId, companyId));
        if (jobCount > 0) {
            ra.addFlashAttribute("msg", "该企业下有 " + jobCount + " 个职位，无法删除！");
            return "redirect:/admin/company/list";
        }
        tbCompanyService.removeById(companyId);
        ra.addFlashAttribute("successMsg", "企业删除成功！");
        return "redirect:/admin/company/list";
    }

    @GetMapping("/online")
    public String onlineUsers(Model model, HttpSession currentSession) {
        if (currentAdmin(currentSession) == null) return "redirect:/admin/login";
        prepareModel(model, currentSession, "系统管理", "在线用户", "/admin/online");
        model.addAttribute("onlineUsers", AdminSessionListener.getAll());
        model.addAttribute("currentSessionId", currentSession.getId());
        return "admin/online-user";
    }

    @GetMapping("/online/kick")
    public String kickSession(@RequestParam String sessionId, HttpSession currentSession) {
        if (!sessionId.equals(currentSession.getId())) AdminSessionListener.remove(sessionId);
        return "redirect:/admin/online";
    }

    private TbUsers currentAdmin(HttpSession session) {
        Object value = session.getAttribute("adminUser");
        if (value instanceof TbUsers user) return user;
        value = session.getAttribute("admin");
        return value instanceof TbUsers user ? user : null;
    }

    private void setAdminSession(HttpSession session, TbUsers user) {
        session.setAttribute("adminUser", user);
        session.setAttribute("admin", user);
    }

    private long safeCount(String label, LongSupplier supplier) {
        try {
            return supplier.getAsLong();
        } catch (Exception e) {
            log.warn("Admin dashboard count failed: {}", label, e);
            return 0L;
        }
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
        model.addAttribute("displayInitial", displayName == null || displayName.isEmpty()
                ? "" : displayName.substring(0, 1));
        model.addAttribute("roleName", roleName(user.getUserRole()));
        model.addAttribute("menus", menusFor(user.getUserRole()));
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

    public static List<MenuGroup> menusFor(Integer role) {
        List<MenuGroup> common = List.of(
                new MenuGroup("工作台", "home", List.of(new MenuItem("系统首页", "/admin/home"))),
                new MenuGroup("账号中心", "account", List.of(
                        new MenuItem("个人资料", "/admin/profile"),
                        new MenuItem("修改密码", "#password")))
        );
        if (role != null && role == 2) {
            return List.of(
                    common.get(0),
                    new MenuGroup("企业招聘", "activity", List.of(
                            new MenuItem("招聘流程", "/admin/recruitment/pipeline"),
                            new MenuItem("招聘概览", "/admin/recruitment/dashboard"))),
                    new MenuGroup("企业职位管理", "briefcase", List.of(
                            new MenuItem("职位管理", "/admin/job/list"),
                            new MenuItem("企业人才库", "/admin/talent-pools"),
                            new MenuItem("企业信息", "/admin/company"))),
                    new MenuGroup("简历管理", "resume", List.of(
                            new MenuItem("职位申请查看", "/admin/apply/list"))),
                    common.get(1));
        }
        if (role != null && role == 1) {
            return List.of(common.get(0),
                    new MenuGroup("教学管理", "education", List.of(
                            new MenuItem("学生实训情况", "#training"),
                            new MenuItem("招聘数据查看", "#reports"))),
                    common.get(1));
        }
        return List.of(
                common.get(0),
                new MenuGroup("企业招聘", "activity", List.of(
                        new MenuItem("招聘流程", "/admin/recruitment/pipeline"),
                        new MenuItem("招聘概览", "/admin/recruitment/dashboard"))),
                new MenuGroup("企业职位管理", "briefcase", List.of(
                        new MenuItem("企业管理", "/admin/company/list"),
                        new MenuItem("职位管理", "/admin/job/list"),
                        new MenuItem("职位申请查看", "/admin/apply/list"))),
                new MenuGroup("用户管理", "users", List.of(new MenuItem("后台用户管理", "/admin/user/list"))),
                common.get(1));
    }

    public record MenuGroup(String name, String icon, List<MenuItem> items) {
    }

    public record MenuItem(String name, String url, String icon) {
        public MenuItem(String name, String url) {
            this(name, url, iconFor(name, url));
        }

        private static String iconFor(String name, String url) {
            if (url == null) return "circle";
            if (url.contains("/company")) return "building";
            if (url.contains("/job/list")) return "briefcase";
            if (url.contains("/apply")) return "inbox";
            if (url.contains("/resume")) return "file-user";
            if (url.contains("/talent-pools")) return "file-user";
            if (url.contains("/recruitment")) return "activity";
            if (url.contains("/user")) return "users";
            if (url.contains("/profile")) return "user-circle";
            if (url.contains("password")) return "key";
            if (url.contains("dashboard")) return "activity";
            if (url.contains("/admin/home")) return "home";
            if ("人才简历".equals(name)) return "file-user";
            return "circle";
        }
    }
}
