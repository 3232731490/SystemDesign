package com.multispectral.service.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.multispectral.config.AppConfig;
import com.multispectral.dto.DetectionResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.nio.file.Files;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class InferenceServiceClient {
    
    @Autowired
    private AppConfig appConfig;
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    public DetectionResponse detect(String irImagePath, String visImagePath, String modelName) {
        try {
            String url = appConfig.getInference().getService().getUrl() + "/api/inference/detect";
            
            // Read images and encode to base64
            byte[] irBytes = Files.readAllBytes(new File(irImagePath).toPath());
            byte[] visBytes = Files.readAllBytes(new File(visImagePath).toPath());
            
            String irBase64 = Base64.getEncoder().encodeToString(irBytes);
            String visBase64 = Base64.getEncoder().encodeToString(visBytes);
            
            // Prepare request
            Map<String, Object> request = new HashMap<>();
            request.put("ir_image", irBase64);
            request.put("vis_image", visBase64);
            request.put("model_name", modelName);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);
            
            // Make request
            ResponseEntity<Map> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                Map.class
            );
            
            // Convert response to DetectionResponse
            return convertToDetectionResponse(response.getBody());
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to call inference service", e);
        }
    }
    
    private DetectionResponse convertToDetectionResponse(Map<String, Object> responseMap) {
        DetectionResponse response = new DetectionResponse();
        
        if (responseMap.containsKey("status")) {
            response.setStatus((String) responseMap.get("status"));
        }
        
        if (responseMap.containsKey("detections")) {
            // Convert detections list
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> detectionsList = (List<Map<String, Object>>) responseMap.get("detections");
            List<DetectionResponse.Detection> detections = new java.util.ArrayList<>();
            
            for (Map<String, Object> detMap : detectionsList) {
                DetectionResponse.Detection detection = new DetectionResponse.Detection();
                detection.setClassName((String) detMap.get("className"));
                if (detMap.get("confidence") != null) {
                    detection.setConfidence(((Number) detMap.get("confidence")).doubleValue());
                }
                
                @SuppressWarnings("unchecked")
                Map<String, Object> bboxMap = (Map<String, Object>) detMap.get("bbox");
                if (bboxMap != null) {
                    DetectionResponse.BoundingBox bbox = new DetectionResponse.BoundingBox();
                    bbox.setX(((Number) bboxMap.get("x")).doubleValue());
                    bbox.setY(((Number) bboxMap.get("y")).doubleValue());
                    bbox.setWidth(((Number) bboxMap.get("width")).doubleValue());
                    bbox.setHeight(((Number) bboxMap.get("height")).doubleValue());
                    detection.setBbox(bbox);
                }
                
                detections.add(detection);
            }
            
            response.setDetections(detections);
        }
        
        if (responseMap.containsKey("metrics")) {
            Map<String, Object> metricsMap = (Map<String, Object>) responseMap.get("metrics");
            DetectionResponse.PerformanceMetrics metrics = new DetectionResponse.PerformanceMetrics();
            if (metricsMap.containsKey("inference_time_ms")) {
                metrics.setInferenceTimeMs(((Number) metricsMap.get("inference_time_ms")).longValue());
            }
            if (metricsMap.containsKey("fps")) {
                metrics.setFps(((Number) metricsMap.get("fps")).doubleValue());
            }
            response.setMetrics(metrics);
        }
        
        if (responseMap.containsKey("result_image")) {
            response.setResultImageUrl((String) responseMap.get("result_image"));
        }
        
        if (responseMap.containsKey("error")) {
            response.setErrorMessage((String) responseMap.get("error"));
        }
        
        return response;
    }
}
