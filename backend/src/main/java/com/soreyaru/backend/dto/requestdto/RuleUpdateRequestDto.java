package com.soreyaru.backend.dto.requestdto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RuleUpdateRequestDto {

    @Size(max = 100, message = "タイトルは100文字以内で入力してください")
    private String title;

    @Size(max = 1000, message = "トリガー条件は1000文字以内で入力してください")
    private String triggerCondition;

    @Size(max = 1000, message = "実行タスクは1000文字以内で入力してください")
    private String actionTask;

    @Min(value = 1, message = "報酬ポイントは1以上でなければなりません")
    private Integer pointsReward;

    private Boolean isActive;
}
