package com.multispectral.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "system_logs")
public class SystemLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LogLevel level;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LogType type;
    
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "task_id")
    private Long taskId;
    
    @Column(length = 2000)
    private String message;
    
    @Column(name = "error_stack", length = 5000)
    private String errorStack;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public LogLevel getLevel() {
        return level;
    }
    
    public void setLevel(LogLevel level) {
        this.level = level;
    }
    
    public LogType getType() {
        return type;
    }
    
    public void setType(LogType type) {
        this.type = type;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public Long getTaskId() {
        return taskId;
    }
    
    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getErrorStack() {
        return errorStack;
    }
    
    public void setErrorStack(String errorStack) {
        this.errorStack = errorStack;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public enum LogLevel {
        INFO, WARN, ERROR
    }
    
    public enum LogType {
        AUTHENTICATION, INFERENCE_REQUEST, INFERENCE_ERROR, SYSTEM_ERROR, TASK_CREATED, TASK_COMPLETED, USER_ACTION
    }
}
