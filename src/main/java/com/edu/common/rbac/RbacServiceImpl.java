package com.edu.common.rbac;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.edu.entity.SysPermission;
import com.edu.entity.SysRole;
import com.edu.entity.SysRolePermission;
import com.edu.entity.SysUserRole;
import com.edu.entity.TbUsers;
import com.edu.mapper.SysPermissionMapper;
import com.edu.mapper.SysRoleMapper;
import com.edu.mapper.SysRolePermissionMapper;
import com.edu.mapper.SysUserRoleMapper;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.AntPathMatcher;

@Service
public class RbacServiceImpl implements RbacService {

    private static final Logger log = LoggerFactory.getLogger(RbacServiceImpl.class);

    private static final String FULL_ACCESS = "FULL_ACCESS";
    private static final String AUTHENTICATED = "AUTHENTICATED";
    private static final String ADMIN_USER_TYPE = "ADMIN";
    private static final Map<String, Set<String>> PERMISSION_ROUTES = permissionRoutes();
    private static final Map<String, Set<String>> ROLE_INHERITED_PERMISSION_CODES = roleInheritedPermissionCodes();

    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    private final SysPermissionMapper permissionMapper;
    private final RbacPermissionCache permissionCache;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public RbacServiceImpl(SysUserRoleMapper userRoleMapper,
                           SysRoleMapper roleMapper,
                           SysRolePermissionMapper rolePermissionMapper,
                           SysPermissionMapper permissionMapper,
                           RbacPermissionCache permissionCache) {
        this.userRoleMapper = userRoleMapper;
        this.roleMapper = roleMapper;
        this.rolePermissionMapper = rolePermissionMapper;
        this.permissionMapper = permissionMapper;
        this.permissionCache = permissionCache;
    }

    @Override
    public boolean hasRequestPermission(TbUsers user, String method, String uri) {
        if (user == null || uri == null) {
            return false;
        }
        if (isLoginOrStatic(uri) || getUserPermissions(user).contains(FULL_ACCESS)) {
            return true;
        }
        String normalizedMethod = method == null ? "" : method.toUpperCase(Locale.ROOT);
        for (String permission : getUserPermissions(user)) {
            if (AUTHENTICATED.equals(permission)) {
                continue;
            }
            String[] parts = permission.split(" ", 2);
            if (parts.length != 2) {
                continue;
            }
            boolean methodMatches = "*".equals(parts[0]) || parts[0].equalsIgnoreCase(normalizedMethod);
            if (methodMatches && pathMatcher.match(parts[1], uri)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean hasFullAccess(TbUsers user) {
        return user != null && getUserPermissions(user).contains(FULL_ACCESS);
    }

    @Override
    public Set<String> getUserPermissions(TbUsers user) {
        if (user == null || user.getUserId() == null) {
            return Set.of();
        }
        Set<String> cached = permissionCache.get(user.getUserId());
        if (cached != null) {
            return cached;
        }

        Set<String> permissions = new HashSet<>();
        try {
            List<Integer> roleIds = userRoleMapper.selectList(Wrappers.<SysUserRole>lambdaQuery()
                            .eq(SysUserRole::getUserId, user.getUserId())
                            .eq(SysUserRole::getUserType, ADMIN_USER_TYPE))
                    .stream()
                    .map(SysUserRole::getRoleId)
                    .toList();
            if (roleIds.isEmpty()) {
                permissions.addAll(minimalAuthenticatedPermissions());
            } else {
                permissions.addAll(loadPermissionsByRoleIds(roleIds));
                permissions.addAll(loadInheritedPermissions(roleIds));
                if (permissions.isEmpty()) {
                    permissions.addAll(minimalAuthenticatedPermissions());
                }
            }
        } catch (Exception e) {
            log.warn("RBAC permission lookup failed, using minimal permissions for userId={}",
                    user.getUserId(), e);
            permissions.addAll(minimalAuthenticatedPermissions());
        }

        permissions.add(AUTHENTICATED);
        permissionCache.put(user.getUserId(), permissions);
        return permissions;
    }

    @Override
    public void evictUserPermissions(Integer userId) {
        permissionCache.evict(userId);
    }

    private Set<String> loadPermissionsByRoleIds(Collection<Integer> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return Set.of();
        }
        List<Integer> permissionIds = rolePermissionMapper.selectList(Wrappers.<SysRolePermission>lambdaQuery()
                        .in(SysRolePermission::getRoleId, roleIds))
                .stream()
                .map(SysRolePermission::getPermId)
                .distinct()
                .toList();
        if (permissionIds.isEmpty()) {
            return Set.of();
        }
        Set<String> permissions = new HashSet<>();
        for (SysPermission permission : permissionMapper.selectBatchIds(permissionIds)) {
            if (permission == null || permission.getPermCode() == null) {
                continue;
            }
            permissions.addAll(PERMISSION_ROUTES.getOrDefault(permission.getPermCode(), Set.of()));
        }
        return permissions;
    }

    private Set<String> loadInheritedPermissions(Collection<Integer> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return Set.of();
        }
        Set<String> permissions = new HashSet<>();
        for (SysRole role : roleMapper.selectBatchIds(roleIds)) {
            if (role == null || role.getRoleCode() == null) {
                continue;
            }
            for (String permissionCode : ROLE_INHERITED_PERMISSION_CODES.getOrDefault(role.getRoleCode(), Set.of())) {
                permissions.addAll(PERMISSION_ROUTES.getOrDefault(permissionCode, Set.of()));
            }
        }
        return permissions;
    }

    private Set<String> minimalAuthenticatedPermissions() {
        return PERMISSION_ROUTES.get("BASE_ADMIN");
    }

    private static Map<String, Set<String>> permissionRoutes() {
        Map<String, Set<String>> routes = new LinkedHashMap<>();
        routes.put("BASE_ADMIN", Set.of(
                "GET /admin", "GET /admin/home", "GET /admin/profile", "POST /admin/profile/update",
                "GET /account/password", "POST /account/password"));
        routes.put(FULL_ACCESS, Set.of(FULL_ACCESS));
        routes.put("COMPANY_VIEW", Set.of("GET /admin/company", "GET /admin/company/list"));
        routes.put("COMPANY_CREATE", Set.of("POST /admin/company/save"));
        routes.put("COMPANY_EDIT", Set.of("POST /admin/company/update", "POST /admin/company/image"));
        routes.put("COMPANY_DELETE", Set.of("POST /admin/company/delete"));
        routes.put("COMPANY_AUDIT", Set.of("POST /admin/company/approve"));
        routes.put("JOB_VIEW", Set.of("GET /admin/job/list", "GET /admin/job/api/*"));
        routes.put("JOB_CREATE", Set.of("POST /admin/job/save"));
        routes.put("JOB_EDIT", Set.of("POST /admin/job/update", "POST /admin/job/toggleState"));
        routes.put("JOB_DELETE", Set.of("POST /admin/job/delete"));
        routes.put("JOB_AUDIT", Set.of());
        routes.put("RESUME_VIEW_OWN", Set.of(
                "GET /admin/apply/list", "GET /admin/apply/resume",
                "GET /admin/recruitment/pipeline", "GET /admin/recruitment/candidate",
                "GET /admin/recruitment/dashboard"));
        routes.put("RESUME_VIEW_ALL", Set.of("GET /admin/resume/list", "GET /admin/resume/detail"));
        routes.put("APPLICANT_VIEW", Set.of());
        routes.put("APPLICANT_MANAGE", Set.of());
        routes.put("USER_VIEW", Set.of("GET /admin/user/list", "GET /admin/user/add", "GET /admin/user/edit"));
        routes.put("USER_MANAGE", Set.of(
                "POST /admin/user/save", "POST /admin/user/update", "POST /admin/user/delete",
                "POST /admin/user/toggleState"));
        routes.put("COMPLAINT_HANDLE", Set.of());
        routes.put("CONTENT_MANAGE", Set.of("GET /admin/dashboard", "GET /admin/dashboard/api", "GET /admin/online", "GET /admin/online/kick"));
        routes.put("INTERVIEW_INVITE", Set.of(
                "POST /admin/recruitment/interview/schedule",
                "POST /admin/recruitment/interview/cancel",
                "POST /admin/recruitment/interview/feedback"));
        routes.put("CANDIDATE_COMMUNICATE", Set.of("POST /admin/recruitment/stage"));
        routes.put("TALENT_POOL_MANAGE", Set.of("GET /admin/talent-pools", "POST /admin/talent-pools/**"));
        return routes;
    }

    private static Map<String, Set<String>> roleInheritedPermissionCodes() {
        Map<String, Set<String>> inherited = new LinkedHashMap<>();
        inherited.put("SUPER_ADMIN", Set.of("BASE_ADMIN", FULL_ACCESS));
        inherited.put("PLATFORM_OPERATOR", Set.of("BASE_ADMIN"));
        inherited.put("ENTERPRISE_ADMIN", Set.of("BASE_ADMIN", "TALENT_POOL_MANAGE"));
        inherited.put("ENTERPRISE_HR", Set.of("BASE_ADMIN"));
        return inherited;
    }

    private boolean isLoginOrStatic(String uri) {
        return uri.equals("/admin/login")
                || uri.equals("/admin/logout")
                || uri.startsWith("/admin/css/")
                || uri.startsWith("/admin/js/")
                || uri.startsWith("/admin/images/")
                || uri.startsWith("/portal/")
                || uri.startsWith("/favicon");
    }
}
