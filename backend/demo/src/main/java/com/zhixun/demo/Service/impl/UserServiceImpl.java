package com.zhixun.demo.Service.impl;

import com.zhixun.demo.Entity.User;
import com.zhixun.demo.Repository.UserRepository;
import com.zhixun.demo.Service.UserService;
import com.zhixun.demo.dto.request.RegisterRequest;
import com.zhixun.demo.dto.request.UpdateUserRequest;
import com.zhixun.demo.exception.CustomException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public User register(RegisterRequest request) {
        // 检查用户名是否已被使用
        if (userRepository.existsByName(request.getName())) {
            throw new CustomException("用户名已被注册");
        }
        
        // 检查手机号是否已被使用
        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new CustomException("手机号已被注册");
        }

        User user = new User();
        user.setName(request.getName());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setPassword(request.getPassword()); // 注意：这里应该加密密码
        user.setOtherContact(request.getOtherContact());
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }

    @Override
    public User login(com.zhixun.demo.dto.request.LoginRequest request) {
        User user = userRepository.findByName(request.getName())
                .orElseThrow(() -> new CustomException("用户不存在"));

        // 注意：这里应该验证密码
        if (!user.getPassword().equals(request.getPassword())) {
            throw new CustomException("密码错误");
        }

        return user;
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new CustomException("用户不存在"));
    }

    @Override
    public User updateUser(Long id, UpdateUserRequest request) {
        User user = getUserById(id);
        
        user.setName(request.getName());
        user.setOtherContact(request.getOtherContact());
        user.setUpdatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }

    @Override
    public void changePassword(Long id, String oldPassword, String newPassword) {
        User user = getUserById(id);

        // 验证旧密码
        if (!user.getPassword().equals(oldPassword)) {
            throw new CustomException("旧密码错误");
        }

        // 更新密码
        user.setPassword(newPassword); // 注意：这里应该加密新密码
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);
    }

    @Override
    public boolean isPhoneNumberAvailable(String phoneNumber) {
        return !userRepository.existsByPhoneNumber(phoneNumber);
    }
    
    @Override
    public long getUserCount() {
        return userRepository.count();
    }
    
    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    @Override
    public List<User> getAllUsers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return userRepository.findAll(pageable).getContent();
    }
    
    @Override
    public List<User> searchUsers(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllUsers();
        }
        return userRepository.findByNameContainingOrPhoneNumberContaining(keyword, keyword);
    }
    
    @Override
    public void deleteUser(Long id) {
        User user = getUserById(id);
        userRepository.delete(user);
    }
}