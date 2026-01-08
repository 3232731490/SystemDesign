package com.multispectral.dto;

import java.time.LocalDateTime;

public class TaskSummary {
    private Long id;
    private String modelName;
    private String status;
    private Long inferenceTimeMs;
    private Double fps;
    private Integer detectionCount;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    
    public TaskSummary() {}
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getModelName() {
        return modelName;
    }
    
    public void setModelName(String modelName) {
        this.modelName = modelName;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Long getInferenceTimeMs() {
        return inferenceTimeMs;
    }
    
    public void setInferenceTimeMs(Long inferenceTimeMs) {
        this.inferenceTimeMs = inferenceTimeMs;
    }
    
    public Double getFps() {
        return fps;
    }
    
    public void setFps(Double fps) {
        this.fps = fps;
    }
    
    public Integer getDetectionCount() {
        return detectionCount;
    }
    
    public void setDetectionCount(Integer detectionCount) {
        this.detectionCount = detectionCount;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
    
    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
}
