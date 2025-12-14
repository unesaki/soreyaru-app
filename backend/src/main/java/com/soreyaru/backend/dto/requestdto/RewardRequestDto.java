package com.soreyaru.backend.dto.requestdto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RewardRequestDto {

    @Size(max = 100)
    private String title;

    @Min(1)
    private Integer requiredPoints;

    @Size(max = 1000)
    private String description;

    private Boolean isActive;
}
