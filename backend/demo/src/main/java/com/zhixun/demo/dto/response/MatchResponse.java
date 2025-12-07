package com.zhixun.demo.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class MatchResponse {
    private Long id;
    private BigDecimal matchScore;
    private String matchReason;
    private String status;
    private Boolean ownerConfirmed;    // 失主是否已确认
    private Boolean finderConfirmed;   // 拾获者是否已确认
    private LocalDateTime confirmedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String userRole;          // 当前用户在此匹配中的角色(OWNER/FINDER)
    
    // 丢失记录信息
    private Long lostRecordId;
    private String lostItemName;
    private String lostLocation;
    private LocalDateTime lostTime;
    private String lostRecordImageUrl;
    private Long ownerUserId;
    private String ownerUserName;
    
    // 拾获物品信息
    private Long foundItemId;
    private String foundItemName;
    private String foundLocation;
    private LocalDateTime foundTime;
    private String foundItemImageUrl;
    private Long finderUserId;
    private String finderUserName;
    
    // 匹配操作者信息
    private Long matchedByUserId;
    private String matchedByUserName;

    // 联系方式(仅在匹配确认后可见)
    private String ownerPhoneNumber;      // 失主手机号
    private String ownerOtherContact;     // 失主其他联系方式
    private String finderPhoneNumber;     // 拾获者手机号
    private String finderOtherContact;    // 拾获者其他联系方式
    private String lostRecordContactPhone; // 丢失记录中的联系电话

    // === Getter 和 Setter 方法 ===
    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(BigDecimal matchScore) {
        this.matchScore = matchScore;
    }

    public String getMatchReason() {
        return matchReason;
    }

    public void setMatchReason(String matchReason) {
        this.matchReason = matchReason;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Boolean getOwnerConfirmed() {
        return ownerConfirmed;
    }

    public void setOwnerConfirmed(Boolean ownerConfirmed) {
        this.ownerConfirmed = ownerConfirmed;
    }

    public Boolean getFinderConfirmed() {
        return finderConfirmed;
    }

    public void setFinderConfirmed(Boolean finderConfirmed) {
        this.finderConfirmed = finderConfirmed;
    }

    public LocalDateTime getConfirmedAt() {
        return confirmedAt;
    }

    public void setConfirmedAt(LocalDateTime confirmedAt) {
        this.confirmedAt = confirmedAt;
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

    public String getUserRole() {
        return userRole;
    }

    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }

    public Long getLostRecordId() {
        return lostRecordId;
    }

    public void setLostRecordId(Long lostRecordId) {
        this.lostRecordId = lostRecordId;
    }

    public String getLostItemName() {
        return lostItemName;
    }

    public void setLostItemName(String lostItemName) {
        this.lostItemName = lostItemName;
    }

    public String getLostLocation() {
        return lostLocation;
    }

    public void setLostLocation(String lostLocation) {
        this.lostLocation = lostLocation;
    }

    public LocalDateTime getLostTime() {
        return lostTime;
    }

    public void setLostTime(LocalDateTime lostTime) {
        this.lostTime = lostTime;
    }

    public String getLostRecordImageUrl() {
        return lostRecordImageUrl;
    }

    public void setLostRecordImageUrl(String lostRecordImageUrl) {
        this.lostRecordImageUrl = lostRecordImageUrl;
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

    public Long getFoundItemId() {
        return foundItemId;
    }

    public void setFoundItemId(Long foundItemId) {
        this.foundItemId = foundItemId;
    }

    public String getFoundItemName() {
        return foundItemName;
    }

    public void setFoundItemName(String foundItemName) {
        this.foundItemName = foundItemName;
    }

    public String getFoundLocation() {
        return foundLocation;
    }

    public void setFoundLocation(String foundLocation) {
        this.foundLocation = foundLocation;
    }

    public LocalDateTime getFoundTime() {
        return foundTime;
    }

    public void setFoundTime(LocalDateTime foundTime) {
        this.foundTime = foundTime;
    }

    public String getFoundItemImageUrl() {
        return foundItemImageUrl;
    }

    public void setFoundItemImageUrl(String foundItemImageUrl) {
        this.foundItemImageUrl = foundItemImageUrl;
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

    public Long getMatchedByUserId() {
        return matchedByUserId;
    }

    public void setMatchedByUserId(Long matchedByUserId) {
        this.matchedByUserId = matchedByUserId;
    }

    public String getMatchedByUserName() {
        return matchedByUserName;
    }

    public void setMatchedByUserName(String matchedByUserName) {
        this.matchedByUserName = matchedByUserName;
    }

    public String getOwnerPhoneNumber() {
        return ownerPhoneNumber;
    }

    public void setOwnerPhoneNumber(String ownerPhoneNumber) {
        this.ownerPhoneNumber = ownerPhoneNumber;
    }

    public String getOwnerOtherContact() {
        return ownerOtherContact;
    }

    public void setOwnerOtherContact(String ownerOtherContact) {
        this.ownerOtherContact = ownerOtherContact;
    }

    public String getFinderPhoneNumber() {
        return finderPhoneNumber;
    }

    public void setFinderPhoneNumber(String finderPhoneNumber) {
        this.finderPhoneNumber = finderPhoneNumber;
    }

    public String getFinderOtherContact() {
        return finderOtherContact;
    }

    public void setFinderOtherContact(String finderOtherContact) {
        this.finderOtherContact = finderOtherContact;
    }

    public String getLostRecordContactPhone() {
        return lostRecordContactPhone;
    }

    public void setLostRecordContactPhone(String lostRecordContactPhone) {
        this.lostRecordContactPhone = lostRecordContactPhone;
    }
}