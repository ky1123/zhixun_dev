package com.zhixun.demo.controller;

import com.zhixun.demo.Entity.Admin;
import com.zhixun.demo.Service.AdminService;
import com.zhixun.demo.dto.request.LoginRequest;
import com.zhixun.demo.dto.response.ApiResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ultimateAdmin")
public class UltimateAdminController {

    @Autowired
    private AdminService adminService;
    
    // 终极管理员账号密码硬编码
    private static final String ULTIMATE_ADMIN_USERNAME = "aadmin";
    private static final String ULTIMATE_ADMIN_PASSWORD = "123qweasdzxc";

    /**
     * 终极管理员登录
     */
    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> ultimateLogin(@RequestBody LoginRequest request, HttpSession session) {
        // 验证终极管理员账号密码
        if (!ULTIMATE_ADMIN_USERNAME.equals(request.getName()) || 
            !ULTIMATE_ADMIN_PASSWORD.equals(request.getPassword())) {
            return ApiResponse.error("终极管理员账号或密码错误");
        }
        
        // 创建终极管理员对象（不存储到数据库）
        Map<String, Object> adminInfo = new HashMap<>();
        adminInfo.put("username", ULTIMATE_ADMIN_USERNAME);
        adminInfo.put("isAdmin", true);
        adminInfo.put("isUltimate", true);
        
        // 将终极管理员信息存储在Session中
        session.setAttribute("ultimateAdmin", adminInfo);
        
        Map<String, Object> response = new HashMap<>();
        response.put("username", ULTIMATE_ADMIN_USERNAME);
        response.put("isUltimate", true);
        
        return ApiResponse.success("终极管理员登录成功", response);
    }

    /**
     * 终极管理员登出
     */
    @PostMapping("/logout")
    public ApiResponse<Void> ultimateLogout(HttpSession session) {
        session.removeAttribute("ultimateAdmin");
        return ApiResponse.success("终极管理员登出成功", null);
    }

    /**
     * 检查是否已登录为终极管理员
     */
    @GetMapping("/check-login")
    public ApiResponse<Map<String, Object>> checkUltimateLogin(HttpSession session) {
        Map<String, Object> ultimateAdmin = (Map<String, Object>) session.getAttribute("ultimateAdmin");
        if (ultimateAdmin == null) {
            return ApiResponse.success("未登录", null);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("username", ultimateAdmin.get("username"));
        response.put("isUltimate", true);
        
        return ApiResponse.success("已登录为终极管理员", response);
    }

    /**
     * 获取所有普通管理员列表（终极管理员专用接口）
     */
    @GetMapping("/admins")
    public ApiResponse<List<Admin>> getAllAdmins(HttpSession session) {
        // 检查是否已登录为终极管理员
        Map<String, Object> ultimateAdmin = (Map<String, Object>) session.getAttribute("ultimateAdmin");
        if (ultimateAdmin == null) {
            return ApiResponse.error("请先登录为终极管理员");
        }
        
        List<Admin> admins = adminService.getAllAdmins();
        return ApiResponse.success(admins);
    }

    /**
     * 创建普通管理员（终极管理员专用接口）
     */
    @PostMapping("/admins")
    public ApiResponse<Map<String, Object>> createAdmin(
            @RequestParam String adminName,
            @RequestParam String password,
            @RequestParam(required = false) String email,
            HttpSession session) {
        // 检查是否已登录为终极管理员
        Map<String, Object> ultimateAdmin = (Map<String, Object>) session.getAttribute("ultimateAdmin");
        if (ultimateAdmin == null) {
            return ApiResponse.error("请先登录为终极管理员");
        }
        
        try {
            Admin admin = adminService.createAdmin(adminName, password, email);
            
            Map<String, Object> response = new HashMap<>();
            response.put("id", admin.getId());
            response.put("adminName", admin.getAdminName());
            response.put("email", admin.getEmail());
            
            return ApiResponse.success("普通管理员创建成功", response);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 删除普通管理员（终极管理员专用接口）
     */
    @DeleteMapping("/admins/{id}")
    public ApiResponse<Void> deleteAdmin(@PathVariable int id, HttpSession session) {
        // 检查是否已登录为终极管理员
        Map<String, Object> ultimateAdmin = (Map<String, Object>) session.getAttribute("ultimateAdmin");
        if (ultimateAdmin == null) {
            return ApiResponse.error("请先登录为终极管理员");
        }
        
        try {
            adminService.deleteAdmin(id);
            return ApiResponse.success("普通管理员删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
