package com.soreyaru.backend.service;

import com.soreyaru.backend.dto.requestdto.RuleRequestDto;
import com.soreyaru.backend.dto.requestdto.RuleUpdateRequestDto;
import com.soreyaru.backend.dto.responsedto.RuleResponseDto;

import java.util.List;
import java.util.UUID;

public interface RuleService {

    /**
     * 新規ルールを作成します。
     *
     * @param userId ユーザーID
     * @param dto    リクエストDTO
     * @return 作成されたルールのレスポンスDTO
     */
    RuleResponseDto createRule(UUID userId, RuleRequestDto dto);

    /**
     * ユーザーに紐づく全てのルールを取得します。
     *
     * @param userId ユーザーID
     * @return ルールリストのレスポンスDTO
     */
    List<RuleResponseDto> getRulesByUserId(UUID userId);

    /**
     * 特定のルールの詳細を取得します。
     *
     * @param userId ユーザーID
     * @param ruleId ルールID
     * @return ルールのレスポンスDTO
     */
    RuleResponseDto getRuleDetail(UUID userId, UUID ruleId);

    /**
     * 既存のルールを更新します。
     *
     * @param userId ユーザーID
     * @param ruleId ルールID
     * @param dto    更新リクエストDTO
     * @return 更新されたルールのレスポンスDTO
     */
    RuleResponseDto updateRule(UUID userId, UUID ruleId, RuleUpdateRequestDto dto);

    /**
     * 既存のルールを論理削除します。
     *
     * @param userId ユーザーID
     * @param ruleId ルールID
     */
    void deleteRule(UUID userId, UUID ruleId);
}
