package com.soreyaru.backend.service;

import com.soreyaru.backend.dto.requestdto.RewardRequestDto;
import com.soreyaru.backend.dto.responsedto.ExchangeResponseDto;
import com.soreyaru.backend.dto.responsedto.RewardResponseDto;

import java.util.List;
import java.util.UUID;

public interface RewardService {

    /**
     * 新しいご褒美を作成します。
     */
    RewardResponseDto createReward(UUID userId, RewardRequestDto dto);

    /**
     * 有効なご褒美のリストを取得します。
     */
    List<RewardResponseDto> getActiveRewardsByUserId(UUID userId);

    /**
     * 特定のご褒美の詳細を取得します。
     */
    RewardResponseDto getRewardDetail(UUID userId, UUID rewardId);

    /**
     * 既存のご褒美を部分的に更新します。
     */
    RewardResponseDto updateReward(UUID userId, UUID rewardId, RewardRequestDto dto);

    /**
     * 既存のご褒美を論理削除します。
     */
    void deleteReward(UUID userId, UUID rewardId);

    /**
     * ポイントをご褒美と交換します。
     */
    ExchangeResponseDto exchangeReward(UUID userId, UUID rewardId);
}
