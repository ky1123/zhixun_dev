package com.zhixun.demo.Service.impl;

import com.zhixun.demo.Entity.Item;
import com.zhixun.demo.Entity.Match;
import com.zhixun.demo.Entity.User;
import com.zhixun.demo.Repository.ItemRepository;
import com.zhixun.demo.Repository.MatchRepository;
import com.zhixun.demo.Repository.UserRepository;
import com.zhixun.demo.Service.ItemService;
import com.zhixun.demo.Service.MatchService;
import com.zhixun.demo.dto.request.CreateItemRequest;
import com.zhixun.demo.exception.CustomException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ItemServiceImpl implements ItemService {

    @Autowired
    private ItemRepository itemRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private MatchService matchService;
    
    @Autowired
    private MatchRepository matchRepository;

    @Override
    public Item createItem(CreateItemRequest request, Long finderUserId) {
        User finderUser = userRepository.findById(finderUserId)
                .orElseThrow(() -> new CustomException("拾获用户不存在"));

        Item item = new Item();
        item.setItemName(request.getItemName());
        item.setDescription(request.getDescription());
        item.setCategory(request.getCategory());
        item.setFoundCampusArea(request.getFoundCampusArea());
        item.setFoundSpecificLocation(request.getFoundSpecificLocation());
        item.setFoundTime(request.getFoundTime());
        item.setImageUrl(request.getImageUrl());
        item.setStatus("FOUND"); // 默认状态为FOUND
        item.setFinderUser(finderUser);
        item.setCreatedAt(LocalDateTime.now());
        item.setUpdatedAt(LocalDateTime.now());
        
        // 添加日志记录，便于调试
        System.out.println("创建物品 - 接收到的图片URL: " + request.getImageUrl());
        System.out.println("创建物品 - 接收的完整请求数据: " + request.toString());

        Item savedItem = itemRepository.save(item);
        
        // 添加日志记录，确认保存后的图片URL
        System.out.println("创建物品 - 保存后的图片URL: " + savedItem.getImageUrl());
        
        // 为新创建的物品触发自动匹配
        try {
            matchService.autoMatchForNewItem(savedItem.getId());
        } catch (Exception e) {
            // 记录日志但不中断主流程
            System.err.println("为新物品触发自动匹配失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        return savedItem;
    }

    @Override
    public Item getItemById(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new CustomException("物品记录不存在"));
    }

    @Override
    public List<Item> getRecentItems() {
        // 获取最近30天内的拾获物品,按创建时间倒序
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        return itemRepository.findByCreatedAtAfterOrderByCreatedAtDesc(thirtyDaysAgo);
    }

    @Override
    public List<Item> searchItems(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return itemRepository.findAll();
        }
        return itemRepository.searchByKeyword(keyword.trim());
    }

    @Override
    public List<Item> getItemsByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException("用户不存在"));
        return itemRepository.findByFinderUserOrderByCreatedAtDesc(user);
    }

    @Override
    public Item updateItemStatus(Long itemId, String status) {
        Item item = getItemById(itemId);
        
        // 验证状态值
        if (!isValidStatus(status)) {
            throw new CustomException("无效的物品状态");
        }
        
        String oldStatus = item.getStatus();
        item.setStatus(status);
        item.setUpdatedAt(LocalDateTime.now());
        Item updatedItem = itemRepository.save(item);

        // 如果状态从非FOUND变为FOUND,触发自动匹配
        if (!"FOUND".equals(oldStatus) && "FOUND".equals(status)) {
            // 这里可以调用匹配服务来为新变为FOUND状态的物品查找匹配的丢失记录
            // matchService.autoMatchForNewItem(itemId);
        }

        return updatedItem;
    }

    @Override
    public void deleteItem(Long itemId) {
        Item item = getItemById(itemId);
        
        // 先删除与该物品相关的所有匹配记录
        List<Match> matches = matchRepository.findByFoundItem(item);
        matchRepository.deleteAll(matches);
        
        // 再删除物品本身
        itemRepository.delete(item);
    }
    
    @Override
    public long getItemCount() {
        return itemRepository.count();
    }
    
    @Override
    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }

    @Override
    public Item updateItem(Item item) {
        item.setUpdatedAt(LocalDateTime.now());
        return itemRepository.save(item);
    }

    private boolean isValidStatus(String status) {
        return "FOUND".equals(status) || "CLAIMED".equals(status) || "RETURNED".equals(status);
    }
}