package com.zhixun.demo.controller;

import com.zhixun.demo.Service.FileService;
import com.zhixun.demo.dto.response.ApiResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
public class FileController {

    @Autowired
    private FileService fileService;
    
    // 从配置文件读取认证严格模式设置
    @Value("${admin.auth.strict-mode:true}")
    private boolean strictAuthMode;

    /**
     * 上传单个文件
     */
    @PostMapping("/upload")
    public ApiResponse<Map<String, String>> uploadFile(@RequestParam("file") MultipartFile file, HttpSession session) {
        // 检查用户是否已登录
        Object currentUser = session.getAttribute("currentUser");
        Object currentAdmin = session.getAttribute("admin");
        
        // 根据配置决定是否使用严格认证模式
        if (currentUser == null && currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        String fileUrl = fileService.uploadFile(file);
        
        Map<String, String> result = new HashMap<>();
        result.put("url", fileUrl);
        result.put("filename", file.getOriginalFilename());
        
        return ApiResponse.success("文件上传成功", result);
    }

    /**
     * 上传图片(专门用于物品图片)
     */
    @PostMapping("/upload/image")
    public ApiResponse<Map<String, String>> uploadImage(@RequestParam("image") MultipartFile image, HttpSession session) {
        // 检查用户是否已登录
        Object currentUser = session.getAttribute("currentUser");
        Object currentAdmin = session.getAttribute("admin");
        
        // 根据配置决定是否使用严格认证模式
        if (currentUser == null && currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        if (!fileService.isValidImageFile(image)) {
            return ApiResponse.error("请上传有效的图片文件");
        }
        
        String imageUrl = fileService.uploadFile(image);
        
        Map<String, String> result = new HashMap<>();
        result.put("url", imageUrl);
        result.put("filename", image.getOriginalFilename());
        
        return ApiResponse.success("图片上传成功", result);
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/delete")
    public ApiResponse<Void> deleteFile(@RequestParam("url") String fileUrl, HttpSession session) {
        // 检查用户是否已登录
        Object currentUser = session.getAttribute("currentUser");
        Object currentAdmin = session.getAttribute("admin");
        
        // 根据配置决定是否使用严格认证模式
        if (currentUser == null && currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        fileService.deleteFile(fileUrl);
        return ApiResponse.success("文件删除成功", null);
    }
}