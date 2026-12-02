package com.edu.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.edu.entity.ApplicationGreetingTemplate;
import com.edu.entity.TbCompany;
import com.edu.entity.TbJob;
import com.edu.entity.TbResumeBasicinfo;
import com.edu.mapper.ApplicationGreetingTemplateMapper;
import com.edu.service.GreetingTemplateService;
import com.edu.service.TbCompanyService;
import com.edu.service.TbJobService;
import com.edu.service.TbResumeBasicinfoService;
import com.edu.vo.GreetingTemplateVO;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GreetingTemplateServiceImpl
        extends ServiceImpl<ApplicationGreetingTemplateMapper, ApplicationGreetingTemplate>
        implements GreetingTemplateService {
    private static final int MAX_NAME_LENGTH = 80;
    private static final int MAX_CONTENT_LENGTH = 1000;

    private final TbResumeBasicinfoService resumeService;
    private final TbJobService jobService;
    private final TbCompanyService companyService;

    public GreetingTemplateServiceImpl(TbResumeBasicinfoService resumeService,
                                       TbJobService jobService,
                                       TbCompanyService companyService) {
        this.resumeService = resumeService;
        this.jobService = jobService;
        this.companyService = companyService;
    }

    @Override
    public List<GreetingTemplateVO> listTemplates(Integer applicantId) {
        requireApplicant(applicantId);
        return list(Wrappers.<ApplicationGreetingTemplate>lambdaQuery()
                .eq(ApplicationGreetingTemplate::getUserId, applicantId)
                .orderByDesc(ApplicationGreetingTemplate::getDefaultTemplate)
                .orderByDesc(ApplicationGreetingTemplate::getUpdatedAt)
                .orderByDesc(ApplicationGreetingTemplate::getId))
                .stream()
                .map(this::toVO)
                .toList();
    }

    @Override
    public ApplicationGreetingTemplate getOwnedTemplate(Integer applicantId, Long templateId) {
        requireApplicant(applicantId);
        if (templateId == null) {
            throw new IllegalArgumentException("模板不存在");
        }
        ApplicationGreetingTemplate template = getOne(Wrappers.<ApplicationGreetingTemplate>lambdaQuery()
                .eq(ApplicationGreetingTemplate::getId, templateId)
                .eq(ApplicationGreetingTemplate::getUserId, applicantId)
                .last("LIMIT 1"));
        if (template == null) {
            throw new IllegalArgumentException("模板不存在或无权访问");
        }
        return template;
    }

    @Override
    public ApplicationGreetingTemplate getDefaultTemplate(Integer applicantId) {
        requireApplicant(applicantId);
        ApplicationGreetingTemplate template = getOne(Wrappers.<ApplicationGreetingTemplate>lambdaQuery()
                .eq(ApplicationGreetingTemplate::getUserId, applicantId)
                .eq(ApplicationGreetingTemplate::getDefaultTemplate, true)
                .orderByDesc(ApplicationGreetingTemplate::getUpdatedAt)
                .last("LIMIT 1"));
        if (template != null) {
            return template;
        }
        return getOne(Wrappers.<ApplicationGreetingTemplate>lambdaQuery()
                .eq(ApplicationGreetingTemplate::getUserId, applicantId)
                .orderByDesc(ApplicationGreetingTemplate::getUpdatedAt)
                .orderByDesc(ApplicationGreetingTemplate::getId)
                .last("LIMIT 1"));
    }

    @Override
    @Transactional
    public ApplicationGreetingTemplate saveTemplate(Integer applicantId, Long templateId, String templateName, String content) {
        requireApplicant(applicantId);
        String safeName = requireText(templateName, "请输入模板名称");
        String safeContent = requireText(content, "请输入模板内容");
        if (safeName.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("模板名称不能超过 80 个字符");
        }
        if (safeContent.length() > MAX_CONTENT_LENGTH) {
            throw new IllegalArgumentException("模板内容不能超过 1000 个字符");
        }
        Date now = new Date();
        ApplicationGreetingTemplate template = templateId == null
                ? new ApplicationGreetingTemplate()
                : getOwnedTemplate(applicantId, templateId);
        template.setUserId(applicantId);
        template.setTemplateName(safeName);
        template.setContent(safeContent);
        if (template.getId() == null) {
            template.setDefaultTemplate(count(Wrappers.<ApplicationGreetingTemplate>lambdaQuery()
                    .eq(ApplicationGreetingTemplate::getUserId, applicantId)) == 0);
            template.setCreatedAt(now);
        }
        template.setUpdatedAt(now);
        saveOrUpdate(template);
        return getById(template.getId());
    }

    @Override
    public void deleteTemplate(Integer applicantId, Long templateId) {
        ApplicationGreetingTemplate template = getOwnedTemplate(applicantId, templateId);
        removeById(template.getId());
    }

    @Override
    @Transactional
    public void setDefaultTemplate(Integer applicantId, Long templateId) {
        ApplicationGreetingTemplate template = getOwnedTemplate(applicantId, templateId);
        update(Wrappers.<ApplicationGreetingTemplate>lambdaUpdate()
                .eq(ApplicationGreetingTemplate::getUserId, applicantId)
                .set(ApplicationGreetingTemplate::getDefaultTemplate, false));
        update(Wrappers.<ApplicationGreetingTemplate>lambdaUpdate()
                .eq(ApplicationGreetingTemplate::getId, template.getId())
                .eq(ApplicationGreetingTemplate::getUserId, applicantId)
                .set(ApplicationGreetingTemplate::getDefaultTemplate, true)
                .set(ApplicationGreetingTemplate::getUpdatedAt, new Date()));
    }

    @Override
    public String renderForJob(Integer applicantId, Long templateId, Integer jobId) {
        requireApplicant(applicantId);
        ApplicationGreetingTemplate template = templateId == null ? getDefaultTemplate(applicantId) : getOwnedTemplate(applicantId, templateId);
        if (template == null) {
            return "";
        }
        TbJob job = jobId == null ? null : jobService.getById(jobId);
        TbCompany company = job == null || job.getCompanyId() == null ? null : companyService.getById(job.getCompanyId());
        TbResumeBasicinfo resume = resumeService.findByApplicantId(applicantId);
        Map<String, String> variables = new LinkedHashMap<>();
        variables.put("{userName}", text(resume == null ? null : resume.getRealname()));
        variables.put("{jobName}", text(job == null ? null : job.getJobName()));
        variables.put("{companyName}", text(company == null ? null : company.getCompanyName()));
        variables.put("{school}", text(resume == null ? null : resume.getEducationSchool()));
        variables.put("{major}", text(resume == null ? null : resume.getEducationMajor()));
        variables.put("{advantages}", text(resume == null ? null : resume.getPersonalAdvantage()));
        String rendered = template.getContent();
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            rendered = rendered.replace(entry.getKey(), entry.getValue());
        }
        return rendered;
    }

    private GreetingTemplateVO toVO(ApplicationGreetingTemplate template) {
        GreetingTemplateVO vo = new GreetingTemplateVO();
        vo.setId(template.getId());
        vo.setTemplateName(template.getTemplateName());
        vo.setContent(template.getContent());
        vo.setDefaultTemplate(Boolean.TRUE.equals(template.getDefaultTemplate()));
        vo.setUpdatedAt(template.getUpdatedAt());
        return vo;
    }

    private void requireApplicant(Integer applicantId) {
        if (applicantId == null) {
            throw new IllegalArgumentException("请先登录求职者账号");
        }
    }

    private String requireText(String value, String message) {
        if (value == null || value.trim().isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private String text(String value) {
        return value == null ? "" : value.trim();
    }
}
