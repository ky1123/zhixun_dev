package com.zhixun.demo.dto.response;

import java.time.LocalDateTime;

public class ItemResponse {
    private Long id;
    private String itemName;
    private String description;
    private String category;
    private String foundCampusArea;
    private String foundSpecificLocation;
    private LocalDateTime foundTime;
    private String imageUrl;
    private String status;
    private Long finderUserId;
    private String finderUserName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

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

    public Long getFinderUserId() {
        return finderUserId;
    }

    public void setFinderUserId(Long finderUserId) {
        this.finderUserId = finderUserId;
    }

    public String getFinderUserName() {
        return finderUserName;
    }

    public void setFinderUserName(String finderUserName) {
        this.finderUserName = finderUserName;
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
}