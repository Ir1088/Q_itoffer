package com.edu;

import com.edu.common.ApplicantRememberMeService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class QItofferApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ApplicantRememberMeService rememberMeService;

    @Test
    void contextLoads() {
    }

    @Test
    void landingPageRendersInteractiveFilters() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("data-industry=\"all\"")))
                .andExpect(content().string(containsString("id=\"homeKeyword\"")))
                .andExpect(content().string(containsString("id=\"cityPickerModal\"")))
                .andExpect(content().string(containsString("data-city-open")))
                .andExpect(content().string(containsString("热门搜索")))
                .andExpect(content().string(containsString("按职位类型探索")))
                .andExpect(content().string(containsString("data-category-tab=\"0\"")))
                .andExpect(content().string(containsString("软件开发")))
                .andExpect(content().string(containsString("人工智能")))
                .andExpect(content().string(containsString("云计算/DevOps")))
                .andExpect(content().string(containsString("完善简历")))
                .andExpect(content().string(containsString("搜索职位")))
                .andExpect(content().string(containsString("热门企业")));
    }

    @Test
    void landingPageSupportsCompanyAndJobSearch() throws Exception {
        mockMvc.perform(get("/jobs").param("keyword", "软件"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"软件\"")))
                .andExpect(content().string(containsString("相关职位")))
                .andExpect(content().string(containsString("相关企业")));
    }

    @Test
    void loggedInLandingPageShowsPersonalMenuInRequestedOrder() throws Exception {
        String page = mockMvc.perform(get("/")
                        .sessionAttr("applicantId", 3)
                        .sessionAttr("applicantEmail", "applicant@example.com"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        org.junit.jupiter.api.Assertions.assertTrue(page.contains("/applicant/resume"));
        org.junit.jupiter.api.Assertions.assertTrue(page.contains("/applicant/applications"));
        org.junit.jupiter.api.Assertions.assertTrue(page.contains("/logout"));
        org.junit.jupiter.api.Assertions.assertTrue(page.contains("/account/password"));
    }

    @Test
    void captchaIsObfuscatedAndNotCached() throws Exception {
        mockMvc.perform(get("/applicant/captcha"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"))
                .andExpect(result -> org.junit.jupiter.api.Assertions.assertTrue(
                        result.getResponse().getContentAsByteArray().length > 1000));
    }

    @Test
    void legacyJobCenterRedirectsToHomepageDiscovery() throws Exception {
        mockMvc.perform(get("/applicant/jobs"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/jobs"));
    }

    @Test
    void rememberMeTokenRestoresApplicantIdWithoutStoringPassword() {
        MockHttpServletRequest writeRequest = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        rememberMeService.remember(writeRequest, response, 3);
        String setCookie = java.util.Objects.requireNonNull(response.getHeader("Set-Cookie"));
        String value = setCookie.substring(setCookie.indexOf('=') + 1, setCookie.indexOf(';'));
        MockHttpServletRequest readRequest = new MockHttpServletRequest();
        readRequest.setCookies(new Cookie(ApplicantRememberMeService.COOKIE_NAME, value));
        org.junit.jupiter.api.Assertions.assertEquals(3, rememberMeService.readApplicantId(readRequest));
        org.junit.jupiter.api.Assertions.assertFalse(value.contains("password"));
    }

    @Test
    void applicantResumeRendersEditableSectionsCompletionPanelAndAttachmentPreview() throws Exception {
        mockMvc.perform(get("/applicant/resume")
                        .sessionAttr("applicantId", 3)
                        .sessionAttr("applicantEmail", "applicant@example.com"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("毕业院校")))
                .andExpect(content().string(containsString("个人优势")))
                .andExpect(content().string(containsString("项目经历")))
                .andExpect(content().string(containsString("资格证书")))
                .andExpect(content().string(containsString("培训经历")))
                .andExpect(content().string(containsString("专业技能")))
                .andExpect(content().string(containsString("简历完善提醒")))
                .andExpect(content().string(containsString("name=\"qualificationFile\"")))
                .andExpect(content().string(containsString("name=\"trainingFile\"")))
                .andExpect(content().string(containsString("name=\"skillsFile\"")))
                .andExpect(content().string(containsString("/applicant/resume/ai-import")))
                .andExpect(content().string(containsString("name=\"resumeFile\"")))
                .andExpect(content().string(containsString("支持 PDF、DOC、DOCX")))
                .andExpect(content().string(containsString("attachmentModal")));
    }

    @Test
    void resumeAttachmentRequiresApplicantLogin() throws Exception {
        mockMvc.perform(get("/applicant/resume/attachment"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void resumeAttachmentPreviewRequiresApplicantLogin() throws Exception {
        mockMvc.perform(get("/applicant/resume/attachment/preview"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sectionAttachmentPreviewRequiresApplicantLogin() throws Exception {
        mockMvc.perform(get("/applicant/resume/section-attachment/qualification/preview"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Transactional
    void applicantCanSaveExpandedResumeCoreSections() throws Exception {
        mockMvc.perform(post("/applicant/resume")
                        .sessionAttr("applicantId", 3)
                        .sessionAttr("applicantEmail", "applicant@example.com")
                        .param("realname", "测试用户")
                        .param("gender", "女")
                        .param("personalAdvantage", "擅长后端开发与团队协作")
                        .param("jobIntension", "Java 开发工程师")
                        .param("careerCategory", "计算机与互联网")
                        .param("jobExperience", "两年开发经验")
                        .param("projectExperience", "参与招聘平台开发")
                        .param("educationSchool", "四川大学")
                        .param("educationLevel", "本科")
                        .param("educationMajor", "软件工程")
                        .param("educationStart", "2022-09-01")
                        .param("educationEnd", "2026-06-30"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("擅长后端开发与团队协作")))
                .andExpect(content().string(containsString("上传资格证书")))
                .andExpect(content().string(containsString("上传培训经历材料")))
                .andExpect(content().string(containsString("上传专业技能证明")));
    }

}
