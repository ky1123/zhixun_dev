package com.zhixun.demo.Entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "items") // 指定数据库表名
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 物品名称
    @Column(name = "item_name", nullable = false, length = 200)
    private String itemName;

    // 物品描述
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    // 物品分类
    @Column(name = "category", length = 100)
    private String category;

    // 拾获地点 - 学部
    @Column(name = "found_campus_area", length = 100)
    private String foundCampusArea;

    // 拾获地点 - 具体地点
    @Column(name = "found_specific_location", length = 100)
    private String foundSpecificLocation;

    // 拾获时间
    @Column(name = "found_time")
    private LocalDateTime foundTime;

    // 图片URL
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    // 物品状态
    @Column(name = "status", length = 20)
    private String status = "FOUND"; // 默认值：FOUND

    // 创建时间
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // 更新时间
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // === 关联关系 ===

    // 拾获者用户（多对一关系）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "finder_user_id")
    private User finderUser;

    // === 构造方法 ===

    // 默认构造方法 (JPA要求)
    public Item() {
    }

    // === Getter 和 Setter 方法 ===
    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getFoundCampusArea() {
        return foundCampusArea;
    }

    public void setFoundCampusArea(String foundCampusArea) {
        this.foundCampusArea = foundCampusArea;
    }

    public String getFoundSpecificLocation() {
        return foundSpecificLocation;
    }

    public void setFoundSpecificLocation(String foundSpecificLocation) {
        this.foundSpecificLocation = foundSpecificLocation;
    }

    // 为了向后兼容，保留原来的 getFoundLocation 方法
    @Transient
    public String getFoundLocation() {
        if (foundCampusArea != null && foundSpecificLocation != null) {
            return foundCampusArea + "-" + foundSpecificLocation;
        } else if (foundCampusArea != null) {
            return foundCampusArea;
        } else if (foundSpecificLocation != null) {
            return foundSpecificLocation;
        }
        return null;
    }

    // 为了向后兼容，保留原来的 setFoundLocation 方法
    @Transient
    public void setFoundLocation(String foundLocation) {
        if (foundLocation != null && foundLocation.contains("-")) {
            String[] parts = foundLocation.split("-", 2);
            this.foundCampusArea = parts[0];
            this.foundSpecificLocation = parts[1];
        } else {
            this.foundCampusArea = null;
            this.foundSpecificLocation = foundLocation;
        }
    }

    public LocalDateTime getFoundTime() {
        return foundTime;
    }

    public void setFoundTime(LocalDateTime foundTime) {
        this.foundTime = foundTime;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public User getFinderUser() {
        return finderUser;
    }

    public void setFinderUser(User finderUser) {
        this.finderUser = finderUser;
    }

    // === 其他方法 ===

    @Override
    public String toString() {
        return "Item{" +
                "id=" + id +
                ", itemName='" + itemName + '\'' +
                ", category='" + category + '\'' +
                ", foundCampusArea='" + foundCampusArea + '\'' +
                ", foundSpecificLocation='" + foundSpecificLocation + '\'' +
                ", foundTime=" + foundTime +
                ", status='" + status + '\'' +
                ", finderUserId=" + (finderUser != null ? finderUser.getId() : "null") +
                ", createdAt=" + createdAt +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Item item = (Item) o;
        return Objects.equals(id, item.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

}