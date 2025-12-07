package com.zhixun.demo.controller;

import com.zhixun.demo.Entity.Admin;
import com.zhixun.demo.Entity.Item;
import com.zhixun.demo.Entity.LostRecord;
import com.zhixun.demo.Entity.Match;
import com.zhixun.demo.Entity.User;
import com.zhixun.demo.Service.AdminService;
import com.zhixun.demo.Service.ItemService;
import com.zhixun.demo.Service.LostRecordService;
import com.zhixun.demo.Service.MatchService;
import com.zhixun.demo.Service.UserService;
import com.zhixun.demo.dto.request.CreateItemRequest;
import com.zhixun.demo.dto.request.CreateLostRecordRequest;
import com.zhixun.demo.dto.request.LoginRequest;
import com.zhixun.demo.dto.request.RegisterRequest;
import com.zhixun.demo.dto.request.UpdateUserRequest;
import com.zhixun.demo.dto.response.ApiResponse;
import com.zhixun.demo.dto.response.ItemResponse;
import com.zhixun.demo.dto.response.LostRecordResponse;
import com.zhixun.demo.dto.response.MatchResponse;
import com.zhixun.demo.dto.response.UserResponse;
import com.zhixun.demo.exception.CustomException;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ItemService itemService;
    
    @Autowired
    private LostRecordService lostRecordService;
    
    @Autowired
    private MatchService matchService;
    
    // 从配置文件读取认证严格模式设置
    @Value("${admin.auth.strict-mode:true}")
    private boolean strictAuthMode;

    /**
     * 管理员登录
     */
    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody LoginRequest request, HttpSession session) {
        Admin admin = adminService.login(request);
        
        // 将管理员信息存储在Session中
        session.setAttribute("admin", admin);
        
        Map<String, Object> response = new HashMap<>();
        response.put("id", admin.getId());
        response.put("name", admin.getAdminName());
        response.put("email", admin.getEmail());
        
        return ApiResponse.success("登录成功", response);
    }

    /**
     * 管理员登出
     */
    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpSession session) {
        session.removeAttribute("admin");
        return ApiResponse.success("登出成功", null);
    }

    /**
     * 创建管理员
     */
    @PostMapping("/create")
    public ApiResponse<Map<String, Object>> createAdmin(
            @RequestParam String adminName,
            @RequestParam String password,
            @RequestParam(required = false) String email,
            HttpSession session) {
        // 检查是否已登录
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        Admin admin = adminService.createAdmin(adminName, password, email);
        
        Map<String, Object> response = new HashMap<>();
        response.put("id", admin.getId());
        response.put("adminName", admin.getAdminName());
        response.put("email", admin.getEmail());
        
        return ApiResponse.success("管理员创建成功", response);
    }

    /**
     * 获取所有管理员列表
     */
    @GetMapping("/list")
    public ApiResponse<List<Admin>> getAllAdmins(HttpSession session) {
        // 检查是否已登录
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        List<Admin> admins = adminService.getAllAdmins();
        return ApiResponse.success(admins);
    }

    /**
     * 删除管理员
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteAdmin(@PathVariable int id, HttpSession session) {
        // 检查是否已登录
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        adminService.deleteAdmin(id);
        return ApiResponse.success("管理员删除成功", null);
    }

    /**
     * 修改管理员密码
     */
    @PutMapping("/{id}/password")
    public ApiResponse<Void> changePassword(
            @PathVariable int id,
            @RequestParam String oldPassword,
            @RequestParam String newPassword,
            HttpSession session) {
        // 检查是否已登录
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        adminService.changePassword(id, oldPassword, newPassword);
        return ApiResponse.success("密码修改成功", null);
    }

    /**
     * 更新管理员邮箱
     */
    @PutMapping("/{id}/email")
    public ApiResponse<Void> updateEmail(
            @PathVariable int id,
            @RequestParam String email,
            HttpSession session) {
        // 检查是否已登录
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        adminService.updateEmail(id, email);
        return ApiResponse.success("邮箱更新成功", null);
    }

    /**
     * 获取系统统计信息
     */
    @GetMapping("/stats")
    public ApiResponse<AdminService.SystemStats> getSystemStats(HttpSession session) {
        // 检查是否已登录
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        AdminService.SystemStats stats = adminService.getSystemStats();
        return ApiResponse.success(stats);
    }

    /**
     * 检查是否已登录
     */
    @GetMapping("/check-login")
    public ApiResponse<Map<String, Object>> checkLogin(HttpSession session) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return ApiResponse.success("未登录", null);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("id", admin.getId());
        response.put("name", admin.getAdminName());
        response.put("email", admin.getEmail());
        
        return ApiResponse.success("已登录", response);
    }

    /**
     * 手动初始化默认管理员(用于故障恢复)
     */
    @PostMapping("/init-default")
    public ApiResponse<Map<String, Object>> initializeDefaultAdmin() {
        adminService.initializeDefaultAdmin();
        return ApiResponse.success("默认管理员初始化成功", null);
    }

    /**
     * 检查管理员是否存在
     */
    @GetMapping("/exists")
    public ApiResponse<Boolean> checkAdminExists(@RequestParam String adminName) {
        boolean exists = adminService.adminExists(adminName);
        String message = exists ? "管理员已存在" : "管理员不存在";
        return ApiResponse.success(message, exists);
    }
    
    /**
     * 重置默认管理员密码
     */
    @PostMapping("/reset-default-password")
    public ApiResponse<Map<String, Object>> resetDefaultPassword(@RequestParam String newPassword) {
        // 这里可以添加一些额外的安全检查
        adminService.resetDefaultAdminPassword(newPassword);
        return ApiResponse.success("默认管理员密码重置成功", null);
    }
    
    // ==================== 用户管理接口 ====================
    
    /**
     * 获取用户列表（支持搜索）
     */
    @GetMapping("/users")
    public ApiResponse<List<UserResponse>> getUsers(
            @RequestParam(required = false) String keyword,
            HttpSession session) {
        // 检查是否已登录
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        try {
            List<User> users;
            if (keyword != null && !keyword.trim().isEmpty()) {
                users = userService.searchUsers(keyword);
            } else {
                users = userService.getAllUsers();
            }
            
            List<UserResponse> responses = users.stream()
                    .map(this::convertToUserResponse)
                    .collect(Collectors.toList());
            
            return ApiResponse.success(responses);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 创建用户
     */
    @PostMapping("/users")
    public ApiResponse<UserResponse> createUser(@RequestBody RegisterRequest request, HttpSession session) {
        // 检查是否已登录
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        try {
            User user = userService.register(request);
            UserResponse response = convertToUserResponse(user);
            return ApiResponse.success("用户创建成功", response);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 更新用户
     */
    @PutMapping("/users/{id}")
    public ApiResponse<UserResponse> updateUser(
            @PathVariable Long id, 
            @RequestBody UpdateUserRequest request, 
            HttpSession session) {
        // 检查是否已登录
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        try {
            User user = userService.updateUser(id, request);
            UserResponse response = convertToUserResponse(user);
            return ApiResponse.success("用户更新成功", response);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 删除用户
     */
    @DeleteMapping("/users/{id}")
    public ApiResponse<String> deleteUser(@PathVariable Long id, HttpSession session) {
        // 检查是否已登录
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        try {
            userService.deleteUser(id);
            return ApiResponse.success("用户删除成功");
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    // ==================== 物品管理接口 ====================
    
    /**
     * 获取物品列表（支持搜索）
     */
    @GetMapping("/items")
    public ApiResponse<List<ItemResponse>> getItems(
            @RequestParam(required = false) String keyword,
            HttpSession session) {
        // 检查是否已登录
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        try {
            List<Item> items;
            if (keyword != null && !keyword.trim().isEmpty()) {
                items = itemService.searchItems(keyword);
            } else {
                items = itemService.getAllItems();
            }
            
            List<ItemResponse> responses = items.stream()
                    .map(this::convertToItemResponse)
                    .collect(Collectors.toList());
            
            return ApiResponse.success(responses);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 创建物品
     */
    @PostMapping("/items")
    public ApiResponse<ItemResponse> createItem(@RequestBody CreateItemRequest request, HttpSession session) {
        // 检查是否已登录
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        try {
            // 由于是管理员操作，需要指定发布者ID
            Long ownerId = request.getOwnerId();
            if (ownerId == null) {
                return ApiResponse.error("必须指定发布者ID");
            }
            
            Item item = itemService.createItem(request, ownerId);
            ItemResponse response = convertToItemResponse(item);
            return ApiResponse.success("物品创建成功", response);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 更新物品
     */
    @PutMapping("/items/{id}")
    public ApiResponse<ItemResponse> updateItem(
            @PathVariable Long id, 
            @RequestBody CreateItemRequest request, 
            HttpSession session) {
        // 检查是否已登录
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        try {
            // 获取现有物品
            Item existingItem = itemService.getItemById(id);
            
            // 更新物品属性
            existingItem.setItemName(request.getItemName());
            existingItem.setDescription(request.getDescription());
            existingItem.setCategory(request.getCategory());
            existingItem.setFoundCampusArea(request.getFoundCampusArea());
            existingItem.setFoundSpecificLocation(request.getFoundSpecificLocation());
            existingItem.setFoundTime(request.getFoundTime());
            existingItem.setImageUrl(request.getImageUrl());
            
            // 如果提供了新的发布者ID，则更新发布者
            if (request.getOwnerId() != null) {
                User owner = userService.getUserById(request.getOwnerId());
                existingItem.setFinderUser(owner);
            }
            
            // 保存更新后的物品
            Item updatedItem = itemService.updateItem(existingItem);
            ItemResponse response = convertToItemResponse(updatedItem);
            return ApiResponse.success("物品更新成功", response);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 删除物品
     */
    @DeleteMapping("/items/{id}")
    public ApiResponse<String> deleteItem(@PathVariable Long id, HttpSession session) {
        // 检查是否已登录
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        try {
            itemService.deleteItem(id);
            return ApiResponse.success("物品删除成功");
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    // ==================== 失物记录管理接口 ====================
    
    /**
     * 获取失物记录列表（支持搜索）
     */
    @GetMapping("/lost-records")
    public ApiResponse<List<LostRecordResponse>> getLostRecords(
            @RequestParam(required = false) String keyword,
            HttpSession session) {
        // 检查是否已登录
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        try {
            List<LostRecord> lostRecords;
            if (keyword != null && !keyword.trim().isEmpty()) {
                lostRecords = lostRecordService.searchLostRecords(keyword);
            } else {
                lostRecords = lostRecordService.getAllLostRecords();
            }
            
            List<LostRecordResponse> responses = lostRecords.stream()
                    .map(this::convertToLostRecordResponse)
                    .collect(Collectors.toList());
            
            return ApiResponse.success(responses);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 创建失物记录
     */
    @PostMapping("/lost-records")
    public ApiResponse<LostRecordResponse> createLostRecord(@RequestBody CreateLostRecordRequest request, HttpSession session) {
        // 检查是否已登录
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        try {
            // 由于是管理员操作，需要指定发布者ID
            Long ownerId = request.getOwnerId();
            if (ownerId == null) {
                return ApiResponse.error("必须指定发布者ID");
            }
            
            LostRecord lostRecord = lostRecordService.createLostRecord(request, ownerId);
            LostRecordResponse response = convertToLostRecordResponse(lostRecord);
            return ApiResponse.success("失物记录创建成功", response);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 更新失物记录
     */
    @PutMapping("/lost-records/{id}")
    public ApiResponse<LostRecordResponse> updateLostRecord(
            @PathVariable Long id, 
            @RequestBody CreateLostRecordRequest request, 
            HttpSession session) {
        // 检查是否已登录
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        try {
            // 获取现有失物记录
            LostRecord existingRecord = lostRecordService.getLostRecordById(id);
            
            // 更新失物记录属性
            existingRecord.setItemName(request.getItemName());
            existingRecord.setDescription(request.getDescription());
            existingRecord.setCategory(request.getCategory());
            existingRecord.setLostCampusArea(request.getLostCampusArea());
            existingRecord.setLostSpecificLocation(request.getLostSpecificLocation());
            existingRecord.setLostTime(request.getLostTime());
            existingRecord.setImageUrl(request.getImageUrl());
            // 移除了对contactPhone的设置，因为现在从用户实体中获取
            
            // 如果提供了新的发布者ID，则更新发布者
            if (request.getOwnerId() != null) {
                User owner = userService.getUserById(request.getOwnerId());
                existingRecord.setOwnerUser(owner);
                // 更新联系人电话为新用户的电话
                existingRecord.setContactPhone(owner.getPhoneNumber());
            }
            
            // 保存更新后的失物记录
            LostRecord updatedRecord = lostRecordService.updateLostRecord(existingRecord);
            LostRecordResponse response = convertToLostRecordResponse(updatedRecord);
            return ApiResponse.success("失物记录更新成功", response);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 删除失物记录
     */
    @DeleteMapping("/lost-records/{id}")
    public ApiResponse<String> deleteLostRecord(@PathVariable Long id, HttpSession session) {
        // 检查是否已登录
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        try {
            lostRecordService.deleteLostRecord(id);
            return ApiResponse.success("失物记录删除成功");
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    // ==================== 匹配记录管理接口 ====================
    
    /**
     * 获取匹配记录列表（支持状态筛选）
     */
    @GetMapping("/matches")
    public ApiResponse<List<MatchResponse>> getMatches(
            @RequestParam(required = false) String status,
            HttpSession session) {
        // 检查是否已登录
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        try {
            List<Match> matches;
            if (status != null && !status.trim().isEmpty()) {
                matches = matchService.getMatchesByStatus(status);
            } else {
                matches = matchService.getAllMatches();
            }
            
            List<MatchResponse> responses = matches.stream()
                    .map(this::convertToMatchResponse)
                    .collect(Collectors.toList());
            
            return ApiResponse.success(responses);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 删除匹配记录
     */
    @DeleteMapping("/matches/{id}")
    public ApiResponse<String> deleteMatch(@PathVariable Long id, HttpSession session) {
        // 检查是否已登录
        Admin currentAdmin = (Admin) session.getAttribute("admin");
        if (currentAdmin == null && strictAuthMode) {
            throw new RuntimeException("请先登录");
        }
        
        try {
            matchService.deleteMatch(id, currentAdmin.getId(), true);
            return ApiResponse.success("匹配记录删除成功");
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    // ==================== 转换方法 ====================
    
    private UserResponse convertToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setOtherContact(user.getOtherContact());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());
        return response;
    }
    
    private ItemResponse convertToItemResponse(Item item) {
        ItemResponse response = new ItemResponse();
        response.setId(item.getId());
        response.setItemName(item.getItemName());
        response.setDescription(item.getDescription());
        response.setFoundCampusArea(item.getFoundCampusArea());
        response.setFoundSpecificLocation(item.getFoundSpecificLocation());
        response.setCategory(item.getCategory());
        response.setImageUrl(item.getImageUrl());
        response.setStatus(item.getStatus());
        if (item.getFinderUser() != null) {
            response.setFinderUserId(item.getFinderUser().getId());
            response.setFinderUserName(item.getFinderUser().getName());
        }
        response.setFoundTime(item.getFoundTime());
        response.setCreatedAt(item.getCreatedAt());
        response.setUpdatedAt(item.getUpdatedAt());
        return response;
    }
    
    private LostRecordResponse convertToLostRecordResponse(LostRecord lostRecord) {
        LostRecordResponse response = new LostRecordResponse();
        response.setId(lostRecord.getId());
        response.setItemName(lostRecord.getItemName());
        response.setDescription(lostRecord.getDescription());
        response.setLostCampusArea(lostRecord.getLostCampusArea());
        response.setLostSpecificLocation(lostRecord.getLostSpecificLocation());
        response.setCategory(lostRecord.getCategory());
        response.setImageUrl(lostRecord.getImageUrl());
        response.setContactPhone(lostRecord.getContactPhone());
        response.setStatus(lostRecord.getStatus());
        if (lostRecord.getOwnerUser() != null) {
            response.setOwnerUserId(lostRecord.getOwnerUser().getId());
            response.setOwnerUserName(lostRecord.getOwnerUser().getName());
        }
        response.setLostTime(lostRecord.getLostTime());
        response.setCreatedAt(lostRecord.getCreatedAt());
        response.setUpdatedAt(lostRecord.getUpdatedAt());
        return response;
    }
    
    private MatchResponse convertToMatchResponse(Match match) {
        MatchResponse response = new MatchResponse();
        response.setId(match.getId());
        response.setMatchScore(match.getMatchScore());
        response.setMatchReason(match.getMatchReason());
        response.setStatus(match.getStatus());
        response.setOwnerConfirmed(match.getOwnerConfirmed());
        response.setFinderConfirmed(match.getFinderConfirmed());
        response.setConfirmedAt(match.getConfirmedAt());
        response.setCreatedAt(match.getCreatedAt());
        response.setUpdatedAt(match.getUpdatedAt());

        // 设置丢失记录信息
        if (match.getLostRecord() != null) {
            response.setLostRecordId(match.getLostRecord().getId());
            response.setLostItemName(match.getLostRecord().getItemName());
            // 使用分级地点信息
            if (match.getLostRecord().getLostCampusArea() != null && match.getLostRecord().getLostSpecificLocation() != null) {
                response.setLostLocation(match.getLostRecord().getLostCampusArea() + "-" + match.getLostRecord().getLostSpecificLocation());
            } else if (match.getLostRecord().getLostCampusArea() != null) {
                response.setLostLocation(match.getLostRecord().getLostCampusArea());
            } else if (match.getLostRecord().getLostSpecificLocation() != null) {
                response.setLostLocation(match.getLostRecord().getLostSpecificLocation());
            }
            response.setLostTime(match.getLostRecord().getLostTime());
            response.setLostRecordImageUrl(match.getLostRecord().getImageUrl());
            if (match.getLostRecord().getOwnerUser() != null) {
                response.setOwnerUserId(match.getLostRecord().getOwnerUser().getId());
                response.setOwnerUserName(match.getLostRecord().getOwnerUser().getName());
            }
        }

        // 设置拾获物品信息
        if (match.getFoundItem() != null) {
            response.setFoundItemId(match.getFoundItem().getId());
            response.setFoundItemName(match.getFoundItem().getItemName());
            // 使用分级地点信息
            if (match.getFoundItem().getFoundCampusArea() != null && match.getFoundItem().getFoundSpecificLocation() != null) {
                response.setFoundLocation(match.getFoundItem().getFoundCampusArea() + "-" + match.getFoundItem().getFoundSpecificLocation());
            } else if (match.getFoundItem().getFoundCampusArea() != null) {
                response.setFoundLocation(match.getFoundItem().getFoundCampusArea());
            } else if (match.getFoundItem().getFoundSpecificLocation() != null) {
                response.setFoundLocation(match.getFoundItem().getFoundSpecificLocation());
            }
            response.setFoundTime(match.getFoundItem().getFoundTime());
            response.setFoundItemImageUrl(match.getFoundItem().getImageUrl());
            if (match.getFoundItem().getFinderUser() != null) {
                response.setFinderUserId(match.getFoundItem().getFinderUser().getId());
                response.setFinderUserName(match.getFoundItem().getFinderUser().getName());
            }
        }

        // 设置匹配操作者信息
        if (match.getMatchedByUser() != null) {
            response.setMatchedByUserId(match.getMatchedByUser().getId());
            response.setMatchedByUserName(match.getMatchedByUser().getName());
        }

        return response;
    }
}