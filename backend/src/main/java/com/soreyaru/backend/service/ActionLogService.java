package com.soreyaru.backend.service;

import com.soreyaru.backend.dto.requestdto.ActionLogRequestDto;
import com.soreyaru.backend.dto.responsedto.ActionLogCancellationResponseDto;
import com.soreyaru.backend.dto.responsedto.ActionLogDetailDto;
import com.soreyaru.backend.dto.responsedto.ActionLogResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.UUID;

public interface ActionLogService {

    /**
     * アクションログを記録し、関連するポイント計算とユーザーポイントの更新を行います。
     */
    ActionLogResponseDto recordActionAndCalculatePoints(UUID userId, ActionLogRequestDto dto);

    /**
     * 指定された期間のアクションログをページネーション形式で取得します。
     */
    Page<ActionLogDetailDto> getActionLogs(UUID userId, LocalDate from, LocalDate to, Pageable pageable);

    /**
     * 指定されたアクションログを論理的に取り消します。
     */
    ActionLogCancellationResponseDto cancelAction(UUID userId, UUID logId);
}
