package com.soreyaru.backend.dto.responsedto;

import com.soreyaru.backend.entity.ActionLogEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActionLogDetailDto {

    private UUID logId;
    private UUID ruleId;
    private String ruleTitle; // Mapped from RuleEntity
    private Boolean isAchieved;
    private Integer pointsEarned;
    private Instant createdAt;

    public static ActionLogDetailDto fromEntity(ActionLogEntity entity, String ruleTitle) {
        return ActionLogDetailDto.builder()
                .logId(entity.getLogId())
                .ruleId(entity.getRuleId())
                .ruleTitle(ruleTitle)
                .isAchieved(entity.getIsAchieved())
                .pointsEarned(entity.getPointsEarned())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
