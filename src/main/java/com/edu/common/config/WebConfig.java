package com.edu.common.config;

import com.edu.common.interceptor.LoginInterceptor;
import com.edu.common.interceptor.RbacInterceptor;
import com.edu.common.listener.AdminSessionListener;
import com.edu.common.rbac.RbacService;
import org.springframework.boot.web.servlet.ServletListenerRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final RbacService rbacService;

    public WebConfig(RbacService rbacService) {
        this.rbacService = rbacService;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoginInterceptor())
                .addPathPatterns("/admin", "/admin/**")
                .excludePathPatterns("/admin/login", "/admin/logout", "/admin/*.css", "/admin/css/**");
        registry.addInterceptor(new RbacInterceptor(rbacService))
                .addPathPatterns("/admin", "/admin/**")
                .excludePathPatterns("/admin/login", "/admin/logout", "/admin/*.css", "/admin/css/**");
    }

    @Bean
    public ServletListenerRegistrationBean<AdminSessionListener> adminSessionListener() {
        return new ServletListenerRegistrationBean<>(new AdminSessionListener());
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
