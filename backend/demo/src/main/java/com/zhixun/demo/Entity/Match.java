package com.zhixun.demo.Entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "matches", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "lost_record_id", "found_item_id" })
}) // 复合唯一约束
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 匹配分数
    @Column(name = "match_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal matchScore;

    // 匹配理由
    @Column(name = "match_reason", length = 1000)
    private String matchReason;

    // 匹配状态
    @Column(name = "status", length = 50)
    private String status = "PENDING"; // 默认值：PENDING

    // 失主确认状态
    @Column(name = "owner_confirmed")
    private Boolean ownerConfirmed = false;

    // 拾获者确认状态
    @Column(name = "finder_confirmed")
    private Boolean finderConfirmed = false;

    // 确认时间
    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    // 创建时间
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // 更新时间
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // === 关联关系 ===

    // 丢失记录（多对一关系）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lost_record_id", nullable = false)
    private LostRecord lostRecord;

    // 找到的物品（多对一关系）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "found_item_id", nullable = false)
    private Item foundItem;

    // 匹配操作者（多对一关系，可为空 - 系统自动匹配）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matched_by_user_id")
    private User matchedByUser;

    // === 构造方法 ===

    // 默认构造方法 (JPA要求)
    public Match() {
    }

    // 基本构造方法（系统自动匹配）
    public Match(LostRecord lostRecord, Item foundItem, BigDecimal matchScore, String matchReason) {
        this.lostRecord = lostRecord;
        this.foundItem = foundItem;
        this.matchScore = matchScore;
        this.matchReason = matchReason;

        // matchedByUser 为 null 表示系统自动匹配
    }

    // 完整构造方法（人工匹配）
    public Match(LostRecord lostRecord, Item foundItem, BigDecimal matchScore,
            String matchReason, User matchedByUser) {
        this.lostRecord = lostRecord;
        this.foundItem = foundItem;
        this.matchScore = matchScore;
        this.matchReason = matchReason;

        this.matchedByUser = matchedByUser;
    }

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

    public LostRecord getLostRecord() {
        return lostRecord;
    }

    public void setLostRecord(LostRecord lostRecord) {
        this.lostRecord = lostRecord;
    }

    public Item getFoundItem() {
        return foundItem;
    }

    public void setFoundItem(Item foundItem) {
        this.foundItem = foundItem;
    }

    public User getMatchedByUser() {
        return matchedByUser;
    }

    public void setMatchedByUser(User matchedByUser) {
        this.matchedByUser = matchedByUser;
    }

    // === 其他方法 ===

    @Override
    public String toString() {
        return "Match{" +
                "id=" + id +
                ", matchScore=" + matchScore +
                ", status='" + status + '\'' +
                ", lostRecordId=" + (lostRecord != null ? lostRecord.getId() : "null") +
                ", foundItemId=" + (foundItem != null ? foundItem.getId() : "null") +
                ", matchedByUserId=" + (matchedByUser != null ? matchedByUser.getId() : "null") +
                ", confirmedAt=" + confirmedAt +
                ", createdAt=" + createdAt +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Match match = (Match) o;
        return Objects.equals(id, match.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // === 业务方法 ===

    /**
     * 检查匹配是否已被确认
     */
    public boolean isConfirmed() {
        return "CONFIRMED".equals(status);
    }

    /**
     * 检查失主是否已确认
     */
    public boolean isOwnerConfirmed() {
        return ownerConfirmed != null && ownerConfirmed;
    }

    /**
     * 检查拾获者是否已确认
     */
    public boolean isFinderConfirmed() {
        return finderConfirmed != null && finderConfirmed;
    }

    /**
     * 检查是否双方都已确认
     */
    public boolean isBothConfirmed() {
        return isOwnerConfirmed() && isFinderConfirmed();
    }

    /**
     * 失主确认匹配
     */
    public void confirmByOwner() {
        this.ownerConfirmed = true;
        checkAndConfirm();
    }

    /**
     * 拾获者确认匹配
     */
    public void confirmByFinder() {
        this.finderConfirmed = true;
        checkAndConfirm();
    }

    /**
     * 设置匹配操作者用户ID
     */
    public void setMatchedByUserId(Long matchedByUserId) {
        if (matchedByUserId != null) {
            User user = new User();
            user.setId(matchedByUserId);
            this.matchedByUser = user;
        } else {
            this.matchedByUser = null;
        }
    }

    /**
     * 检查并确认：如果双方都确认，则更新状态
     */
    private void checkAndConfirm() {
        if (isBothConfirmed() && !isConfirmed()) {
            this.status = "CONFIRMED";
            this.confirmedAt = LocalDateTime.now();
        }
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 拒绝匹配
     */
    public void reject() {
        this.status = "REJECTED";
        this.updatedAt = LocalDateTime.now();
    }


}