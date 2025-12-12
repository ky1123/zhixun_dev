package com.zhixun.demo.Repository;

import com.zhixun.demo.Entity.Match;
import com.zhixun.demo.Entity.LostRecord;
import com.zhixun.demo.Entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MatchRepository extends JpaRepository<Match, Long> {
    // 根据丢失记录和拾获物品查找匹配
    Match findByLostRecordIdAndFoundItemId(Long lostRecordId, Long foundItemId);
    
    // 根据丢失记录实体和拾获物品实体查找匹配
    Match findByLostRecordAndFoundItem(LostRecord lostRecord, Item foundItem);
    
    // 根据拾获物品查找所有匹配记录
    List<Match> findByFoundItem(Item foundItem);
    
    // 查找用户相关的匹配记录（作为失主或拾获者）
    @Query("SELECT m FROM Match m WHERE m.lostRecord.ownerUser.id = :userId OR m.foundItem.finderUser.id = :userId")
    List<Match> findUserRelatedMatches(@Param("userId") Long userId);
    
    // 根据状态查找匹配记录
    List<Match> findByStatus(String status);
    
    // 统计指定状态的匹配数量
    long countByStatus(String status);
}