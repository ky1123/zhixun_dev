package com.zhixun.demo.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class CreateLostRecordRequest {

    // 物品名称
    @NotBlank(message = "物品名称不能为空")
    @Size(max = 200, message = "物品名称长度不能超过200个字符")
    private String itemName;

    // 物品描述
    @Size(max = 1000, message = "物品描述长度不能超过1000个字符")
    private String description;

    // 物品分类
    @Size(max = 100, message = "物品分类长度不能超过100个字符")
    private String category;

    // 丢失地点 - 学部
    @NotBlank(message = "丢失地点学部不能为空")
    @Size(max = 100, message = "丢失地点学部长度不能超过100个字符")
    private String lostCampusArea;

    // 丢失地点 - 具体地点
    @NotBlank(message = "丢失具体地点不能为空")
    @Size(max = 100, message = "丢失具体地点长度不能超过100个字符")
    private String lostSpecificLocation;

    // 丢失时间
    @NotNull(message = "丢失时间不能为空")
    private LocalDateTime lostTime;

    // 图片URL
    @Size(max = 500, message = "图片URL长度不能超过500个字符")
    private String imageUrl;
    
    // 管理员功能：指定发布者ID
    private Long ownerId;

    // === Getter 和 Setter 方法 ===
    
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

    // 为了向后兼容，保留原来的 setLostLocation 方法
    public void setLostLocation(String lostLocation) {
        if (lostLocation != null && lostLocation.contains("-")) {
            String[] parts = lostLocation.split("-", 2);
            this.lostCampusArea = parts[0];
            this.lostSpecificLocation = parts[1];
        } else {
            this.lostCampusArea = null;
            this.lostSpecificLocation = lostLocation;
        }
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
    
    public Long getOwnerId() {
        return ownerId;
    }
    
    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}