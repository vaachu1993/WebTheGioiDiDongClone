package com.example.webbanhangthegioididong.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Lấy đường dẫn tuyệt đối đến thư mục uploads
        Path uploadPath = Paths.get("uploads").toAbsolutePath().normalize();
        String uploadPathStr = uploadPath.toUri().toString();

        // Cấu hình Spring Boot để serve file từ thư mục uploads
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadPathStr);
    }
}

