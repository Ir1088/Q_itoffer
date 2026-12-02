package com.edu.common.interceptor;

import com.edu.common.rbac.RbacService;
import com.edu.entity.TbUsers;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

public class RbacInterceptor implements HandlerInterceptor {

    private final RbacService rbacService;

    public RbacInterceptor(RbacService rbacService) {
        this.rbacService = rbacService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Object value = request.getSession().getAttribute("adminUser");
        if (!(value instanceof TbUsers)) {
            value = request.getSession().getAttribute("admin");
        }
        TbUsers user = value instanceof TbUsers current ? current : null;
        if (user == null) {
            response.sendRedirect("/admin/login");
            return false;
        }
        if (!rbacService.hasRequestPermission(user, request.getMethod(), request.getRequestURI())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Permission denied");
            return false;
        }
        return true;
    }
}
