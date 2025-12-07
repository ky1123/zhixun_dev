// Repository/ItemRepository.java
package com.zhixun.demo.Repository;

import com.zhixun.demo.Entity.Item;
import com.zhixun.demo.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {
    // 根据状态查找物品
    List<Item> findByStatus(String status);
    
    // 根据拾获者用户查找物品
    List<Item> findByFinderUser(User finderUser);
    
    // 根据拾获者用户查找物品，按创建时间倒序
    List<Item> findByFinderUserOrderByCreatedAtDesc(User finderUser);
    
    // 查找最近创建的物品
    List<Item> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime after);
    
    // 搜索物品（根据物品名称或描述）
    @Query("SELECT i FROM Item i WHERE " +
           "LOWER(i.itemName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(i.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Item> searchByKeyword(@Param("keyword") String keyword);
}