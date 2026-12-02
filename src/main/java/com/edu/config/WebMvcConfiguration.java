package com.edu.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfiguration implements WebMvcConfigurer {
    private final ApplicantRememberMeInterceptor rememberMeInterceptor;

    public WebMvcConfiguration(ApplicantRememberMeInterceptor rememberMeInterceptor) {
        this.rememberMeInterceptor = rememberMeInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(rememberMeInterceptor)
                .excludePathPatterns("/portal/**", "/admin/**", "/error");
    }
}
