package com.zhixun.demo.Service;

import com.zhixun.demo.Entity.Match;

import java.util.List;

public interface MatchService {

    /**
     * 为指定的丢失记录查找匹配的拾获物品
     */
    List<Match> findMatchesForLostRecord(Long lostRecordId);

    /**
     * 为指定的拾获物品查找匹配的丢失记录
     */
    List<Match> findMatchesForItem(Long itemId);

    /**
     * 获取匹配详情
     */
    Match getMatchById(Long matchId);

    /**
     * 确认匹配
     */
    Match confirmMatch(Long matchId, Long userId);

    /**
     * 拒绝匹配
     */
    Match rejectMatch(Long matchId, Long userId);

    /**
     * 创建手动匹配
     */
    Match createManualMatch(Long lostRecordId, Long itemId, Long userId);

    /**
     * 获取用户的所有匹配（作为失主或拾获者）
     */
    List<Match> getUserMatches(Long userId);

    /**
     * 获取所有匹配记录（管理员使用）
     */
    List<Match> getAllMatches();

    /**
     * 获取指定状态的匹配记录（管理员使用）
     */
    List<Match> getMatchesByStatus(String status);

    /**
     * 系统自动匹配 - 为所有LOST状态的记录查找匹配
     */
    void performAutoMatching();

    /**
     * 为新创建的物品自动查找匹配的丢失记录
     */
    void autoMatchForNewItem(Long itemId);

    /**
     * 为新创建的丢失记录自动查找匹配的物品
     */
    void autoMatchForNewLostRecord(Long lostRecordId);

    /**
     * 删除匹配记录
     */
    void deleteMatch(Long matchId, Long userId, boolean isAdmin);
    
    /**
     * 获取匹配统计
     */
    long getMatchCount();
}