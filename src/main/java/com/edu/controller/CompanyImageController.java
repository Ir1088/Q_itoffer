package com.edu.controller;

import com.edu.entity.TbCompany;
import com.edu.entity.TbUsers;
import com.edu.service.CompanyImageService;
import com.edu.service.TbCompanyService;
import jakarta.servlet.http.HttpSession;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
public class CompanyImageController {
    private final TbCompanyService companyService;
    private final CompanyImageService companyImageService;

    public CompanyImageController(TbCompanyService companyService, CompanyImageService companyImageService) {
        this.companyService = companyService;
        this.companyImageService = companyImageService;
    }

    @GetMapping("/companies/{companyId}/image")
    public ResponseEntity<Resource> image(@PathVariable Integer companyId) {
        TbCompany company = companyService.getById(companyId);
        if (company == null) return ResponseEntity.notFound().build();
        CompanyImageService.ImageResource image = companyImageService.load(company);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(image.mediaType()).body(image.resource());
    }

    @GetMapping("/admin/company")
    public String companyPage(HttpSession session, Model model) {
        TbUsers user = companyAdmin(session);
        if (user == null) return "redirect:/admin/login";
        // 注入公共布局数据
        addLayoutAttributes(model, user);
        model.addAttribute("breadcrumbTitle", "企业职位管理");
        model.addAttribute("breadcrumbSubtitle", "企业信息");
        model.addAttribute("currentUrl", "/admin/company");
        TbCompany company = linkedCompany(user);
        model.addAttribute("company", company);
        if (company == null) model.addAttribute("error", "当前企业管理员账号尚未关联企业，请联系系统管理员配置企业编号");
        return "admin/company";
    }

    private void addLayoutAttributes(Model model, TbUsers user) {
        String displayName = user.getUserRealname() == null || user.getUserRealname().isBlank()
                ? user.getUserLogname() : user.getUserRealname();
        model.addAttribute("user", user);
        model.addAttribute("displayName", displayName);
        model.addAttribute("displayInitial", displayName.isEmpty() ? "" : displayName.substring(0, 1));
        model.addAttribute("roleName", roleName(user.getUserRole()));
        model.addAttribute("menus", menusFor(user.getUserRole()));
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

    private List<com.edu.controller.admin.AdminController.MenuGroup> menusFor(Integer role) {
        return com.edu.controller.admin.AdminController.menusFor(role);
    }

    @PostMapping("/admin/company/image")
    public String upload(@RequestParam("image") MultipartFile image, HttpSession session,
                         RedirectAttributes redirectAttributes) {
        TbUsers user = companyAdmin(session);
        if (user == null) return "redirect:/admin/login";
        TbCompany company = linkedCompany(user);
        if (company == null) {
            redirectAttributes.addFlashAttribute("error", "当前账号尚未关联企业，无法上传图片");
            return "redirect:/admin/company";
        }
        try {
            companyImageService.save(company, image);
            redirectAttributes.addFlashAttribute("message", "企业图片上传成功");
        } catch (IllegalArgumentException | IOException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/company";
    }

    private TbUsers companyAdmin(HttpSession session) {
        Object value = session.getAttribute("adminUser");
        if (!(value instanceof TbUsers user) || !Integer.valueOf(2).equals(user.getUserRole())) return null;
        return user;
    }

    private TbCompany linkedCompany(TbUsers user) {
        return user.getCompanyId() == null ? null : companyService.getById(user.getCompanyId());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String uploadTooLarge(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", "企业图片不能超过 5MB");
        return "redirect:/admin/company";
    }
}
