package com.multispectral.config;

import com.multispectral.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Paths;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private AppConfig appConfig;
    
    @Override
    public void run(String... args) throws Exception {
        // Initialize default users
        userService.initializeDefaultUsers();
        
        // Create data directories
        Files.createDirectories(Paths.get(appConfig.getStorage().getUploadDir()));
        Files.createDirectories(Paths.get(appConfig.getStorage().getResultDir()));
    }
}
