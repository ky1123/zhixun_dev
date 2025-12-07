package com.zhixun.demo.Service.impl;

import com.zhixun.demo.Entity.Item;
import com.zhixun.demo.Entity.LostRecord;
import com.zhixun.demo.Entity.Match;
import com.zhixun.demo.Entity.User;
import com.zhixun.demo.Repository.ItemRepository;
import com.zhixun.demo.Repository.LostRecordRepository;
import com.zhixun.demo.Repository.MatchRepository;
import com.zhixun.demo.Repository.UserRepository;
import com.zhixun.demo.Service.MatchService;
import com.zhixun.demo.exception.CustomException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class MatchServiceImpl implements MatchService {

    // 匹配阈值，只有匹配度大于等于此值的记录才会被创建为匹配
    private static final double MATCH_THRESHOLD = 0.3;

    @Autowired
    private MatchRepository matchRepository;

    @Autowired
    private LostRecordRepository lostRecordRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<Match> findMatchesForLostRecord(Long lostRecordId) {
        LostRecord lostRecord = lostRecordRepository.findById(lostRecordId)
                .orElseThrow(() -> new CustomException("丢失记录不存在"));

        // 获取所有状态为FOUND的拾获物品
        List<Item> foundItems = itemRepository.findByStatus("FOUND");

        List<Match> matches = new ArrayList<>();
        for (Item item : foundItems) {
            double score = calculateMatchScore(lostRecord, item);
            if (score >= MATCH_THRESHOLD) {
                // 检查是否已存在匹配记录
                Match existingMatch = matchRepository.findByLostRecordAndFoundItem(lostRecord, item);
                Match match;
                if (existingMatch != null) {
                    // 更新现有匹配
                    match = existingMatch;
                    match.setMatchScore(BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP));
                } else {
                    // 创建新匹配
                    match = new Match();
                    match.setLostRecord(lostRecord);
                    match.setFoundItem(item);
                    match.setMatchScore(BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP));
                    match.setMatchReason(generateMatchReason(lostRecord, item));
                    match.setStatus("PENDING");
                }
                matches.add(match);
            }
        }

        // 保存所有匹配记录
        return matchRepository.saveAll(matches);
    }

    @Override
    public List<Match> findMatchesForItem(Long itemId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new CustomException("拾获物品不存在"));

        // 获取所有状态为LOST的丢失记录
        List<LostRecord> lostRecords = lostRecordRepository.findByStatus("LOST");

        List<Match> matches = new ArrayList<>();
        for (LostRecord lostRecord : lostRecords) {
            double score = calculateMatchScore(lostRecord, item);
            if (score >= MATCH_THRESHOLD) {
                // 检查是否已存在匹配记录
                Match existingMatch = matchRepository.findByLostRecordAndFoundItem(lostRecord, item);
                if (existingMatch == null) {
                    // 创建新匹配
                    Match match = new Match();
                    match.setLostRecord(lostRecord);
                    match.setFoundItem(item);
                    match.setMatchScore(BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP));
                    match.setMatchReason(generateMatchReason(lostRecord, item));
                    match.setStatus("PENDING");
                    match.setCreatedAt(java.time.LocalDateTime.now());
                    match.setUpdatedAt(java.time.LocalDateTime.now());
                    matches.add(match);
                }
            }
        }

        // 保存所有匹配记录
        return matchRepository.saveAll(matches);
    }

    @Override
    public Match getMatchById(Long matchId) {
        return matchRepository.findById(matchId)
                .orElseThrow(() -> new CustomException("匹配记录不存在"));
    }

    @Override
    public Match confirmMatch(Long matchId, Long userId) {
        Match match = getMatchById(matchId);
        
        // 验证用户是否有权确认此匹配
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException("用户不存在"));
        
        boolean isOwner = match.getLostRecord().getOwnerUser().getId().equals(userId);
        boolean isFinder = match.getFoundItem().getFinderUser().getId().equals(userId);
        
        if (!isOwner && !isFinder) {
            throw new CustomException("无权确认此匹配");
        }
        
        // 更新匹配状态
        match.setStatus("CONFIRMED");
        match.setMatchedByUserId(userId);
        match.setConfirmedAt(java.time.LocalDateTime.now());
        match.setUpdatedAt(java.time.LocalDateTime.now());
        
        return matchRepository.save(match);
    }

    @Override
    public Match rejectMatch(Long matchId, Long userId) {
        Match match = getMatchById(matchId);
        
        // 验证用户是否有权拒绝此匹配
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException("用户不存在"));
        
        boolean isOwner = match.getLostRecord().getOwnerUser().getId().equals(userId);
        boolean isFinder = match.getFoundItem().getFinderUser().getId().equals(userId);
        
        if (!isOwner && !isFinder) {
            throw new CustomException("无权拒绝此匹配");
        }
        
        // 更新匹配状态
        match.setStatus("REJECTED");
        match.setMatchedByUserId(userId);
        match.setUpdatedAt(java.time.LocalDateTime.now());
        
        return matchRepository.save(match);
    }

    @Override
    public Match createManualMatch(Long lostRecordId, Long itemId, Long userId) {
        LostRecord lostRecord = lostRecordRepository.findById(lostRecordId)
                .orElseThrow(() -> new CustomException("丢失记录不存在"));
        
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new CustomException("拾获物品不存在"));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException("用户不存在"));
        
        // 检查是否已存在匹配
        Match existingMatch = matchRepository.findByLostRecordAndFoundItem(lostRecord, item);
        if (existingMatch != null) {
            throw new CustomException("匹配已存在");
        }
        
        // 创建匹配
        Match match = new Match();
        match.setLostRecord(lostRecord);
        match.setFoundItem(item);
        match.setMatchScore(BigDecimal.ZERO); // 手动匹配分数为0
        match.setMatchReason("手动创建的匹配");
        match.setStatus("PENDING");
        match.setMatchedByUserId(userId);
        match.setCreatedAt(java.time.LocalDateTime.now());
        match.setUpdatedAt(java.time.LocalDateTime.now());
        
        return matchRepository.save(match);
    }

    @Override
    public List<Match> getUserMatches(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException("用户不存在"));
        
        return matchRepository.findUserRelatedMatches(userId);
    }

    @Override
    public List<Match> getAllMatches() {
        return matchRepository.findAll();
    }

    @Override
    public List<Match> getMatchesByStatus(String status) {
        return matchRepository.findByStatus(status);
    }

    @Override
    public void performAutoMatching() {
        // 获取所有LOST状态的丢失记录
        List<LostRecord> lostRecords = lostRecordRepository.findByStatus("LOST");
        
        // 获取所有FOUND状态的物品
        List<Item> foundItems = itemRepository.findByStatus("FOUND");
        
        List<Match> matches = new ArrayList<>();
        
        // 为每个LOST记录查找匹配的FOUND物品
        for (LostRecord lostRecord : lostRecords) {
            for (Item item : foundItems) {
                double score = calculateMatchScore(lostRecord, item);
                if (score >= MATCH_THRESHOLD) {
                    // 检查是否已存在匹配记录
                    Match existingMatch = matchRepository.findByLostRecordAndFoundItem(lostRecord, item);
                    if (existingMatch == null) {
                        // 创建新匹配
                        Match match = new Match();
                        match.setLostRecord(lostRecord);
                        match.setFoundItem(item);
                        match.setMatchScore(BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP));
                        match.setMatchReason(generateMatchReason(lostRecord, item));
                        match.setStatus("PENDING");
                        match.setCreatedAt(java.time.LocalDateTime.now());
                        match.setUpdatedAt(java.time.LocalDateTime.now());
                        matches.add(match);
                    }
                }
            }
        }
        
        // 保存所有新匹配记录
        if (!matches.isEmpty()) {
            matchRepository.saveAll(matches);
        }
    }

    @Override
    public void autoMatchForNewItem(Long itemId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new CustomException("物品不存在"));
        
        // 只为FOUND状态的物品查找匹配
        if (!"FOUND".equals(item.getStatus())) {
            return;
        }
        
        // 获取所有LOST状态的丢失记录
        List<LostRecord> lostRecords = lostRecordRepository.findByStatus("LOST");
        
        List<Match> matches = new ArrayList<>();
        
        // 为新物品查找匹配的LOST记录
        for (LostRecord lostRecord : lostRecords) {
            double score = calculateMatchScore(lostRecord, item);
            if (score >= MATCH_THRESHOLD) {
                // 检查是否已存在匹配记录
                Match existingMatch = matchRepository.findByLostRecordAndFoundItem(lostRecord, item);
                if (existingMatch == null) {
                    // 创建新匹配
                    Match match = new Match();
                    match.setLostRecord(lostRecord);
                    match.setFoundItem(item);
                    match.setMatchScore(BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP));
                    match.setMatchReason(generateMatchReason(lostRecord, item));
                    match.setStatus("PENDING");
                    match.setCreatedAt(java.time.LocalDateTime.now());
                    match.setUpdatedAt(java.time.LocalDateTime.now());
                    matches.add(match);
                }
            }
        }
        
        // 保存所有新匹配记录
        if (!matches.isEmpty()) {
            matchRepository.saveAll(matches);
        }
    }

    @Override
    public void autoMatchForNewLostRecord(Long lostRecordId) {
        LostRecord lostRecord = lostRecordRepository.findById(lostRecordId)
                .orElseThrow(() -> new CustomException("丢失记录不存在"));
        
        // 只为LOST状态的记录查找匹配
        if (!"LOST".equals(lostRecord.getStatus())) {
            return;
        }
        
        // 获取所有FOUND状态的物品
        List<Item> foundItems = itemRepository.findByStatus("FOUND");
        
        List<Match> matches = new ArrayList<>();
        
        // 为新丢失记录查找匹配的FOUND物品
        for (Item item : foundItems) {
            double score = calculateMatchScore(lostRecord, item);
            if (score >= MATCH_THRESHOLD) {
                // 检查是否已存在匹配记录
                Match existingMatch = matchRepository.findByLostRecordAndFoundItem(lostRecord, item);
                if (existingMatch == null) {
                    // 创建新匹配
                    Match match = new Match();
                    match.setLostRecord(lostRecord);
                    match.setFoundItem(item);
                    match.setMatchScore(BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP));
                    match.setMatchReason(generateMatchReason(lostRecord, item));
                    match.setStatus("PENDING");
                    match.setCreatedAt(java.time.LocalDateTime.now());
                    match.setUpdatedAt(java.time.LocalDateTime.now());
                    matches.add(match);
                }
            }
        }
        
        // 保存所有新匹配记录
        if (!matches.isEmpty()) {
            matchRepository.saveAll(matches);
        }
    }

    @Override
    public void deleteMatch(Long matchId, Long userId, boolean isAdmin) {
        Match match = getMatchById(matchId);
        
        // 如果不是管理员，验证是否是匹配的相关方
        if (!isAdmin) {
            boolean isOwner = match.getLostRecord().getOwnerUser().getId().equals(userId);
            boolean isFinder = match.getFoundItem().getFinderUser().getId().equals(userId);
            
            if (!isOwner && !isFinder) {
                throw new CustomException("无权删除此匹配记录");
            }
        }
        
        matchRepository.delete(match);
    }
    
    @Override
    public long getMatchCount() {
        return matchRepository.count();
    }

    /**
     * 计算丢失记录和拾获物品之间的匹配度分数 (0.0 - 1.0)
     * 匹配度计算规则:
     * - 物品名称匹配 (权重 0.4)
     * - 描述匹配 (权重 0.25)
     * - 地点匹配 (权重 0.2)
     * - 时间差匹配 (权重 0.1)
     * - 分类匹配 (权重 0.05)
     */
    private double calculateMatchScore(LostRecord lostRecord, Item item) {
        double score = 0.0;
        
        // 物品名称匹配 (权重 0.4)
        if (lostRecord.getItemName() != null && item.getItemName() != null) {
            String lostName = lostRecord.getItemName().toLowerCase();
            String itemName = item.getItemName().toLowerCase();
            if (lostName.equals(itemName)) {
                score += 0.4;
            } else if (lostName.contains(itemName) || itemName.contains(lostName)) {
                score += 0.2;
            }
        }
        
        // 描述匹配 (权重 0.25)
        if (lostRecord.getDescription() != null && item.getDescription() != null) {
            String lostDesc = lostRecord.getDescription().toLowerCase();
            String itemDesc = item.getDescription().toLowerCase();
            if (lostDesc.equals(itemDesc)) {
                score += 0.25;
            } else if (lostDesc.contains(itemDesc) || itemDesc.contains(lostDesc)) {
                score += 0.15;
            }
        }
        
        // 地点匹配 (权重 0.2) - 使用分级地点匹配
        // 学部匹配 (权重 0.1)
        if (lostRecord.getLostCampusArea() != null && item.getFoundCampusArea() != null) {
            String lostCampus = lostRecord.getLostCampusArea().toLowerCase();
            String foundCampus = item.getFoundCampusArea().toLowerCase();
            if (lostCampus.equals(foundCampus)) {
                score += 0.1;
            }
        }
        
        // 具体地点匹配 (权重 0.1)
        if (lostRecord.getLostSpecificLocation() != null && item.getFoundSpecificLocation() != null) {
            String lostLocation = lostRecord.getLostSpecificLocation().toLowerCase();
            String foundLocation = item.getFoundSpecificLocation().toLowerCase();
            if (lostLocation.equals(foundLocation)) {
                score += 0.1;
            } else if (lostLocation.contains(foundLocation) || foundLocation.contains(lostLocation)) {
                score += 0.05;
            }
        }
        
        // 时间差匹配 (权重 0.1)
        if (lostRecord.getLostTime() != null && item.getFoundTime() != null) {
            long hoursDiff = Math.abs(ChronoUnit.HOURS.between(
                    lostRecord.getLostTime(), item.getFoundTime()));
            // 如果时间差在24小时内，给予满分；48小时内给予半分
            if (hoursDiff <= 24) {
                score += 0.1;
            } else if (hoursDiff <= 48) {
                score += 0.05;
            }
        }
        
        // 分类匹配 (权重 0.05)
        if (lostRecord.getCategory() != null && item.getCategory() != null) {
            if (lostRecord.getCategory().equalsIgnoreCase(item.getCategory())) {
                score += 0.05;
            }
        }
        
        return Math.min(score, 1.0); // 确保分数不超过1.0
    }

    /**
     * 生成匹配原因说明
     */
    private String generateMatchReason(LostRecord lostRecord, Item item) {
        StringBuilder reason = new StringBuilder();
        
        // 物品名称匹配
        if (lostRecord.getItemName() != null && item.getItemName() != null) {
            String lostName = lostRecord.getItemName().toLowerCase();
            String itemName = item.getItemName().toLowerCase();
            if (lostName.equals(itemName)) {
                reason.append("物品名称完全匹配;");
            } else if (lostName.contains(itemName) || itemName.contains(lostName)) {
                reason.append("物品名称部分匹配;");
            }
        }
        
        // 地点匹配 - 使用分级地点匹配
        // 学部匹配
        if (lostRecord.getLostCampusArea() != null && item.getFoundCampusArea() != null) {
            String lostCampus = lostRecord.getLostCampusArea().toLowerCase();
            String foundCampus = item.getFoundCampusArea().toLowerCase();
            if (lostCampus.equals(foundCampus)) {
                reason.append("学部匹配;");
            }
        }
        
        // 具体地点匹配
        if (lostRecord.getLostSpecificLocation() != null && item.getFoundSpecificLocation() != null) {
            String lostLocation = lostRecord.getLostSpecificLocation().toLowerCase();
            String foundLocation = item.getFoundSpecificLocation().toLowerCase();
            if (lostLocation.equals(foundLocation)) {
                reason.append("具体地点匹配;");
            } else if (lostLocation.contains(foundLocation) || foundLocation.contains(lostLocation)) {
                reason.append("具体地点部分匹配;");
            }
        }
        
        // 时间接近
        if (lostRecord.getLostTime() != null && item.getFoundTime() != null) {
            long hoursDiff = Math.abs(ChronoUnit.HOURS.between(
                    lostRecord.getLostTime(), item.getFoundTime()));
            if (hoursDiff <= 24) {
                reason.append("时间差在24小时内;");
            } else if (hoursDiff <= 48) {
                reason.append("时间差在48小时内;");
            }
        }
        
        return reason.length() > 0 ? reason.toString() : "基于系统算法匹配";
    }
}
