package com.multispectral.controller;

import com.multispectral.dto.LoginRequest;
import com.multispectral.dto.LoginResponse;
import com.multispectral.dto.RegisterRequest;
import com.multispectral.dto.UpdateProfileRequest;
import com.multispectral.dto.UserProfileResponse;
import com.multispectral.entity.User;
import com.multispectral.service.LogService;
import com.multispectral.service.UserService;
import com.multispectral.entity.SystemLog;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private LogService logService;
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request, HttpSession session) {
        Optional<User> userOpt = userService.authenticate(request.getUsername(), request.getPassword());
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            String sessionId = userService.createSession(user);
            session.setAttribute("userId", user.getId());
            session.setAttribute("sessionId", sessionId);
            
            logService.logInfo(SystemLog.LogType.AUTHENTICATION,
                              "User logged in: " + user.getUsername(),
                              user.getId(), null);
            
            LoginResponse response = new LoginResponse(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                sessionId
            );
            
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid username or password");
        }
    }
    
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader(value = "X-Session-Id", required = false) String sessionId,
                                    HttpSession session) {
        if (sessionId != null) {
            userService.invalidateSession(sessionId);
        }
        session.invalidate();
        return ResponseEntity.ok("Logged out successfully");
    }
    
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@RequestHeader(value = "X-Session-Id", required = false) String sessionId) {
        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        }
        
        Optional<User> userOpt = userService.getUserBySession(sessionId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            LoginResponse response = new LoginResponse(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                sessionId
            );
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired");
        }
    }
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        try {
            User user = userService.register(
                request.getUsername(),
                request.getPassword(),
                request.getPhone(),
                request.getGender()
            );
            
            logService.logInfo(SystemLog.LogType.AUTHENTICATION,
                              "User registered: " + user.getUsername(),
                              user.getId(), null);
            
            LoginResponse response = new LoginResponse(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                null // No session created on registration
            );
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@RequestHeader(value = "X-Session-Id", required = false) String sessionId) {
        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        }
        
        Optional<User> userOpt = userService.getUserBySession(sessionId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            UserProfileResponse response = new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getPhone(),
                user.getGender(),
                user.getRole().toString()
            );
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired");
        }
    }
    
    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
            @Valid @RequestBody UpdateProfileRequest request) {
        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");
        }
        
        Optional<User> userOpt = userService.getUserBySession(sessionId);
        if (userOpt.isPresent()) {
            try {
                User user = userService.updateProfile(
                    userOpt.get().getId(),
                    request.getUsername(),
                    request.getPhone(),
                    request.getGender()
                );
                
                logService.logInfo(SystemLog.LogType.USER_ACTION,
                                  "User profile updated: " + user.getUsername(),
                                  user.getId(), null);
                
                UserProfileResponse response = new UserProfileResponse(
                    user.getId(),
                    user.getUsername(),
                    user.getPhone(),
                    user.getGender(),
                    user.getRole().toString()
                );
                return ResponseEntity.ok(response);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
            }
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired");
        }
    }
}
