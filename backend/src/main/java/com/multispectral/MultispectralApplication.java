package com.multispectral;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class MultispectralApplication {
    public static void main(String[] args) {
        SpringApplication.run(MultispectralApplication.class, args);
    }
}
