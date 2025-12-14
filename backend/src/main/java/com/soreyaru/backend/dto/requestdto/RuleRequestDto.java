package com.soreyaru.backend.dto.requestdto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RuleRequestDto {
    
    @NotBlank(message = "タイトルは必須です")
    @Size(max = 100, message = "タイトルは100文字以内で入力してください")
    private String title;

    @NotBlank(message = "トリガー条件は必須です")
    @Size(max = 1000, message = "トリガー条件は1000文字以内で入力してください")
    private String triggerCondition;

    @NotBlank(message = "実行タスクは必須です")
    @Size(max = 1000, message = "実行タスクは1000文字以内で入力してください")
    private String actionTask;

    @NotNull(message = "ポイント報酬は必須です")
    @Min(value = 1, message = "報酬ポイントは1以上でなければなりません")
    private Integer pointsReward;
}
