package com.credeer.kyc.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class FileUploadConfig implements WebMvcConfigurer {
    
    // File upload configuration is handled via application.yml
    // spring.servlet.multipart settings
}