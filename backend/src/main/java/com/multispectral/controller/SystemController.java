package com.multispectral.controller;

import com.multispectral.entity.SystemLog;
import com.multispectral.entity.User;
import com.multispectral.repository.SystemLogRepository;
import com.multispectral.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/system")
public class SystemController {
    
    @Autowired
    private SystemLogRepository logRepository;
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/logs")
    public ResponseEntity<?> getLogs(
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "100") int limit) {
        
        // Validate session
        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        }
        
        Optional<User> userOpt = userService.getUserBySession(sessionId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired");
        }
        
        // Only admin can view logs
        User user = userOpt.get();
        if (user.getRole() != User.Role.ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }
        
        List<SystemLog> logs;
        
        if (level != null) {
            try {
                SystemLog.LogLevel logLevel = SystemLog.LogLevel.valueOf(level.toUpperCase());
                logs = logRepository.findByLevelOrderByCreatedAtDesc(logLevel);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body("Invalid log level");
            }
        } else if (type != null) {
            try {
                SystemLog.LogType logType = SystemLog.LogType.valueOf(type.toUpperCase());
                logs = logRepository.findByTypeOrderByCreatedAtDesc(logType);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body("Invalid log type");
            }
        } else {
            logs = logRepository.findAllByOrderByCreatedAtDesc();
        }
        
        // Limit results
        logs = logs.stream().limit(limit).collect(java.util.stream.Collectors.toList());
        
        return ResponseEntity.ok(logs);
    }
    
    @GetMapping("/models")
    public ResponseEntity<?> getAvailableModels(
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId) {
        
        // Validate session
        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        }
        
        Optional<User> userOpt = userService.getUserBySession(sessionId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired");
        }
        
        // Return available models
        return ResponseEntity.ok(List.of("WtCAFNet", "LLE-MT", "Baseline"));
    }
}
