package com.soreyaru.backend.service;

import com.soreyaru.backend.dto.responsedto.PointHistoryResponseDto;

import java.util.List;
import java.util.UUID;

public interface PointService {

    /**
     * ユーザーのポイント履歴を取得します。
     *
     * @param userId ユーザーID
     * @return ポイント履歴のリスト
     */
    List<PointHistoryResponseDto> getHistoryByUserId(UUID userId);
}
