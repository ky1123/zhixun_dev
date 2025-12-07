package com.zhixun.demo.controller;

import com.zhixun.demo.Entity.Match;
import com.zhixun.demo.Entity.User;
import com.zhixun.demo.Service.MatchService;
import com.zhixun.demo.dto.response.ApiResponse;
import com.zhixun.demo.dto.response.MatchResponse;
import com.zhixun.demo.exception.CustomException;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/match")
public class MatchController {

    @Autowired
    private MatchService matchService;
    
    // 从配置文件读取认证严格模式设置
    @Value("${admin.auth.strict-mode:true}")
    private boolean strictAuthMode;

    // 获取用户相关的所有匹配
    @GetMapping("/my")
    public ApiResponse<List<MatchResponse>> getUserMatches(HttpSession session) {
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

            List<Match> matches = matchService.getUserMatches(currentUser.getId());
            List<MatchResponse> responses = matches.stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 管理员获取所有匹配记录
    @GetMapping("/all")
    public ApiResponse<List<MatchResponse>> getAllMatches(HttpSession session) {
        try {
            // 检查用户是否已登录
            User currentUser = (User) session.getAttribute("currentUser");
            Object currentAdmin = session.getAttribute("admin");
            
            // 根据配置决定是否使用严格认证模式
            if (currentUser == null && currentAdmin == null && strictAuthMode) {
                return ApiResponse.error("请先登录");
            }
            
            List<Match> matches = matchService.getAllMatches();
            List<MatchResponse> responses = matches.stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 确认匹配
    @PostMapping("/{id}/confirm")
    public ApiResponse<MatchResponse> confirmMatch(@PathVariable Long id, HttpSession session) {
        try {
            // 检查用户是否已登录
            User currentUser = (User) session.getAttribute("currentUser");
            Object currentAdmin = session.getAttribute("admin");
            
            // 根据配置决定是否使用严格认证模式
            if (currentUser == null && currentAdmin == null && strictAuthMode) {
                return ApiResponse.error("请先登录");
            }
            
            Match match = matchService.confirmMatch(id, currentUser != null ? currentUser.getId() : null);
            MatchResponse response = convertToResponse(match);
            return ApiResponse.success(response);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 拒绝匹配
    @PostMapping("/{id}/reject")
    public ApiResponse<MatchResponse> rejectMatch(@PathVariable Long id, HttpSession session) {
        try {
            // 检查用户是否已登录
            User currentUser = (User) session.getAttribute("currentUser");
            Object currentAdmin = session.getAttribute("admin");
            
            // 根据配置决定是否使用严格认证模式
            if (currentUser == null && currentAdmin == null && strictAuthMode) {
                return ApiResponse.error("请先登录");
            }
            
            Match match = matchService.rejectMatch(id, currentUser != null ? currentUser.getId() : null);
            MatchResponse response = convertToResponse(match);
            return ApiResponse.success(response);
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 删除匹配记录
    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteMatch(@PathVariable Long id, HttpSession session) {
        try {
            // 检查用户是否已登录
            User currentUser = (User) session.getAttribute("currentUser");
            Object currentAdmin = session.getAttribute("admin");
            
            // 根据配置决定是否使用严格认证模式
            if (currentUser == null && currentAdmin == null && strictAuthMode) {
                return ApiResponse.error("请先登录");
            }
            
            boolean isAdmin = currentAdmin != null;
            matchService.deleteMatch(id, currentUser != null ? currentUser.getId() : null, isAdmin);
            return ApiResponse.success("删除成功");
        } catch (CustomException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 转换Match实体为响应DTO
    private MatchResponse convertToResponse(Match match) {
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
        
        // 设置关联对象的ID
        if (match.getLostRecord() != null) {
            response.setLostRecordId(match.getLostRecord().getId());
        }
        if (match.getFoundItem() != null) {
            response.setFoundItemId(match.getFoundItem().getId());
        }
        if (match.getMatchedByUser() != null) {
            response.setMatchedByUserId(match.getMatchedByUser().getId());
        }
        
        return response;
    }
}