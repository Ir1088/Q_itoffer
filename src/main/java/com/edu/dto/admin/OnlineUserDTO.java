package com.edu.dto.admin;

public class OnlineUserDTO {

    private String sessionId;
    private String username;
    private Integer userId;
    private String userRealname;
    private Integer userRole;

    public OnlineUserDTO(String sessionId, String username, Integer userId, String userRealname, Integer userRole) {
        this.sessionId = sessionId;
        this.username = username;
        this.userId = userId;
        this.userRealname = userRealname;
        this.userRole = userRole;
    }

    public String getSessionId() { return sessionId; }
    public String getUsername() { return username; }
    public Integer getUserId() { return userId; }
    public String getUserRealname() { return userRealname; }
    public Integer getUserRole() { return userRole; }

    public String getRoleName() {
        if (userRole == null) return "未知";
        switch (userRole) {
            case 0: return "系统管理员";
            case 2: return "企业管理员";
            case 1: return "用户";
            default: return "未知";
        }
    }
}
