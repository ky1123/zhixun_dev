package com.zhixun.demo.Service;

import com.zhixun.demo.Entity.User;
import com.zhixun.demo.dto.request.RegisterRequest;
import com.zhixun.demo.dto.request.UpdateUserRequest;

import java.util.List;

public interface UserService {

    User register(RegisterRequest request);

    User login(com.zhixun.demo.dto.request.LoginRequest request);

    User getUserById(Long id);

    User updateUser(Long id, UpdateUserRequest request);

    void changePassword(Long id, String oldPassword, String newPassword);

    boolean isPhoneNumberAvailable(String phoneNumber);
    
    // 添加用户统计方法
    long getUserCount();
    
    // 管理员功能：获取所有用户
    List<User> getAllUsers();
    
    // 管理员功能：获取所有用户（分页）
    List<User> getAllUsers(int page, int size);
    
    // 管理员功能：搜索用户
    List<User> searchUsers(String keyword);
    
    // 管理员功能：删除用户
    void deleteUser(Long id);
}