package com.multispectral.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "detection_tasks")
public class DetectionTask {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false)
    private String modelName;
    
    @Column(name = "ir_image_path")
    private String irImagePath;
    
    @Column(name = "vis_image_path")
    private String visImagePath;
    
    @Column(name = "result_image_path")
    private String resultImagePath;
    
    @Column(name = "result_json_path")
    private String resultJsonPath;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status;
    
    @Column(name = "inference_time_ms")
    private Long inferenceTimeMs;
    
    @Column(name = "fps")
    private Double fps;
    
    @Column(name = "detection_count")
    private Integer detectionCount;
    
    @Column(name = "error_message", length = 1000)
    private String errorMessage;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    // Store detection results as JSON (detections, classCounts, etc.)
    @Column(name = "detection_results", columnDefinition = "TEXT")
    private String detectionResults;
    
    // Store mode: "single" or "batch"
    @Column(name = "detection_mode")
    private String detectionMode;
    
    // For batch mode: store base folder path
    @Column(name = "input_folder_path")
    private String inputFolderPath;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = TaskStatus.PENDING;
        }
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public String getModelName() {
        return modelName;
    }
    
    public void setModelName(String modelName) {
        this.modelName = modelName;
    }
    
    public String getIrImagePath() {
        return irImagePath;
    }
    
    public void setIrImagePath(String irImagePath) {
        this.irImagePath = irImagePath;
    }
    
    public String getVisImagePath() {
        return visImagePath;
    }
    
    public void setVisImagePath(String visImagePath) {
        this.visImagePath = visImagePath;
    }
    
    public String getResultImagePath() {
        return resultImagePath;
    }
    
    public void setResultImagePath(String resultImagePath) {
        this.resultImagePath = resultImagePath;
    }
    
    public String getResultJsonPath() {
        return resultJsonPath;
    }
    
    public void setResultJsonPath(String resultJsonPath) {
        this.resultJsonPath = resultJsonPath;
    }
    
    public TaskStatus getStatus() {
        return status;
    }
    
    public void setStatus(TaskStatus status) {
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
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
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
    
    public String getDetectionResults() {
        return detectionResults;
    }
    
    public void setDetectionResults(String detectionResults) {
        this.detectionResults = detectionResults;
    }
    
    public String getDetectionMode() {
        return detectionMode;
    }
    
    public void setDetectionMode(String detectionMode) {
        this.detectionMode = detectionMode;
    }
    
    public String getInputFolderPath() {
        return inputFolderPath;
    }
    
    public void setInputFolderPath(String inputFolderPath) {
        this.inputFolderPath = inputFolderPath;
    }
    
    public enum TaskStatus {
        PENDING, PROCESSING, COMPLETED, FAILED
    }
}
