package com.multispectral.dto;

import java.util.List;
import java.util.Map;

public class DetectionResponse {
    private Long taskId;
    private String status;
    private String modelName;
    private List<Detection> detections;
    private PerformanceMetrics metrics;
    private String resultImageUrl;
    private String resultJsonUrl;
    private String errorMessage;
    // Aggregated class counts for this image: class name -> count
    private Map<String, Integer> classCounts;
    // For LLE-MT model: URL to the corresponding RGB (normal light) image
    private String rgbImageUrl;
    
    public DetectionResponse() {}
    
    public Long getTaskId() {
        return taskId;
    }
    
    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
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
    
    public List<Detection> getDetections() {
        return detections;
    }
    
    public void setDetections(List<Detection> detections) {
        this.detections = detections;
    }
    
    public PerformanceMetrics getMetrics() {
        return metrics;
    }
    
    public void setMetrics(PerformanceMetrics metrics) {
        this.metrics = metrics;
    }
    
    public String getResultImageUrl() {
        return resultImageUrl;
    }
    
    public void setResultImageUrl(String resultImageUrl) {
        this.resultImageUrl = resultImageUrl;
    }
    
    public String getResultJsonUrl() {
        return resultJsonUrl;
    }
    
    public void setResultJsonUrl(String resultJsonUrl) {
        this.resultJsonUrl = resultJsonUrl;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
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
    
    public static class PerformanceMetrics {
        private Long inferenceTimeMs;
        private Double fps;
        
        public PerformanceMetrics() {}
        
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
    }
}
