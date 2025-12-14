package com.soreyaru.backend.dto.responsedto;

import com.soreyaru.backend.entity.RewardEntity;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class RewardResponseDto {
    private UUID rewardId;
    private String title;
    private Integer requiredPoints;
    private String description;
    private Boolean isActive;

    public static RewardResponseDto fromEntity(RewardEntity entity) {
        return RewardResponseDto.builder()
                .rewardId(entity.getRewardId())
                .title(entity.getTitle())
                .requiredPoints(entity.getRequiredPoints())
                .description(entity.getDescription())
                .isActive(entity.getIsActive())
                .build();
    }
}
