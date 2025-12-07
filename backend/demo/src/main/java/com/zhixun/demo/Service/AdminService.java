// Service/AdminService.java
package com.zhixun.demo.Service;

import com.zhixun.demo.Entity.Admin;
import com.zhixun.demo.dto.request.LoginRequest;

import java.util.List;

public interface AdminService {
    Admin login(LoginRequest request);
    
    void initializeDefaultAdmin();
    
    boolean adminExists(String adminName);
    
    Admin createAdmin(String adminName, String password, String email);
    
    List<Admin> getAllAdmins();
    
    void deleteAdmin(int adminId);
    
    void changePassword(int adminId, String oldPassword, String newPassword);
    
    void updateEmail(int adminId, String email);
    
    SystemStats getSystemStats();
    
    // 添加重置默认管理员密码的方法
    void resetDefaultAdminPassword(String newPassword);
    
    class SystemStats {
        private long totalUsers;
        private long totalItems;
        private long totalLostRecords;
        private long totalMatches;
        private long pendingMatches;
        private long confirmedMatches;
        
        // Getters and Setters
        public long getTotalUsers() { return totalUsers; }
        public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
        
        public long getTotalItems() { return totalItems; }
        public void setTotalItems(long totalItems) { this.totalItems = totalItems; }
        
        public long getTotalLostRecords() { return totalLostRecords; }
        public void setTotalLostRecords(long totalLostRecords) { this.totalLostRecords = totalLostRecords; }
        
        public long getTotalMatches() { return totalMatches; }
        public void setTotalMatches(long totalMatches) { this.totalMatches = totalMatches; }
        
        public long getPendingMatches() { return pendingMatches; }
        public void setPendingMatches(long pendingMatches) { this.pendingMatches = pendingMatches; }
        
        public long getConfirmedMatches() { return confirmedMatches; }
        public void setConfirmedMatches(long confirmedMatches) { this.confirmedMatches = confirmedMatches; }
    }
}