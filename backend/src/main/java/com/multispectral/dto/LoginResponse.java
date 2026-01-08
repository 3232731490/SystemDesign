package com.multispectral.dto;

import com.multispectral.entity.User;

public class LoginResponse {
    private Long userId;
    private String username;
    private User.Role role;
    private String sessionId;
    
    public LoginResponse() {}
    
    public LoginResponse(Long userId, String username, User.Role role, String sessionId) {
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.sessionId = sessionId;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public User.Role getRole() {
        return role;
    }
    
    public void setRole(User.Role role) {
        this.role = role;
    }
    
    public String getSessionId() {
        return sessionId;
    }
    
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
}
