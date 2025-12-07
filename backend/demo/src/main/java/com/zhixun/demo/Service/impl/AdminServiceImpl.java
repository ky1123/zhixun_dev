// Service/impl/AdminServiceImpl.java
package com.zhixun.demo.Service.impl;

import com.zhixun.demo.Entity.Admin;
import com.zhixun.demo.Repository.AdminRepository;
import com.zhixun.demo.Repository.ItemRepository;
import com.zhixun.demo.Repository.LostRecordRepository;
import com.zhixun.demo.Repository.MatchRepository;
import com.zhixun.demo.Repository.UserRepository;
import com.zhixun.demo.Service.AdminService;
import com.zhixun.demo.dto.request.LoginRequest;
import com.zhixun.demo.exception.CustomException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AdminServiceImpl implements AdminService {

    @Autowired
    private AdminRepository adminRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ItemRepository itemRepository;
    
    @Autowired
    private LostRecordRepository lostRecordRepository;
    
    @Autowired
    private MatchRepository matchRepository;

    // Inject PasswordEncoder to store and verify encoded passwords
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${app.default-admin.username:admin}")
    private String defaultAdminUsername;

    @Value("${app.default-admin.password:admin123}")
    private String defaultAdminPassword;

    @Override
    public Admin login(LoginRequest request) {
        Admin admin = adminRepository.findByAdminName(request.getName())
                .orElseThrow(() -> new CustomException("管理员不存在"));

        // Use PasswordEncoder to verify password
        if (!passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            throw new CustomException("密码错误");
        }

        return admin;
    }

    @Override
    public void initializeDefaultAdmin() {
        if (!adminExists(defaultAdminUsername)) {
            createAdmin(defaultAdminUsername, defaultAdminPassword, null);
            System.out.println("默认管理员账户已创建: " + defaultAdminUsername);
        } else {
            System.out.println("默认管理员账户已存在: " + defaultAdminUsername);
        }
    }

    @Override
    public boolean adminExists(String adminName) {
        return adminRepository.existsByAdminName(adminName);
    }

    @Override
    public Admin createAdmin(String adminName, String password, String email) {
        if (adminExists(adminName)) {
            throw new CustomException("管理员用户名已存在: " + adminName);
        }

        Admin admin = new Admin();
        admin.setAdminName(adminName);
        // encode password before saving
        admin.setPassword(passwordEncoder.encode(password));
        admin.setEmail(email);

        return adminRepository.save(admin);
    }

    @Override
    public List<Admin> getAllAdmins() {
        return adminRepository.findAll();
    }

    @Override
    public void deleteAdmin(int adminId) {
        Admin admin = adminRepository.findById(adminId)
                .orElseThrow(() -> new CustomException("管理员不存在"));
        
        // 防止删除最后一个管理员
        long adminCount = adminRepository.count();
        if (adminCount <= 1) {
            throw new CustomException("无法删除最后一个管理员");
        }
        
        adminRepository.delete(admin);
    }

    @Override
    public void changePassword(int adminId, String oldPassword, String newPassword) {
        Admin admin = adminRepository.findById(adminId)
                .orElseThrow(() -> new CustomException("管理员不存在"));

        // Use PasswordEncoder to compare encoded password
        if (!passwordEncoder.matches(oldPassword, admin.getPassword())) {
            throw new CustomException("原密码错误");
        }

        admin.setPassword(passwordEncoder.encode(newPassword));
        adminRepository.save(admin);
    }

    @Override
    public void updateEmail(int adminId, String email) {
        Admin admin = adminRepository.findById(adminId)
                .orElseThrow(() -> new CustomException("管理员不存在"));

        admin.setEmail(email);
        adminRepository.save(admin);
    }

    @Override
    public AdminService.SystemStats getSystemStats() {
        AdminService.SystemStats stats = new AdminService.SystemStats();
        
        stats.setTotalUsers(userRepository.count());
        stats.setTotalItems(itemRepository.count());
        stats.setTotalLostRecords(lostRecordRepository.count());
        stats.setTotalMatches(matchRepository.count());
        stats.setPendingMatches(matchRepository.countByStatus("PENDING"));
        stats.setConfirmedMatches(matchRepository.countByStatus("CONFIRMED"));
        
        return stats;
    }
    
    @Override
    public void resetDefaultAdminPassword(String newPassword) {
        Admin admin = adminRepository.findByAdminName(defaultAdminUsername)
                .orElseThrow(() -> new CustomException("默认管理员不存在，请先初始化默认管理员"));
        
        admin.setPassword(passwordEncoder.encode(newPassword));
        adminRepository.save(admin);
        System.out.println("默认管理员密码已重置");
    }
}