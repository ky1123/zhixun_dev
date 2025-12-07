package com.zhixun.demo.config;

import com.zhixun.demo.Service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 应用启动初始化配置
 */
@Component
public class ApplicationStartupConfig implements CommandLineRunner {

    @Autowired
    private AdminService adminService;

    @Value("${app.init.default-admin:true}")
    private boolean initDefaultAdmin;
    
    @Value("${file.upload.path:./uploads}")
    private String uploadPath;

    @Override
    public void run(String... args) throws Exception {
        // 确保上传目录存在
        Path uploadDirPath = Paths.get(uploadPath).toAbsolutePath().normalize();
        File uploadDir = uploadDirPath.toFile();
        if (!uploadDir.exists()) {
            boolean created = uploadDir.mkdirs();
            if (created) {
                System.out.println("成功创建上传目录: " + uploadDir.getAbsolutePath());
            } else {
                System.err.println("创建上传目录失败: " + uploadDir.getAbsolutePath());
            }
        }
        
        // 初始化默认管理员账户
        if (initDefaultAdmin) {
            adminService.initializeDefaultAdmin();
        }
        
        System.out.println("=================================");
        System.out.println("校园失物招领系统已启动");
        // 注意：根据安全规范，不应在日志中输出默认账号密码
        System.out.println("=================================");
    }
}