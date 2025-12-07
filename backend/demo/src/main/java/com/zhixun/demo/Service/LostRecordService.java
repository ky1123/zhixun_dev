package com.zhixun.demo.Service;

import com.zhixun.demo.Entity.LostRecord;
import com.zhixun.demo.dto.request.CreateLostRecordRequest;

import java.util.List;

public interface LostRecordService {

    LostRecord createLostRecord(CreateLostRecordRequest request, Long ownerUserId);

    LostRecord getLostRecordById(Long id);

    List<LostRecord> getRecentLostRecords();

    List<LostRecord> searchLostRecords(String keyword);

    List<LostRecord> getLostRecordsByUser(Long userId);

    LostRecord updateLostRecordStatus(Long recordId, String status);

    void deleteLostRecord(Long recordId);
    
    // 添加丢失记录统计方法
    long getLostRecordCount();
    
    // 管理员功能：获取所有丢失记录
    List<LostRecord> getAllLostRecords();
    
    // 管理员功能：更新丢失记录
    LostRecord updateLostRecord(LostRecord lostRecord);
}