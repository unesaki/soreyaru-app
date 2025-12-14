package com.soreyaru.backend.dto.responsedto;

import com.soreyaru.backend.entity.PointHistoryEntity;
import com.soreyaru.backend.entity.enums.PointHistoryType;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class PointHistoryResponseDto {

    private UUID historyId;
    private PointHistoryType type;
    private Integer amount;
    private String description;
    private Instant createdAt;

    public static PointHistoryResponseDto fromEntity(PointHistoryEntity entity) {
        return PointHistoryResponseDto.builder()
                .historyId(entity.getHistoryId())
                .type(entity.getType())
                .amount(entity.getAmount())
                .description(entity.getDescription())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
