package com.zhixun.demo.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class CreateItemRequest {

    @NotBlank(message = "物品名称不能为空")
    @Size(max = 200, message = "物品名称长度不能超过200个字符")
    private String itemName;

    @Size(max = 1000, message = "描述长度不能超过1000个字符")
    private String description;

    @Size(max = 100, message = "分类长度不能超过100个字符")
    private String category;

    // 拾获地点 - 学部
    @NotBlank(message = "拾获地点学部不能为空")
    @Size(max = 100, message = "拾获地点学部长度不能超过100个字符")
    private String foundCampusArea;

    // 拾获地点 - 具体地点
    @NotBlank(message = "拾获具体地点不能为空")
    @Size(max = 100, message = "拾获具体地点长度不能超过100个字符")
    private String foundSpecificLocation;

    @NotNull(message = "拾获时间不能为空")
    private LocalDateTime foundTime;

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

    // 为了向后兼容，保留原来的 setFoundLocation 方法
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
    
    public Long getOwnerId() {
        return ownerId;
    }
    
    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}