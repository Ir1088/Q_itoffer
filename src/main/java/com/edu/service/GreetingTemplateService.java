package com.edu.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.edu.entity.ApplicationGreetingTemplate;
import com.edu.vo.GreetingTemplateVO;
import java.util.List;

public interface GreetingTemplateService extends IService<ApplicationGreetingTemplate> {
    List<GreetingTemplateVO> listTemplates(Integer applicantId);

    ApplicationGreetingTemplate getOwnedTemplate(Integer applicantId, Long templateId);

    ApplicationGreetingTemplate getDefaultTemplate(Integer applicantId);

    ApplicationGreetingTemplate saveTemplate(Integer applicantId, Long templateId, String templateName, String content);

    void deleteTemplate(Integer applicantId, Long templateId);

    void setDefaultTemplate(Integer applicantId, Long templateId);

    String renderForJob(Integer applicantId, Long templateId, Integer jobId);
}
