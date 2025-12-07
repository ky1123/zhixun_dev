package com.zhixun.demo.Service.impl;

import com.zhixun.demo.Service.FileService;
import com.zhixun.demo.exception.CustomException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    @Value("${file.upload.path:./uploads}")
    private String uploadPath;

    @Value("${server.port:8088}")
    private String serverPort;

    @Value("${server.address:localhost}")
    private String serverAddress;

    // 允许的图片格式
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp", "webp"
    );

    // 最大文件大小: 10MB (增加到与Spring配置一致)
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    @Override
    public String uploadFile(MultipartFile file) {
        // 验证文件
        if (file.isEmpty()) {
            throw new CustomException("上传文件不能为空");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new CustomException("文件大小不能超过10MB");
        }

        if (!isValidImageFile(file)) {
            throw new CustomException("只支持图片格式: " + String.join(", ", ALLOWED_EXTENSIONS));
        }

        try {
            // 确保上传目录存在（使用相对路径）
            Path uploadDirPath = Paths.get(uploadPath).toAbsolutePath().normalize();
            File uploadDir = uploadDirPath.toFile();
            if (!uploadDir.exists()) {
                boolean created = uploadDir.mkdirs();
                if (!created) {
                    throw new IOException("无法创建上传目录: " + uploadDirPath.toString());
                }
            }
            
            // 检查目录是否可写
            if (!uploadDir.canWrite()) {
                throw new IOException("上传目录不可写: " + uploadDirPath.toString());
            }
            
            // 检查可用磁盘空间（至少100MB）
            long usableSpace = uploadDir.getUsableSpace();
            if (usableSpace < 100 * 1024 * 1024) {  // 100MB
                throw new IOException("磁盘空间不足，可用空间: " + (usableSpace / (1024 * 1024)) + "MB");
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = getFileExtension(originalFilename);
            String newFilename = UUID.randomUUID().toString() + "." + extension;

            // 保存文件
            Path filePath = Paths.get(uploadDir.getAbsolutePath(), newFilename);
            Files.copy(file.getInputStream(), filePath);

            // 返回文件访问URL
            String fileUrl = "http://" + serverAddress + ":" + serverPort + "/uploads/" + newFilename;
            System.out.println("文件上传成功: " + fileUrl);
            return fileUrl;

        } catch (IOException e) {
            throw new CustomException("文件上传失败: " + e.getMessage());
        }
    }

    @Override
    public void deleteFile(String fileUrl) {
        try {
            // 从URL中提取文件名
            String filename = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
            Path filePath = Paths.get(uploadPath, filename);
            
            File file = filePath.toFile();
            if (file.exists()) {
                file.delete();
                System.out.println("文件删除成功: " + filePath.toString());
            }
        } catch (Exception e) {
            throw new CustomException("文件删除失败: " + e.getMessage());
        }
    }

    @Override
    public boolean isValidImageFile(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            return false;
        }

        String extension = getFileExtension(originalFilename).toLowerCase();
        return ALLOWED_EXTENSIONS.contains(extension);
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf(".");
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex + 1).toLowerCase();
    }
}