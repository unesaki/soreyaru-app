package com.soreyaru.backend.service;

import com.soreyaru.backend.dto.requestdto.ActionLogRequestDto;
import com.soreyaru.backend.dto.responsedto.ActionLogCancellationResponseDto;
import com.soreyaru.backend.dto.responsedto.ActionLogDetailDto;
import com.soreyaru.backend.dto.responsedto.ActionLogResponseDto;
import com.soreyaru.backend.entity.ActionLogEntity;
import com.soreyaru.backend.entity.PointHistoryEntity;
import com.soreyaru.backend.entity.RuleEntity;
import com.soreyaru.backend.entity.UserEntity;
import com.soreyaru.backend.entity.enums.PointHistoryType;
import com.soreyaru.backend.exception.ForbiddenException;
import com.soreyaru.backend.exception.ResourceNotFoundException;
import com.soreyaru.backend.repository.ActionLogRepository;
import com.soreyaru.backend.repository.PointHistoryRepository;
import com.soreyaru.backend.repository.RuleRepository;
import com.soreyaru.backend.repository.UserRepository;
import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ActionLogServiceImpl implements ActionLogService {

    private final ActionLogRepository actionLogRepository;
    private final RuleRepository ruleRepository;
    private final UserRepository userRepository;
    private final PointHistoryRepository pointHistoryRepository;

    @Override
    public ActionLogResponseDto recordActionAndCalculatePoints(UUID userId, ActionLogRequestDto dto) {
        // 1. ルール検索・所有者チェック
        RuleEntity rule = ruleRepository.findById(dto.getRuleId())
                .orElseThrow(() -> new ResourceNotFoundException("指定されたルールが見つかりません。 ruleId: " + dto.getRuleId()));
        if (!rule.getUserId().equals(userId)) {
            throw new ForbiddenException("他ユーザーのルールを操作することはできません。");
        }

        // 2. ポイント量の決定
        int pointsEarned;
        if (dto.getIsAchieved()) {
            pointsEarned = rule.getPointsReward();
        } else {
            // 失効ポイント = 獲得ポイントの-50% (小数点以下切り捨て)
            pointsEarned = (int) Math.floor(rule.getPointsReward() * -0.5);
        }

        // 3. ログエンティティ生成・保存
        ActionLogEntity actionLog = new ActionLogEntity();
        actionLog.setUserId(userId);
        actionLog.setRuleId(dto.getRuleId());
        actionLog.setIsAchieved(dto.getIsAchieved());
        actionLog.setPointsEarned(pointsEarned);
        ActionLogEntity savedLog = actionLogRepository.save(actionLog);

        // 4. ユーザーポイント更新
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません。 userId: " + userId));
        user.setCurrentPoints(user.getCurrentPoints() + pointsEarned);
        UserEntity updatedUser = userRepository.save(user);

        // 5. ポイント履歴記録
        PointHistoryEntity history = new PointHistoryEntity();
        history.setUserId(userId);
        history.setSourceId(rule.getRuleId());
        history.setAmount(Math.abs(pointsEarned));
        history.setType(dto.getIsAchieved() ? PointHistoryType.GAIN : PointHistoryType.SPEND);
        history.setDescription(rule.getTitle() + (dto.getIsAchieved() ? " 達成" : " 失敗"));
        pointHistoryRepository.save(history);

        // 6. レスポンス生成
        return ActionLogResponseDto.builder()
                .logId(savedLog.getLogId())
                .ruleId(savedLog.getRuleId())
                .isAchieved(savedLog.getIsAchieved())
                .pointsEarned(savedLog.getPointsEarned())
                .newCurrentPoints(updatedUser.getCurrentPoints())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ActionLogDetailDto> getActionLogs(UUID userId, LocalDate from, LocalDate to, Pageable pageable) {
        Instant start = (from != null) ? from.atStartOfDay().toInstant(ZoneOffset.UTC) : Instant.EPOCH;
        Instant end = (to != null) ? to.atTime(LocalTime.MAX).toInstant(ZoneOffset.UTC) : Instant.now();

        Page<ActionLogEntity> logPage = actionLogRepository.findByUserIdAndCreatedAtBetweenOrderByCreatedAtDesc(userId, start, end, pageable);

        // N+1問題を回避するためにRuleを一括取得
        List<UUID> ruleIds = logPage.getContent().stream().map(ActionLogEntity::getRuleId).distinct().toList();
        Map<UUID, String> ruleTitles = ruleRepository.findAllById(ruleIds).stream()
                .collect(Collectors.toMap(RuleEntity::getRuleId, RuleEntity::getTitle));

        return logPage.map(log -> ActionLogDetailDto.fromEntity(log, ruleTitles.getOrDefault(log.getRuleId(), "（削除されたルール）")));
    }

    @Override
    public ActionLogCancellationResponseDto cancelAction(UUID userId, UUID logId) {
        // 1. ログ検索・所有者チェック
        ActionLogEntity log = actionLogRepository.findById(logId)
                .orElseThrow(() -> new ResourceNotFoundException("指定されたログが見つかりません。 logId: " + logId));
        if (!log.getUserId().equals(userId)) {
            throw new ForbiddenException("他ユーザーのログを操作することはできません。");
        }

        // 2. 状態チェック
        if (log.getIsCancelled()) {
            throw new OptimisticLockException("このログは既に取り消し済みです。");
        }

        // 3. 巻き戻しポイント計算
        int pointsToRevert = -log.getPointsEarned();

        // 4. ユーザーポイント更新
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません。 userId: " + userId));
        user.setCurrentPoints(user.getCurrentPoints() + pointsToRevert);
        UserEntity updatedUser = userRepository.save(user);

        // 5. ポイント履歴記録
        PointHistoryEntity history = new PointHistoryEntity();
        history.setUserId(userId);
        history.setSourceId(logId);
        history.setAmount(Math.abs(log.getPointsEarned()));
        history.setType(log.getIsAchieved() ? PointHistoryType.CANCEL_GAIN : PointHistoryType.CANCEL_SPEND);
        history.setDescription("アクション記録の取り消し");
        pointHistoryRepository.save(history);

        // 6. ログの状態更新
        log.setIsCancelled(true);
        log.setCancelledAt(Instant.now());
        actionLogRepository.save(log);

        // 7. レスポンス生成
        return ActionLogCancellationResponseDto.builder()
                .logId(logId)
                .newCurrentPoints(updatedUser.getCurrentPoints())
                .build();
    }
}
