package com.multispectral.controller;

import com.multispectral.dto.TaskSummary;
import com.multispectral.entity.DetectionTask;
import com.multispectral.entity.User;
import com.multispectral.repository.DetectionTaskRepository;
import com.multispectral.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    
    @Autowired
    private DetectionTaskRepository taskRepository;
    
    @Autowired
    private UserService userService;
    
    @GetMapping
    public ResponseEntity<?> getTasks(
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
            @RequestParam(defaultValue = "50") int limit) {
        
        // Validate session
        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        }
        
        Optional<User> userOpt = userService.getUserBySession(sessionId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired");
        }
        
        User user = userOpt.get();
        List<DetectionTask> tasks;
        
        // Admin can see all tasks, users see only their own
        if (user.getRole() == User.Role.ADMIN) {
            tasks = taskRepository.findAllByOrderByCreatedAtDesc();
        } else {
            tasks = taskRepository.findByUserOrderByCreatedAtDesc(user);
        }
        
        // Limit results
        tasks = tasks.stream().limit(limit).collect(Collectors.toList());
        
        // Convert to summaries
        List<TaskSummary> summaries = tasks.stream()
                .map(this::toTaskSummary)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(summaries);
    }
    
    @GetMapping("/{taskId}")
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
        
        DetectionTask task = taskRepository.findById(taskId).orElse(null);
        if (task == null) {
            return ResponseEntity.notFound().build();
        }
        
        // Check authorization
        User user = userOpt.get();
        if (user.getRole() != User.Role.ADMIN && !task.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }
        
        return ResponseEntity.ok(toTaskSummary(task));
    }
    
    private TaskSummary toTaskSummary(DetectionTask task) {
        TaskSummary summary = new TaskSummary();
        summary.setId(task.getId());
        summary.setModelName(task.getModelName());
        summary.setStatus(task.getStatus().name());
        summary.setInferenceTimeMs(task.getInferenceTimeMs());
        summary.setFps(task.getFps());
        summary.setDetectionCount(task.getDetectionCount());
        summary.setCreatedAt(task.getCreatedAt());
        summary.setCompletedAt(task.getCompletedAt());
        return summary;
    }
}
