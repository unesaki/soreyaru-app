package com.soreyaru.backend.dto.responsedto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class ExchangeResponseDto {
    private UUID rewardId;
    private Integer requiredPoints;
    private Integer newCurrentPoints;
    private String message;
}
