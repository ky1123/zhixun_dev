// Repository/LostRecordRepository.java
package com.zhixun.demo.Repository;

import com.zhixun.demo.Entity.LostRecord;
import com.zhixun.demo.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface LostRecordRepository extends JpaRepository<LostRecord, Long> {
    // 根据状态查找丢失记录
    List<LostRecord> findByStatus(String status);
    
    // 根据失主用户查找丢失记录
    List<LostRecord> findByOwnerUser(User ownerUser);
    
    // 根据失主用户查找丢失记录，按创建时间倒序
    List<LostRecord> findByOwnerUserOrderByCreatedAtDesc(User ownerUser);
    
    // 查找最近创建的丢失记录
    List<LostRecord> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime after);
    
    // 搜索丢失记录（根据物品名称或描述）
    @Query("SELECT lr FROM LostRecord lr WHERE " +
           "LOWER(lr.itemName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(lr.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<LostRecord> searchByKeyword(@Param("keyword") String keyword);
}