package com.soreyaru.backend.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "rules")
@Data
@NoArgsConstructor
public class RuleEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID ruleId;

    // FK: どのユーザーのルールかを示す
    @Column(name = "user_id", nullable = false)
    private UUID userId; 

    @Column(nullable = false)
    private String title;

    @Column(name = "trigger_condition", nullable = false, columnDefinition = "TEXT")
    private String triggerCondition; // IF: 条件文

    @Column(name = "action_task", nullable = false, columnDefinition = "TEXT")
    private String actionTask; // THEN: 行動文

    @Column(name = "points_reward", nullable = false)
    private Integer pointsReward;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    // DBで自動設定されるタイムスタンプ
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
