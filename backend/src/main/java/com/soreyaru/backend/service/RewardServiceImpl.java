package com.soreyaru.backend.service;

import com.soreyaru.backend.dto.requestdto.RewardRequestDto;
import com.soreyaru.backend.dto.responsedto.ExchangeResponseDto;
import com.soreyaru.backend.dto.responsedto.RewardResponseDto;
import com.soreyaru.backend.entity.PointHistoryEntity;
import com.soreyaru.backend.entity.RewardEntity;
import com.soreyaru.backend.entity.UserEntity;
import com.soreyaru.backend.entity.enums.PointHistoryType;
import com.soreyaru.backend.exception.ForbiddenException;
import com.soreyaru.backend.exception.InsufficientPointsException;
import com.soreyaru.backend.exception.ResourceNotFoundException;
import com.soreyaru.backend.repository.PointHistoryRepository;
import com.soreyaru.backend.repository.RewardRepository;
import com.soreyaru.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class RewardServiceImpl implements RewardService {

    private final RewardRepository rewardRepository;
    private final UserRepository userRepository;
    private final PointHistoryRepository pointHistoryRepository;

    @Override
    public RewardResponseDto createReward(UUID userId, RewardRequestDto dto) {
        // DTOを共有しているため、Create時のみ必須項目をチェック
        if (!StringUtils.hasText(dto.getTitle()) || dto.getRequiredPoints() == null) {
            throw new IllegalArgumentException("タイトルと必要ポイントは必須です。");
        }

        RewardEntity newReward = new RewardEntity();
        newReward.setUserId(userId);
        newReward.setTitle(dto.getTitle());
        newReward.setRequiredPoints(dto.getRequiredPoints());
        newReward.setDescription(dto.getDescription());
        newReward.setIsActive(true);

        RewardEntity savedReward = rewardRepository.save(newReward);
        return RewardResponseDto.fromEntity(savedReward);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RewardResponseDto> getActiveRewardsByUserId(UUID userId) {
        return rewardRepository.findByUserIdAndIsActiveTrue(userId).stream()
                .map(RewardResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public RewardResponseDto getRewardDetail(UUID userId, UUID rewardId) {
        RewardEntity reward = findRewardByIdOrThrow(rewardId);
        checkOwner(userId, reward);
        return RewardResponseDto.fromEntity(reward);
    }

    @Override
    public RewardResponseDto updateReward(UUID userId, UUID rewardId, RewardRequestDto dto) {
        RewardEntity reward = findRewardByIdOrThrow(rewardId);
        checkOwner(userId, reward);

        // PATCHロジック: nullでないフィールドのみ更新
        if (StringUtils.hasText(dto.getTitle())) {
            reward.setTitle(dto.getTitle());
        }
        if (dto.getRequiredPoints() != null) {
            reward.setRequiredPoints(dto.getRequiredPoints());
        }
        if (dto.getDescription() != null) {
            reward.setDescription(dto.getDescription());
        }
        if (dto.getIsActive() != null) {
            reward.setIsActive(dto.getIsActive());
        }

        RewardEntity updatedReward = rewardRepository.save(reward);
        return RewardResponseDto.fromEntity(updatedReward);
    }

    @Override
    public void deleteReward(UUID userId, UUID rewardId) {
        RewardEntity reward = findRewardByIdOrThrow(rewardId);
        checkOwner(userId, reward);
        reward.setIsActive(false);
        rewardRepository.save(reward);
    }

    @Override
    public ExchangeResponseDto exchangeReward(UUID userId, UUID rewardId) {
        // 1. ご褒美検索・有効性チェック
        RewardEntity reward = findRewardByIdOrThrow(rewardId);
        if (!reward.getIsActive()) {
            throw new ResourceNotFoundException("このご褒美は現在交換できません。");
        }

        // 2. ユーザー・ポイント残高取得
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません。 userId: " + userId));

        // 3. ポイントチェック
        if (user.getCurrentPoints() < reward.getRequiredPoints()) {
            throw new InsufficientPointsException("ポイントが不足しています。交換に必要なポイント：" + reward.getRequiredPoints());
        }

        // 4. ポイント消費 & 5. DB更新
        user.setCurrentPoints(user.getCurrentPoints() - reward.getRequiredPoints());
        UserEntity updatedUser = userRepository.save(user);

        // 6. ポイント履歴記録
        PointHistoryEntity history = new PointHistoryEntity();
        history.setUserId(userId);
        history.setSourceId(rewardId);
        history.setAmount(reward.getRequiredPoints());
        history.setType(PointHistoryType.SPEND);
        history.setDescription("ご褒美と交換: " + reward.getTitle());
        pointHistoryRepository.save(history);

        // 7. レスポンス生成
        return ExchangeResponseDto.builder()
                .rewardId(rewardId)
                .requiredPoints(reward.getRequiredPoints())
                .newCurrentPoints(updatedUser.getCurrentPoints())
                .message("「" + reward.getTitle() + "」と交換しました！")
                .build();
    }

    private RewardEntity findRewardByIdOrThrow(UUID rewardId) {
        return rewardRepository.findById(rewardId)
                .orElseThrow(() -> new ResourceNotFoundException("指定されたご褒美が見つかりません。 rewardId: " + rewardId));
    }

    private void checkOwner(UUID userId, RewardEntity reward) {
        if (!reward.getUserId().equals(userId)) {
            throw new ForbiddenException("他ユーザーのご褒美を操作することはできません。");
        }
    }
}
