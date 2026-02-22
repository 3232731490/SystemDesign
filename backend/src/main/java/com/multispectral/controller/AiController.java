package com.multispectral.controller;

import com.multispectral.dto.AiChatRequest;
import com.multispectral.dto.AiChatResponse;
import com.multispectral.dto.AiSummarizeRequest;
import com.multispectral.dto.AiSummarizeResponse;
import com.multispectral.dto.DetectionReportRequest;
import com.multispectral.dto.DetectionReportResponse;
import com.multispectral.entity.DetectionTask;
import com.multispectral.entity.User;
import com.multispectral.repository.DetectionTaskRepository;
import com.multispectral.service.DeepSeekService;
import com.multispectral.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    @Autowired
    private DeepSeekService deepSeekService;

    @Autowired
    private UserService userService;

    @Autowired
    private DetectionTaskRepository detectionTaskRepository;

    @GetMapping("/status")
    public ResponseEntity<?> status(
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId) {
        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        }
        Optional<User> userOpt = userService.getUserBySession(sessionId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired");
        }
        Map<String, Object> body = new HashMap<>();
        body.put("enabled", deepSeekService.isEnabled());
        return ResponseEntity.ok(body);
    }

    @PostMapping("/chat")
    public ResponseEntity<?> chat(
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
            @Valid @RequestBody AiChatRequest request) {
        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        }
        Optional<User> userOpt = userService.getUserBySession(sessionId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired");
        }
        if (!deepSeekService.isEnabled()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("AI assistant is not configured. Please set DeepSeek API key.");
        }
        try {
            AiChatResponse response = deepSeekService.chat(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage() != null ? e.getMessage() : "AI request failed");
        }
    }

    @PostMapping("/summarize")
    public ResponseEntity<?> summarize(
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
            @Valid @RequestBody AiSummarizeRequest request) {
        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        }
        Optional<User> userOpt = userService.getUserBySession(sessionId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired");
        }
        if (!deepSeekService.isEnabled()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("AI assistant is not configured. Please set DeepSeek API key.");
        }
        try {
            AiSummarizeResponse response = deepSeekService.summarize(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage() != null ? e.getMessage() : "Summarization failed");
        }
    }

    @PostMapping("/detection-report")
    public ResponseEntity<?> detectionReport(
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
            @RequestBody(required = false) DetectionReportRequest request) {
        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        }
        Optional<User> userOpt = userService.getUserBySession(sessionId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired");
        }
        if (!deepSeekService.isEnabled()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("AI assistant is not configured. Please set DeepSeek API key.");
        }
        User user = userOpt.get();
        List<DetectionTask> tasks;
        if (request != null && request.getTaskIds() != null && !request.getTaskIds().isEmpty()) {
            tasks = detectionTaskRepository.findByUserAndIdInOrderByCreatedAtDesc(user, request.getTaskIds());
        } else {
            List<DetectionTask> all = detectionTaskRepository.findByUserOrderByCreatedAtDesc(user);
            tasks = all.stream().limit(20).toList();
        }
        try {
            DetectionReportResponse response = deepSeekService.generateDetectionReport(tasks);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage() != null ? e.getMessage() : "Report generation failed");
        }
    }
}
