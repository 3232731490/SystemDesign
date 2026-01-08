package com.multispectral.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class DetectionHistoryResponse {
    private Long taskId;
    private String modelName;
    private String detectionMode; // "single" or "batch"
    private String status;
    private Long inferenceTimeMs;
    private Double fps;
    private Integer detectionCount;
    private String resultImageUrl;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private String inputFolderPath; // For batch mode
    // Parsed detection results from JSON
    private List<Detection> detections; // For single mode
    private Map<String, Integer> classCounts; // For single mode
    private String rgbImageUrl; // For LLE-MT model
    private List<BatchResultImage> batchResults; // For batch mode
    
    public DetectionHistoryResponse() {}
    
    public Long getTaskId() {
        return taskId;
    }
    
    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }
    
    public String getModelName() {
        return modelName;
    }
    
    public void setModelName(String modelName) {
        this.modelName = modelName;
    }
    
    public String getDetectionMode() {
        return detectionMode;
    }
    
    public void setDetectionMode(String detectionMode) {
        this.detectionMode = detectionMode;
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
    
    public String getResultImageUrl() {
        return resultImageUrl;
    }
    
    public void setResultImageUrl(String resultImageUrl) {
        this.resultImageUrl = resultImageUrl;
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
    
    public String getInputFolderPath() {
        return inputFolderPath;
    }
    
    public void setInputFolderPath(String inputFolderPath) {
        this.inputFolderPath = inputFolderPath;
    }
    
    public List<Detection> getDetections() {
        return detections;
    }
    
    public void setDetections(List<Detection> detections) {
        this.detections = detections;
    }
    
    public Map<String, Integer> getClassCounts() {
        return classCounts;
    }
    
    public void setClassCounts(Map<String, Integer> classCounts) {
        this.classCounts = classCounts;
    }
    
    public String getRgbImageUrl() {
        return rgbImageUrl;
    }
    
    public void setRgbImageUrl(String rgbImageUrl) {
        this.rgbImageUrl = rgbImageUrl;
    }
    
    public List<BatchResultImage> getBatchResults() {
        return batchResults;
    }
    
    public void setBatchResults(List<BatchResultImage> batchResults) {
        this.batchResults = batchResults;
    }
    
    // Reuse Detection from DetectionResponse
    public static class Detection {
        private String className;
        private Double confidence;
        private BoundingBox bbox;
        
        public Detection() {}
        
        public String getClassName() {
            return className;
        }
        
        public void setClassName(String className) {
            this.className = className;
        }
        
        public Double getConfidence() {
            return confidence;
        }
        
        public void setConfidence(Double confidence) {
            this.confidence = confidence;
        }
        
        public BoundingBox getBbox() {
            return bbox;
        }
        
        public void setBbox(BoundingBox bbox) {
            this.bbox = bbox;
        }
    }
    
    public static class BoundingBox {
        private Double x;
        private Double y;
        private Double width;
        private Double height;
        
        public BoundingBox() {}
        
        public Double getX() {
            return x;
        }
        
        public void setX(Double x) {
            this.x = x;
        }
        
        public Double getY() {
            return y;
        }
        
        public void setY(Double y) {
            this.y = y;
        }
        
        public Double getWidth() {
            return width;
        }
        
        public void setWidth(Double width) {
            this.width = width;
        }
        
        public Double getHeight() {
            return height;
        }
        
        public void setHeight(Double height) {
            this.height = height;
        }
    }
    
    public static class BatchResultImage {
        private String filename;
        private String url;
        private List<Detection> detections;
        private Map<String, Integer> classCounts;
        private String rgbImageUrl;
        
        public BatchResultImage() {}
        
        public String getFilename() {
            return filename;
        }
        
        public void setFilename(String filename) {
            this.filename = filename;
        }
        
        public String getUrl() {
            return url;
        }
        
        public void setUrl(String url) {
            this.url = url;
        }
        
        public List<Detection> getDetections() {
            return detections;
        }
        
        public void setDetections(List<Detection> detections) {
            this.detections = detections;
        }
        
        public Map<String, Integer> getClassCounts() {
            return classCounts;
        }
        
        public void setClassCounts(Map<String, Integer> classCounts) {
            this.classCounts = classCounts;
        }
        
        public String getRgbImageUrl() {
            return rgbImageUrl;
        }
        
        public void setRgbImageUrl(String rgbImageUrl) {
            this.rgbImageUrl = rgbImageUrl;
        }
    }
}
