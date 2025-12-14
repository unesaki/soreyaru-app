package com.soreyaru.backend.dto.responsedto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class ActionLogResponseDto {

    private UUID logId;
    private UUID ruleId;
    private Boolean isAchieved;
    private Integer pointsEarned;
    private Integer newCurrentPoints;
}
