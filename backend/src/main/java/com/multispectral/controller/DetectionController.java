package com.multispectral.controller;

import com.multispectral.dto.DetectionRequest;
import com.multispectral.dto.DetectionResponse;
import com.multispectral.dto.DetectionHistoryResponse;
import com.multispectral.entity.DetectionTask;
import com.multispectral.entity.User;
import com.multispectral.service.DetectionService;
import com.multispectral.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/detection")
public class DetectionController {
    
    @Autowired
    private DetectionService detectionService;
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/tasks")
    public ResponseEntity<?> createDetectionTask(
            @RequestParam("irImage") MultipartFile irImage,
            @RequestParam("visImage") MultipartFile visImage,
            @RequestParam("modelName") String modelName,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId) {
        
        // Validate session
        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        }
        
        Optional<User> userOpt = userService.getUserBySession(sessionId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired");
        }
        
        User user = userOpt.get();
        
        // Validate model name
        if (!isValidModelName(modelName)) {
            return ResponseEntity.badRequest().body("Invalid model name. Supported: WtCAFNet, LLE-MT, Baseline");
        }
        
        // Validate files
        if (irImage.isEmpty() || visImage.isEmpty()) {
            return ResponseEntity.badRequest().body("Both IR and VIS images are required");
        }
        
        try {
            // Create task
            DetectionTask task = detectionService.createDetectionTask(
                user, irImage, visImage, modelName
            );
            
            // Process detection (synchronous for prototype)
            DetectionResponse response = detectionService.processDetection(task);
            
            return ResponseEntity.ok(response);
            
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to save images: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Detection failed: " + e.getMessage());
        }
    }
    
    @GetMapping("/tasks/{taskId}")
    public ResponseEntity<?> getTask(@PathVariable Long taskId,
                                    @RequestHeader(value = "X-Session-Id", required = false) String sessionId) {
        
        // Validate session
        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        }
        
        Optional<User> userOpt = userService.getUserBySession(sessionId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired");
        }
        
        DetectionTask task = detectionService.getTask(taskId);
        if (task == null) {
            return ResponseEntity.notFound().build();
        }
        
        // Check authorization (user can only see their own tasks unless admin)
        User user = userOpt.get();
        if (user.getRole() != User.Role.ADMIN && !task.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }
        
        return ResponseEntity.ok(task);
    }
    
    @PostMapping("/batch")
    public ResponseEntity<?> createBatchDetectionTask(
            @RequestParam("rgbImages") List<MultipartFile> rgbImages,
            @RequestParam("tirImages") List<MultipartFile> tirImages,
            @RequestParam("modelName") String modelName,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId) {
        
        // Validate session
        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        }
        
        Optional<User> userOpt = userService.getUserBySession(sessionId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired");
        }
        
        User user = userOpt.get();
        
        // Validate model name
        if (!isValidModelName(modelName)) {
            return ResponseEntity.badRequest().body("Invalid model name. Supported: WtCAFNet, LLE-MT, Baseline");
        }
        
        // Validate files
        if (rgbImages == null || rgbImages.isEmpty() || tirImages == null || tirImages.isEmpty()) {
            return ResponseEntity.badRequest().body("Both RGB and TIR image folders are required");
        }
        
        if (rgbImages.size() != tirImages.size()) {
            return ResponseEntity.badRequest().body("RGB and TIR folders must contain the same number of images");
        }
        
        try {
            com.multispectral.dto.BatchDetectionResponse response = 
                detectionService.processBatchDetection(user, rgbImages, tirImages, modelName);
            
            if ("FAILED".equals(response.getStatus())) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Batch detection failed: " + e.getMessage());
        }
    }
    
    @GetMapping("/history")
    public ResponseEntity<?> getDetectionHistory(
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId) {
        
        // Validate session
        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        }
        
        Optional<User> userOpt = userService.getUserBySession(sessionId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired");
        }
        
        User user = userOpt.get();
        List<DetectionHistoryResponse> history = detectionService.getUserHistory(user);
        
        return ResponseEntity.ok(history);
    }
    
    @GetMapping("/history/{taskId}")
    public ResponseEntity<?> getDetectionHistoryItem(
            @PathVariable Long taskId,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId) {
        
        // Validate session
        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        }
        
        Optional<User> userOpt = userService.getUserBySession(sessionId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired");
        }
        
        User user = userOpt.get();
        DetectionTask task = detectionService.getTask(taskId);
        
        if (task == null) {
            return ResponseEntity.notFound().build();
        }
        
        // Check authorization
        if (user.getRole() != User.Role.ADMIN && !task.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }
        
        // Convert task to history response
        List<DetectionHistoryResponse> history = detectionService.getUserHistory(user);
        DetectionHistoryResponse historyItem = history.stream()
            .filter(h -> h.getTaskId().equals(taskId))
            .findFirst()
            .orElse(null);
        
        if (historyItem == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(historyItem);
    }
    
    @DeleteMapping("/history/{taskId}")
    public ResponseEntity<?> deleteDetectionHistory(
            @PathVariable Long taskId,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId) {
        
        // Validate session
        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        }
        
        Optional<User> userOpt = userService.getUserBySession(sessionId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired");
        }
        
        User user = userOpt.get();
        boolean deleted = detectionService.deleteTask(taskId, user);
        
        if (deleted) {
            return ResponseEntity.ok("Task deleted successfully");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Task not found or access denied");
        }
    }
    
    private boolean isValidModelName(String modelName) {
        return modelName != null && 
               (modelName.equals("WtCAFNet") || 
                modelName.equals("LLE-MT") || 
                modelName.equals("Baseline"));
    }
}
