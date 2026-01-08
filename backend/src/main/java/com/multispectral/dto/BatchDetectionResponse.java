package com.multispectral.dto;

import java.util.List;
import java.util.Map;

public class BatchDetectionResponse {
    private Long taskId;
    private String status;
    private String modelName;
    private PerformanceMetrics metrics;
    private List<ResultImage> resultImages;
    private String errorMessage;
    
    public BatchDetectionResponse() {}
    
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
    
    public PerformanceMetrics getMetrics() {
        return metrics;
    }
    
    public void setMetrics(PerformanceMetrics metrics) {
        this.metrics = metrics;
    }
    
    public List<ResultImage> getResultImages() {
        return resultImages;
    }
    
    public void setResultImages(List<ResultImage> resultImages) {
        this.resultImages = resultImages;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public static class ResultImage {
        private String filename;
        private String url;
        // Aggregated class counts for this image: class name -> count
        private Map<String, Integer> classCounts;
        // List of individual detections with bounding boxes
        private List<DetectionResponse.Detection> detections;
        // For LLE-MT model: URL to the corresponding RGB (normal light) image
        private String rgbImageUrl;
        
        public ResultImage() {}
        
        public ResultImage(String filename, String url) {
            this.filename = filename;
            this.url = url;
        }

        public ResultImage(String filename, String url, Map<String, Integer> classCounts) {
            this.filename = filename;
            this.url = url;
            this.classCounts = classCounts;
        }

        public ResultImage(String filename, String url, Map<String, Integer> classCounts, 
                          List<DetectionResponse.Detection> detections) {
            this.filename = filename;
            this.url = url;
            this.classCounts = classCounts;
            this.detections = detections;
        }
        
        public ResultImage(String filename, String url, Map<String, Integer> classCounts, 
                          List<DetectionResponse.Detection> detections, String rgbImageUrl) {
            this.filename = filename;
            this.url = url;
            this.classCounts = classCounts;
            this.detections = detections;
            this.rgbImageUrl = rgbImageUrl;
        }
        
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

        public Map<String, Integer> getClassCounts() {
            return classCounts;
        }

        public void setClassCounts(Map<String, Integer> classCounts) {
            this.classCounts = classCounts;
        }

        public List<DetectionResponse.Detection> getDetections() {
            return detections;
        }

        public void setDetections(List<DetectionResponse.Detection> detections) {
            this.detections = detections;
        }
        
        public String getRgbImageUrl() {
            return rgbImageUrl;
        }
        
        public void setRgbImageUrl(String rgbImageUrl) {
            this.rgbImageUrl = rgbImageUrl;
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
