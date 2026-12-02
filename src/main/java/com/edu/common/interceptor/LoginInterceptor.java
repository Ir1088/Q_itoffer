package com.edu.common.interceptor;

import com.edu.entity.TbUsers;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Object value = request.getSession().getAttribute("adminUser");
        if (!(value instanceof TbUsers)) value = request.getSession().getAttribute("admin");
        TbUsers admin = value instanceof TbUsers user ? user : null;
        if (admin == null) {
            response.sendRedirect("/admin/login");
            return false;
        }
        return true;
    }
}
