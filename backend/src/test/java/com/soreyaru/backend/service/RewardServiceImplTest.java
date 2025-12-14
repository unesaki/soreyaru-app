package com.soreyaru.backend.service;

import com.soreyaru.backend.dto.requestdto.RewardRequestDto;
import com.soreyaru.backend.dto.responsedto.ExchangeResponseDto;
import com.soreyaru.backend.entity.PointHistoryEntity;
import com.soreyaru.backend.entity.RewardEntity;
import com.soreyaru.backend.entity.UserEntity;
import com.soreyaru.backend.exception.ForbiddenException;
import com.soreyaru.backend.exception.InsufficientPointsException;
import com.soreyaru.backend.exception.ResourceNotFoundException;
import com.soreyaru.backend.repository.PointHistoryRepository;
import com.soreyaru.backend.repository.RewardRepository;
import com.soreyaru.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RewardServiceImplTest {

    @InjectMocks
    private RewardServiceImpl rewardService;

    @Mock private RewardRepository rewardRepository;
    @Mock private UserRepository userRepository;
    @Mock private PointHistoryRepository pointHistoryRepository;

    private UUID userId;
    private UUID rewardId;
    private RewardEntity rewardEntity;
    private UserEntity userEntity;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        rewardId = UUID.randomUUID();

        rewardEntity = new RewardEntity();
        rewardEntity.setRewardId(rewardId);
        rewardEntity.setUserId(userId);
        rewardEntity.setTitle("Test Reward");
        rewardEntity.setRequiredPoints(50);
        rewardEntity.setIsActive(true);

        userEntity = new UserEntity();
        userEntity.setUserId(userId);
        userEntity.setCurrentPoints(100);
    }

    @Nested
    @DisplayName("createRewardメソッドのテスト")
    class CreateRewardTests {
        @Test
        @DisplayName("異常系: titleがnullの場合、IllegalArgumentExceptionがスローされる")
        void createReward_throwsException_whenTitleIsNull() {
            RewardRequestDto dto = new RewardRequestDto();
            // dto.setTitle(null); // title is null by default
            dto.setRequiredPoints(10);
            assertThrows(IllegalArgumentException.class, () -> {
                rewardService.createReward(userId, dto);
            });
        }
    }

    @Nested
    @DisplayName("updateReward (PATCH) メソッドのテスト")
    class UpdateRewardTests {
        @Test
        @DisplayName("正常系: 一部のフィールドのみが更新される")
        void updateReward_patchesOnlyProvidedFields() {
            // given
            RewardRequestDto dto = new RewardRequestDto();
            dto.setTitle("Updated Title Only");

            when(rewardRepository.findById(rewardId)).thenReturn(Optional.of(rewardEntity));
            when(rewardRepository.save(any(RewardEntity.class))).thenAnswer(inv -> inv.getArgument(0));

            // when
            rewardService.updateReward(userId, rewardId, dto);

            // then
            ArgumentCaptor<RewardEntity> captor = ArgumentCaptor.forClass(RewardEntity.class);
            verify(rewardRepository).save(captor.capture());
            RewardEntity saved = captor.getValue();

            assertThat(saved.getTitle()).isEqualTo("Updated Title Only");
            assertThat(saved.getRequiredPoints()).isEqualTo(50); // Should not be changed
        }
    }


    @Nested
    @DisplayName("exchangeRewardメソッドのテスト")
    class ExchangeRewardTests {

        @Test
        @DisplayName("正常系: ポイントが足りている場合、交換が成功する")
        void exchangeReward_success_whenPointsAreSufficient() {
            // given
            when(rewardRepository.findById(rewardId)).thenReturn(Optional.of(rewardEntity));
            when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
            when(userRepository.save(any(UserEntity.class))).thenAnswer(inv -> inv.getArgument(0));

            // when
            ExchangeResponseDto response = rewardService.exchangeReward(userId, rewardId);

            // then
            ArgumentCaptor<UserEntity> userCaptor = ArgumentCaptor.forClass(UserEntity.class);
            verify(userRepository).save(userCaptor.capture());
            assertThat(userCaptor.getValue().getCurrentPoints()).isEqualTo(50); // 100 - 50

            verify(pointHistoryRepository).save(any(PointHistoryEntity.class));
            assertThat(response.getNewCurrentPoints()).isEqualTo(50);
            assertThat(response.getRequiredPoints()).isEqualTo(50);
        }

        @Test
        @DisplayName("異常系: ご褒美が見つからない場合、ResourceNotFoundExceptionがスローされる")
        void exchangeReward_throwsException_whenRewardNotFound() {
            // given
            when(rewardRepository.findById(rewardId)).thenReturn(Optional.empty());

            // when & then
            assertThrows(ResourceNotFoundException.class, () -> {
                rewardService.exchangeReward(userId, rewardId);
            });
        }

        @Test
        @DisplayName("異常系: ご褒美が無効な場合、ResourceNotFoundExceptionがスローされる")
        void exchangeReward_throwsException_whenRewardIsInactive() {
            // given
            rewardEntity.setIsActive(false);
            when(rewardRepository.findById(rewardId)).thenReturn(Optional.of(rewardEntity));

            // when & then
            assertThrows(ResourceNotFoundException.class, () -> {
                rewardService.exchangeReward(userId, rewardId);
            });
        }

        @Test
        @DisplayName("異常系: ポイントが不足している場合、InsufficientPointsExceptionがスローされる")
        void exchangeReward_throwsException_whenPointsAreInsufficient() {
            // given
            userEntity.setCurrentPoints(10); // Not enough points
            when(rewardRepository.findById(rewardId)).thenReturn(Optional.of(rewardEntity));
            when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));

            // when & then
            assertThrows(InsufficientPointsException.class, () -> {
                rewardService.exchangeReward(userId, rewardId);
            });
            verify(userRepository, never()).save(any(UserEntity.class));
            verify(pointHistoryRepository, never()).save(any(PointHistoryEntity.class));
        }
    }
}
