package com.zhixun.demo.Service.impl;

import com.zhixun.demo.Entity.LostRecord;
import com.zhixun.demo.Entity.User;
import com.zhixun.demo.Repository.LostRecordRepository;
import com.zhixun.demo.Repository.UserRepository;
import com.zhixun.demo.Service.LostRecordService;
import com.zhixun.demo.Service.MatchService;
import com.zhixun.demo.dto.request.CreateLostRecordRequest;
import com.zhixun.demo.exception.CustomException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LostRecordServiceImpl implements LostRecordService {

    @Autowired
    private LostRecordRepository lostRecordRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private MatchService matchService;

    @Override
    public LostRecord createLostRecord(CreateLostRecordRequest request, Long ownerUserId) {
        // 检查用户ID是否为空
        if (ownerUserId == null) {
            throw new CustomException("用户ID不能为空");
        }
        
        User ownerUser = userRepository.findById(ownerUserId)
                .orElseThrow(() -> new CustomException("失主用户不存在"));

        LostRecord lostRecord = new LostRecord();
        lostRecord.setItemName(request.getItemName());
        lostRecord.setDescription(request.getDescription());
        lostRecord.setLostCampusArea(request.getLostCampusArea());
        lostRecord.setLostSpecificLocation(request.getLostSpecificLocation());
        lostRecord.setCategory(request.getCategory());
        lostRecord.setImageUrl(request.getImageUrl());
        // 从用户实体中获取手机号，而不是从前端传入
        lostRecord.setContactPhone(ownerUser.getPhoneNumber());
        lostRecord.setStatus("LOST"); // 默认状态为LOST
        lostRecord.setOwnerUser(ownerUser);
        lostRecord.setLostTime(request.getLostTime());
        lostRecord.setCreatedAt(LocalDateTime.now());
        lostRecord.setUpdatedAt(LocalDateTime.now());

        LostRecord savedRecord = lostRecordRepository.save(lostRecord);
        
        // 为新创建的丢失记录触发自动匹配
        try {
            matchService.autoMatchForNewLostRecord(savedRecord.getId());
        } catch (Exception e) {
            // 记录日志但不中断主流程
            System.err.println("为新丢失记录触发自动匹配失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        return savedRecord;
    }

    @Override
    public LostRecord getLostRecordById(Long id) {
        return lostRecordRepository.findById(id)
                .orElseThrow(() -> new CustomException("丢失记录不存在"));
    }

    @Override
    public List<LostRecord> getRecentLostRecords() {
        // 获取最近30天内的丢失记录,按创建时间倒序
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        return lostRecordRepository.findByCreatedAtAfterOrderByCreatedAtDesc(thirtyDaysAgo);
    }

    @Override
    public List<LostRecord> searchLostRecords(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return lostRecordRepository.findAll();
        }
        return lostRecordRepository.searchByKeyword(keyword.trim());
    }

    @Override
    public List<LostRecord> getLostRecordsByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException("用户不存在"));
        return lostRecordRepository.findByOwnerUserOrderByCreatedAtDesc(user);
    }

    @Override
    public LostRecord updateLostRecordStatus(Long recordId, String status) {
        LostRecord lostRecord = getLostRecordById(recordId);
        
        // 验证状态值
        if (!isValidStatus(status)) {
            throw new CustomException("无效的记录状态");
        }
        
        String oldStatus = lostRecord.getStatus();
        lostRecord.setStatus(status);
        lostRecord.setUpdatedAt(LocalDateTime.now());
        LostRecord updatedRecord = lostRecordRepository.save(lostRecord);

        // 如果状态从非LOST变为LOST,触发自动匹配
        if (!"LOST".equals(oldStatus) && "LOST".equals(status)) {
            // 这里可以调用匹配服务来为新变为LOST状态的记录查找匹配的拾获物品
            // matchService.autoMatchForNewLostRecord(recordId);
        }

        return updatedRecord;
    }

    @Override
    public void deleteLostRecord(Long recordId) {
        LostRecord lostRecord = getLostRecordById(recordId);
        lostRecordRepository.delete(lostRecord);
    }
    
    @Override
    public long getLostRecordCount() {
        return lostRecordRepository.count();
    }
    
    @Override
    public List<LostRecord> getAllLostRecords() {
        return lostRecordRepository.findAll();
    }

    @Override
    public LostRecord updateLostRecord(LostRecord lostRecord) {
        lostRecord.setUpdatedAt(LocalDateTime.now());
        return lostRecordRepository.save(lostRecord);
    }

    private boolean isValidStatus(String status) {
        return "LOST".equals(status) || "CLAIMED".equals(status) || "RETURNED".equals(status);
    }
}