package com.zhixun.demo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class FileUploadConfig implements WebMvcConfigurer {

    @Value("${file.upload.path:./uploads}")
    private String uploadPath;

    @Value("${file.upload.resource-path:/uploads/**}")
    private String resourcePath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 标准化路径分隔符，确保跨平台兼容性
        Path uploadDirPath = Paths.get(uploadPath).toAbsolutePath().normalize();
        File uploadDir = uploadDirPath.toFile();
        
        // 创建上传目录
        if (!uploadDir.exists()) {
            boolean created = uploadDir.mkdirs();
            if (created) {
                System.out.println("成功创建上传目录: " + uploadDir.getAbsolutePath());
            } else {
                System.err.println("创建上传目录失败: " + uploadDir.getAbsolutePath());
            }
        }

        // 配置静态资源映射
        // 访问 /uploads/** 映射到实际的文件存储路径
        registry.addResourceHandler(resourcePath)
                .addResourceLocations("file:" + uploadDir.getAbsolutePath() + File.separator);
        
        System.out.println("文件上传路径配置: " + uploadDir.getAbsolutePath());
        System.out.println("静态资源映射: " + resourcePath + " -> file:" + uploadDir.getAbsolutePath() + File.separator);
    }
}