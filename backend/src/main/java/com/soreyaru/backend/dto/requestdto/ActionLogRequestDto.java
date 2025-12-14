package com.soreyaru.backend.dto.requestdto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class ActionLogRequestDto {

    @NotNull
    private UUID ruleId;

    @NotNull
    private Boolean isAchieved;
}
