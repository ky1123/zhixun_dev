package com.zhixun.demo.controller;

import com.zhixun.demo.Entity.Item;
import com.zhixun.demo.Entity.User;
import com.zhixun.demo.Service.ItemService;
import com.zhixun.demo.dto.request.CreateItemRequest;
import com.zhixun.demo.dto.response.ApiResponse;
import com.zhixun.demo.dto.response.ItemResponse;
import com.zhixun.demo.exception.CustomException;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/item")
public class ItemController {

    @Autowired
    private ItemService itemService;
    
    // 从配置文件读取认证严格模式设置
    @Value("${admin.auth.strict-mode:true}")
    private boolean strictAuthMode;

    // 创建物品记录
    @PostMapping
    public ApiResponse<ItemResponse> createItem(@RequestBody CreateItemRequest request, HttpSession session) {
        try {
            // 检查用户是否已登录
            User currentUser = (User) session.getAttribute("currentUser");
            Object currentAdmin = session.getAttribute("admin");
            
            // 根据配置决定是否使用严格认证模式
            if (currentUser == null && currentAdmin == null && strictAuthMode) {
                return ApiResponse.error("请先登录");
            }
            
            // 如果是严格模式或用户已登录，则继续创建物品
            Long userId = currentUser != null ? currentUser.getId() : null;
            Item item = itemService.createItem(request, userId);
            ItemResponse response = convertToResponse(item);
            return ApiResponse.success(response);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 获取物品详情
    @GetMapping("/{id}")
    public ApiResponse<ItemResponse> getItem(@PathVariable Long id) {
        try {
            Item item = itemService.getItemById(id);
            ItemResponse response = convertToResponse(item);
            return ApiResponse.success(response);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 获取最近的物品记录
    @GetMapping("/recent")
    public ApiResponse<List<ItemResponse>> getRecentItems() {
        try {
            List<Item> items = itemService.getRecentItems();
            List<ItemResponse> responses = items.stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 搜索物品
    @GetMapping("/search")
    public ApiResponse<List<ItemResponse>> searchItems(@RequestParam(required = false) String keyword) {
        try {
            List<Item> items = itemService.searchItems(keyword);
            List<ItemResponse> responses = items.stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 获取用户发布的物品
    @GetMapping("/my")
    public ApiResponse<List<ItemResponse>> getUserItems(HttpSession session) {
        try {
            // 检查用户是否已登录
            User currentUser = (User) session.getAttribute("currentUser");
            Object currentAdmin = session.getAttribute("admin");
            
            // 根据配置决定是否使用严格认证模式
            if (currentUser == null && currentAdmin == null && strictAuthMode) {
                return ApiResponse.error("请先登录");
            }
            
            if (currentUser == null) {
                return ApiResponse.error("用户未登录");
            }

            List<Item> items = itemService.getItemsByUser(currentUser.getId());
            List<ItemResponse> responses = items.stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 更新物品状态
    @PutMapping("/{id}/status")
    public ApiResponse<ItemResponse> updateItemStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            Item item = itemService.updateItemStatus(id, status);
            ItemResponse response = convertToResponse(item);
            return ApiResponse.success(response);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 删除物品记录
    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteItem(@PathVariable Long id) {
        try {
            itemService.deleteItem(id);
            return ApiResponse.success("删除成功");
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 统计物品数量接口
    @GetMapping("/count")
    public ApiResponse<Long> getItemCount() {
        long count = itemService.getItemCount();
        return ApiResponse.success(count);
    }

    // 转换Item实体为响应DTO
    private ItemResponse convertToResponse(Item item) {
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
}