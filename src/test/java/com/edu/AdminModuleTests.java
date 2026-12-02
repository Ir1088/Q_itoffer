package com.edu;

import com.edu.common.listener.AdminSessionListener;
import com.edu.dto.admin.LoginForm;
import com.edu.dto.admin.OnlineUserDTO;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AdminModuleTests {

    @Autowired
    private MockMvc mockMvc;

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "123456";

    /**
     * 登录并返回已认证的 MockHttpSession
     */
    private MockHttpSession login() throws Exception {
        return (MockHttpSession) mockMvc.perform(post("/admin/login")
                        .param("username", ADMIN_USERNAME)
                        .param("password", ADMIN_PASSWORD))
                .andExpect(status().is3xxRedirection())
                .andReturn()
                .getRequest()
                .getSession();
    }

    // ==================== 1. 登录 ====================

    @Test
    @Order(1)
    void loginPageShouldReturn200() throws Exception {
        mockMvc.perform(get("/admin/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("后台登录")));
    }

    @Test
    @Order(2)
    void loginWithCorrectCredentialsShouldRedirect() throws Exception {
        mockMvc.perform(post("/admin/login")
                .param("username", ADMIN_USERNAME)
                .param("password", ADMIN_PASSWORD))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/home"));
    }

    @Test
    @Order(3)
    void loginWithWrongPasswordShouldShowError() throws Exception {
        mockMvc.perform(post("/admin/login")
                        .param("username", ADMIN_USERNAME)
                        .param("password", "wrongpassword"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("账号或密码错误")));
    }

    @Test
    @Order(4)
    void loginWithNonexistentUserShouldShowError() throws Exception {
        mockMvc.perform(post("/admin/login")
                        .param("username", "nobody")
                        .param("password", "123456"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("账号或密码错误")));
    }

    @Test
    @Order(5)
    void dashboardWithoutLoginShouldRedirect() throws Exception {
        mockMvc.perform(get("/admin").session(new MockHttpSession()))
                .andExpect(status().is3xxRedirection());
    }

    // ==================== 2. 仪表盘 ====================

    @Test
    @Order(6)
    void dashboardAfterLoginShouldShowStats() throws Exception {
        MockHttpSession session = login();
        mockMvc.perform(get("/admin").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("管理控制台")));
    }

    // ==================== 3. 用户管理-列表 ====================

    @Test
    @Order(7)
    void userListPageShouldShowUsers() throws Exception {
        MockHttpSession session = login();
        mockMvc.perform(get("/admin/user/list").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("用户管理")));
    }

    @Test
    @Order(8)
    void userListWithKeywordShouldWork() throws Exception {
        MockHttpSession session = login();
        mockMvc.perform(get("/admin/user/list")
                        .param("keyword", "admin")
                        .session(session))
                .andExpect(status().isOk());
    }

    // ==================== 4. 用户管理-新增 ====================

    @Test
    @Order(9)
    void userAddPageShouldReturn200() throws Exception {
        MockHttpSession session = login();
        mockMvc.perform(get("/admin/user/add").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("新增管理员")));
    }

    @Test
    @Order(10)
    void saveUserShouldCreateAndRedirect() throws Exception {
        MockHttpSession session = login();
        String uniqueName = "test_" + UUID.randomUUID().toString().substring(0, 8);

        mockMvc.perform(post("/admin/user/save")
                        .param("userLogname", uniqueName)
                        .param("userPwd", "123456")
                        .param("userRealname", "Test User")
                        .param("userEmail", uniqueName + "@test.com")
                        .param("userRole", "1")
                        .session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/user/list"));
    }

    @Test
    @Order(11)
    void saveDuplicateUserShouldShowError() throws Exception {
        MockHttpSession session = login();
        mockMvc.perform(post("/admin/user/save")
                        .param("userLogname", ADMIN_USERNAME)
                        .param("userPwd", "123456")
                        .param("userRealname", "Duplicate")
                        .param("userEmail", "dup@test.com")
                        .param("userRole", "1")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("用户名已存在")));
    }

    // ==================== 5. 用户管理-编辑 ====================

    @Test
    @Order(12)
    void userEditPageShouldShowForm() throws Exception {
        MockHttpSession session = login();
        mockMvc.perform(get("/admin/user/edit")
                        .param("userId", "1")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("编辑管理员")));
    }

    @Test
    @Order(13)
    void editNonexistentUserShouldRedirect() throws Exception {
        MockHttpSession session = login();
        mockMvc.perform(get("/admin/user/edit")
                        .param("userId", "99999")
                        .session(session))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @Order(14)
    void updateUserShouldRedirect() throws Exception {
        MockHttpSession session = login();
        mockMvc.perform(post("/admin/user/update")
                        .param("userId", "1")
                        .param("userLogname", ADMIN_USERNAME)
                        .param("userRealname", "Updated Name")
                        .param("userEmail", "updated@test.com")
                        .param("userRole", "3")
                        .session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/user/list"));
    }

    // ==================== 6. 用户管理-状态切换和删除 ====================

    @Test
    @Order(15)
    void disableThenEnableUserShouldWork() throws Exception {
        MockHttpSession session = login();
        // 禁用
        mockMvc.perform(post("/admin/user/toggleState")
                        .param("userId", "1")
                        .param("state", "1")
                        .session(session))
                .andExpect(status().is3xxRedirection());

        // 启用
        mockMvc.perform(post("/admin/user/toggleState")
                        .param("userId", "1")
                        .param("state", "0")
                        .session(session))
                .andExpect(status().is3xxRedirection());
    }

    // ==================== 7. 职位和企业管理 ====================

    @Test
    @Order(16)
    void jobListPageShouldReturn200() throws Exception {
        MockHttpSession session = login();
        mockMvc.perform(get("/admin/job/list").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("职位管理")));
    }

    @Test
    @Order(17)
    void companyListPageShouldReturn200() throws Exception {
        MockHttpSession session = login();
        mockMvc.perform(get("/admin/company/list").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("企业管理")));
    }

    // ==================== 8. 在线用户管理 ====================

    @Test
    @Order(18)
    void onlineUsersPageShouldReturn200() throws Exception {
        MockHttpSession session = login();
        mockMvc.perform(get("/admin/online").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("在线用户管理")));
    }

    @Test
    @Order(19)
    void kickFakeSessionShouldRedirect() throws Exception {
        MockHttpSession session = login();
        mockMvc.perform(get("/admin/online/kick")
                        .param("sessionId", "fake-session-id")
                        .session(session))
                .andExpect(status().is3xxRedirection());
    }

    // ==================== 9. 退出登录 ====================

    @Test
    @Order(20)
    void logoutShouldRedirectToLogin() throws Exception {
        MockHttpSession session = login();
        mockMvc.perform(get("/admin/logout").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    // ==================== 10. DTO 和 Listener 单元测试（不触发登录） ====================

    @Test
    void loginFormGetterSetter() {
        LoginForm form = new LoginForm();
        form.setUsername("admin");
        form.setPassword("123456");
        assertEquals("admin", form.getUsername());
        assertEquals("123456", form.getPassword());
    }

    @Test
    void onlineUserDTO() {
        OnlineUserDTO dto = new OnlineUserDTO("session-001", "admin", 1, "管理员", 0);
        assertEquals("session-001", dto.getSessionId());
        assertEquals("admin", dto.getUsername());
    }

    @Test
    void adminSessionListenerAddAndRemove() {
        AdminSessionListener.remove("test-session");
        assertFalse(AdminSessionListener.getAll().stream()
                .anyMatch(u -> "test-session".equals(u.getSessionId())));

        OnlineUserDTO dto = new OnlineUserDTO("test-session", "testUser", 2, "测试用户", 2);
        AdminSessionListener.add("test-session", dto);
        assertTrue(AdminSessionListener.getAll().stream()
                .anyMatch(u -> "test-session".equals(u.getSessionId())));

        AdminSessionListener.remove("test-session");
        assertFalse(AdminSessionListener.getAll().stream()
                .anyMatch(u -> "test-session".equals(u.getSessionId())));
    }

    @Test
    void adminSessionListenerRemoveNonExistent() {
        assertDoesNotThrow(() -> AdminSessionListener.remove("non-existent"));
    }

    @Test
    void adminSessionListenerGetAllEmpty() {
        int before = AdminSessionListener.count();
        String id = "test-" + UUID.randomUUID();
        AdminSessionListener.add(id, new OnlineUserDTO(id, "u", 3, "用户", 1));
        assertEquals(before + 1, AdminSessionListener.count());
        AdminSessionListener.remove(id);
        assertEquals(before, AdminSessionListener.count());
    }
}
