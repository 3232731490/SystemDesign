package com.multispectral.dto;

public class UserProfileResponse {
    private Long userId;
    private String username;
    private String phone;
    private String gender;
    private String role;
    
    public UserProfileResponse() {}
    
    public UserProfileResponse(Long userId, String username, String phone, String gender, String role) {
        this.userId = userId;
        this.username = username;
        this.phone = phone;
        this.gender = gender;
        this.role = role;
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
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getGender() {
        return gender;
    }
    
    public void setGender(String gender) {
        this.gender = gender;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
}
