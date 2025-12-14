package com.soreyaru.backend.dto.responsedto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class UserMeResponseDto {
    private UUID userId;
    private String displayName;
    private String email;
    private Integer currentPoints;
}
