package com.soreyaru.backend.dto.responsedto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class UserSyncResponseDto {
    private UUID userId;
    private Integer currentPoints;
}
