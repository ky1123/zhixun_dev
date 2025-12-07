package com.zhixun.demo.controller;

import com.zhixun.demo.Entity.LostRecord;
import com.zhixun.demo.Entity.User;
import com.zhixun.demo.Service.LostRecordService;
import com.zhixun.demo.dto.request.CreateLostRecordRequest;
import com.zhixun.demo.dto.response.ApiResponse;
import com.zhixun.demo.dto.response.LostRecordResponse;
import com.zhixun.demo.exception.CustomException;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/lost-record")
public class LostRecordController {

    @Autowired
    private LostRecordService lostRecordService;
    
    // 从配置文件读取认证严格模式设置
    @Value("${admin.auth.strict-mode:true}")
    private boolean strictAuthMode;

    // 创建丢失记录
    @PostMapping
    public ApiResponse<LostRecordResponse> createLostRecord(@RequestBody CreateLostRecordRequest request, HttpSession session) {
        try {
            // 检查用户是否已登录
            User currentUser = (User) session.getAttribute("currentUser");
            Object currentAdmin = session.getAttribute("admin");
            
            // 根据配置决定是否使用严格认证模式
            if (currentUser == null && currentAdmin == null && strictAuthMode) {
                return ApiResponse.error("请先登录");
            }
            
            // 如果是严格模式或用户已登录，则继续创建丢失记录
            Long userId = currentUser != null ? currentUser.getId() : null;
            LostRecord lostRecord = lostRecordService.createLostRecord(request, userId);
            LostRecordResponse response = convertToResponse(lostRecord);
            return ApiResponse.success(response);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 获取丢失记录详情
    @GetMapping("/{id}")
    public ApiResponse<LostRecordResponse> getLostRecord(@PathVariable Long id) {
        try {
            LostRecord lostRecord = lostRecordService.getLostRecordById(id);
            LostRecordResponse response = convertToResponse(lostRecord);
            return ApiResponse.success(response);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 获取最近的丢失记录
    @GetMapping("/recent")
    public ApiResponse<List<LostRecordResponse>> getRecentLostRecords() {
        try {
            List<LostRecord> lostRecords = lostRecordService.getRecentLostRecords();
            List<LostRecordResponse> responses = lostRecords.stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 搜索丢失记录
    @GetMapping("/search")
    public ApiResponse<List<LostRecordResponse>> searchLostRecords(@RequestParam(required = false) String keyword) {
        try {
            List<LostRecord> lostRecords = lostRecordService.searchLostRecords(keyword);
            List<LostRecordResponse> responses = lostRecords.stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 获取用户发布的丢失记录
    @GetMapping("/my")
    public ApiResponse<List<LostRecordResponse>> getUserLostRecords(HttpSession session) {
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

            List<LostRecord> lostRecords = lostRecordService.getLostRecordsByUser(currentUser.getId());
            List<LostRecordResponse> responses = lostRecords.stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 更新丢失记录状态
    @PutMapping("/{id}/status")
    public ApiResponse<LostRecordResponse> updateLostRecordStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            LostRecord lostRecord = lostRecordService.updateLostRecordStatus(id, status);
            LostRecordResponse response = convertToResponse(lostRecord);
            return ApiResponse.success(response);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 删除丢失记录
    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteLostRecord(@PathVariable Long id) {
        try {
            lostRecordService.deleteLostRecord(id);
            return ApiResponse.success("删除成功");
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 统计丢失记录数量接口
    @GetMapping("/count")
    public ApiResponse<Long> getLostRecordCount() {
        long count = lostRecordService.getLostRecordCount();
        return ApiResponse.success(count);
    }

    // 转换LostRecord实体为响应DTO
    private LostRecordResponse convertToResponse(LostRecord lostRecord) {
        LostRecordResponse response = new LostRecordResponse();
        response.setId(lostRecord.getId());
        response.setItemName(lostRecord.getItemName());
        response.setDescription(lostRecord.getDescription());
        response.setLostCampusArea(lostRecord.getLostCampusArea());
        response.setLostSpecificLocation(lostRecord.getLostSpecificLocation());
        response.setCategory(lostRecord.getCategory());
        response.setImageUrl(lostRecord.getImageUrl());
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
}