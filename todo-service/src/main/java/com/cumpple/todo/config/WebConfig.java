package com.cumpple.todo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

/**
 * Expone los archivos subidos como recursos estáticos bajo /api/todos/images/**
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${todo.upload.dir:uploads/todos}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String absolutePath = Paths.get(uploadDir).toAbsolutePath().toString();
        registry.addResourceHandler("/api/todos/images/**")
                .addResourceLocations("file:" + absolutePath + "/");
    }
}
