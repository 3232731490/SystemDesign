package com.multispectral.service;

import com.multispectral.entity.User;
import com.multispectral.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    // Simple session management (in production, use Spring Session or JWT)
    private final Map<String, UserSession> sessions = new HashMap<>();
    
    public Optional<User> authenticate(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // Simple password check (in production, use BCrypt)
            if (user.getPassword().equals(password)) {
                user.setLastLogin(LocalDateTime.now());
                userRepository.save(user);
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }
    
    public String createSession(User user) {
        String sessionId = UUID.randomUUID().toString();
        UserSession session = new UserSession(user, System.currentTimeMillis());
        sessions.put(sessionId, session);
        return sessionId;
    }
    
    public Optional<User> getUserBySession(String sessionId) {
        UserSession session = sessions.get(sessionId);
        if (session != null && !session.isExpired()) {
            // Reload user from database to ensure we have the latest information
            User sessionUser = session.getUser();
            return userRepository.findById(sessionUser.getId());
        }
        return Optional.empty();
    }
    
    public void invalidateSession(String sessionId) {
        sessions.remove(sessionId);
    }
    
    public User register(String username, String password, String phone, String gender) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists");
        }
        
        User user = new User();
        user.setUsername(username);
        user.setPassword(password); // In production, hash with BCrypt
        user.setPhone(phone);
        user.setGender(gender);
        user.setRole(User.Role.USER); // New users are regular users by default
        
        return userRepository.save(user);
    }
    
    public User updateProfile(Long userId, String username, String phone, String gender) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        // Check if username is being changed and if it's already taken
        if (username != null && !username.equals(user.getUsername())) {
            if (userRepository.existsByUsername(username)) {
                throw new IllegalArgumentException("Username already exists");
            }
            user.setUsername(username);
        }
        
        if (phone != null) {
            user.setPhone(phone);
        }
        
        if (gender != null) {
            user.setGender(gender);
        }
        
        return userRepository.save(user);
    }
    
    public Optional<User> getUserById(Long userId) {
        return userRepository.findById(userId);
    }
    
    public void initializeDefaultUsers() {
        if (userRepository.count() == 0) {
            // Create admin user
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("admin123");
            admin.setRole(User.Role.ADMIN);
            userRepository.save(admin);
            
            // Create regular user
            User user = new User();
            user.setUsername("user");
            user.setPassword("user123");
            user.setRole(User.Role.USER);
            userRepository.save(user);
        }
    }
    
    private static class UserSession {
        private final User user;
        private final long createdAt;
        private static final long SESSION_TIMEOUT = 3600000; // 1 hour
        
        public UserSession(User user, long createdAt) {
            this.user = user;
            this.createdAt = createdAt;
        }
        
        public User getUser() {
            return user;
        }
        
        public boolean isExpired() {
            return System.currentTimeMillis() - createdAt > SESSION_TIMEOUT;
        }
    }
}
