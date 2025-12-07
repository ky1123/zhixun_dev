package com.zhixun.demo.dto.response;

import java.time.LocalDateTime;

public class LostRecordResponse {
    private Long id;
    private String itemName;
    private String description;
    private String category;
    private String lostCampusArea;
    private String lostSpecificLocation;
    private LocalDateTime lostTime;
    private String imageUrl;
    private String contactPhone;
    private String status;
    private Long ownerUserId;
    private String ownerUserName;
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

    public String getLostCampusArea() {
        return lostCampusArea;
    }

    public void setLostCampusArea(String lostCampusArea) {
        this.lostCampusArea = lostCampusArea;
    }

    public String getLostSpecificLocation() {
        return lostSpecificLocation;
    }

    public void setLostSpecificLocation(String lostSpecificLocation) {
        this.lostSpecificLocation = lostSpecificLocation;
    }

    // 为了向后兼容，保留原来的 getLostLocation 方法
    public String getLostLocation() {
        if (lostCampusArea != null && lostSpecificLocation != null) {
            return lostCampusArea + "-" + lostSpecificLocation;
        } else if (lostCampusArea != null) {
            return lostCampusArea;
        } else if (lostSpecificLocation != null) {
            return lostSpecificLocation;
        }
        return null;
    }

    public LocalDateTime getLostTime() {
        return lostTime;
    }

    public void setLostTime(LocalDateTime lostTime) {
        this.lostTime = lostTime;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getOwnerUserId() {
        return ownerUserId;
    }

    public void setOwnerUserId(Long ownerUserId) {
        this.ownerUserId = ownerUserId;
    }

    public String getOwnerUserName() {
        return ownerUserName;
    }

    public void setOwnerUserName(String ownerUserName) {
        this.ownerUserName = ownerUserName;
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