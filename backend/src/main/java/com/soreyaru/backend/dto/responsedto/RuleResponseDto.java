package com.soreyaru.backend.dto.responsedto;

import com.soreyaru.backend.entity.RuleEntity;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class RuleResponseDto {

    private UUID ruleId;
    private String title;
    private String triggerCondition;
    private String actionTask;
    private Integer pointsReward;
    private Boolean isActive;

    public static RuleResponseDto fromEntity(RuleEntity entity) {
        return RuleResponseDto.builder()
                .ruleId(entity.getRuleId())
                .title(entity.getTitle())
                .triggerCondition(entity.getTriggerCondition())
                .actionTask(entity.getActionTask())
                .pointsReward(entity.getPointsReward())
                .isActive(entity.getIsActive())
                .build();
    }
}
