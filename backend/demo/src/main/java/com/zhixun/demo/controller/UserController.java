package com.zhixun.demo.controller;

import com.zhixun.demo.Entity.User;
import com.zhixun.demo.Service.UserService;
import com.zhixun.demo.dto.request.LoginRequest;
import com.zhixun.demo.dto.request.RegisterRequest;
import com.zhixun.demo.dto.response.ApiResponse;
import com.zhixun.demo.dto.response.UserResponse;
import com.zhixun.demo.exception.CustomException;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    // 注册接口
    @PostMapping("/register")
    public ApiResponse<UserResponse> register(@RequestBody RegisterRequest request) {
        try {
            User user = userService.register(request);
            UserResponse response = convertToResponse(user);
            return ApiResponse.success(response);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 登录接口
    @PostMapping("/login")
    public ApiResponse<UserResponse> login(@RequestBody LoginRequest request, HttpSession session) {
        try {
            User user = userService.login(request);
            // 修复：使用正确的键名存储用户信息，与FileController中检查的键名一致
            session.setAttribute("currentUser", user);
            
            UserResponse response = convertToResponse(user);
            return ApiResponse.success(response);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 获取用户信息接口
    @GetMapping("/me")
    public ApiResponse<UserResponse> getCurrentUser(HttpSession session) {
        // 修复：使用正确的键名获取用户信息
        User user = (User) session.getAttribute("currentUser");
        if (user == null) {
            return ApiResponse.error("用户未登录");
        }
        
        UserResponse response = convertToResponse(user);
        return ApiResponse.success(response);
    }

    // 退出登录接口
    @PostMapping("/logout")
    public ApiResponse<String> logout(HttpSession session) {
        session.invalidate();
        return ApiResponse.success("退出成功");
    }

    // 统计用户数量接口
    @GetMapping("/count")
    public ApiResponse<Long> getUserCount() {
        long count = userService.getUserCount();
        return ApiResponse.success(count);
    }
    
    // 获取所有用户接口（分页）
    @GetMapping("/list")
    public ApiResponse<List<UserResponse>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            List<User> users = userService.getAllUsers(page, size);
            List<UserResponse> responses = users.stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (Exception e) {
            return ApiResponse.error("获取用户列表失败: " + e.getMessage());
        }
    }

    private UserResponse convertToResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setOtherContact(user.getOtherContact());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());
        return response;
    }
}