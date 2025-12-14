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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActionLogServiceImplTest {

    @InjectMocks
    private ActionLogServiceImpl actionLogService;

    @Mock private ActionLogRepository actionLogRepository;
    @Mock private RuleRepository ruleRepository;
    @Mock private UserRepository userRepository;
    @Mock private PointHistoryRepository pointHistoryRepository;

    private UUID userId;
    private UUID ruleId;
    private UUID logId;
    private RuleEntity ruleEntity;
    private UserEntity userEntity;
    private ActionLogEntity actionLogEntity;
    private ActionLogRequestDto requestDto;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        ruleId = UUID.randomUUID();
        logId = UUID.randomUUID();

        ruleEntity = new RuleEntity();
        ruleEntity.setRuleId(ruleId);
        ruleEntity.setUserId(userId);
        ruleEntity.setTitle("Test Rule");
        ruleEntity.setPointsReward(10);

        userEntity = new UserEntity();
        userEntity.setUserId(userId);
        userEntity.setCurrentPoints(100);

        actionLogEntity = new ActionLogEntity();
        actionLogEntity.setLogId(logId);
        actionLogEntity.setUserId(userId);
        actionLogEntity.setRuleId(ruleId);
        actionLogEntity.setIsAchieved(true);
        actionLogEntity.setPointsEarned(10);
        actionLogEntity.setIsCancelled(false);

        requestDto = new ActionLogRequestDto();
        requestDto.setRuleId(ruleId);
    }

    @Nested
    @DisplayName("recordActionAndCalculatePointsメソッドのテスト")
    class RecordActionTests {
        @Test
        @DisplayName("正常系（達成）: ポイントが加算され、各エンティティが正しく保存される")
        void recordAction_achieved_success() {
            requestDto.setIsAchieved(true);
            when(ruleRepository.findById(ruleId)).thenReturn(Optional.of(ruleEntity));
            when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
            when(actionLogRepository.save(any(ActionLogEntity.class))).thenAnswer(inv -> inv.getArgument(0));
            when(userRepository.save(any(UserEntity.class))).thenAnswer(inv -> inv.getArgument(0));
            ActionLogResponseDto response = actionLogService.recordActionAndCalculatePoints(userId, requestDto);
            ArgumentCaptor<UserEntity> userCaptor = ArgumentCaptor.forClass(UserEntity.class);
            verify(userRepository).save(userCaptor.capture());
            assertThat(userCaptor.getValue().getCurrentPoints()).isEqualTo(110);
            verify(pointHistoryRepository).save(any(PointHistoryEntity.class));
            assertThat(response.getNewCurrentPoints()).isEqualTo(110);
        }

        @Test
        @DisplayName("正常系（失敗）: ポイントが減算され、各エンティティが正しく保存される")
        void recordAction_failed_success() {
            requestDto.setIsAchieved(false);
            when(ruleRepository.findById(ruleId)).thenReturn(Optional.of(ruleEntity));
            when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
            when(actionLogRepository.save(any(ActionLogEntity.class))).thenAnswer(inv -> inv.getArgument(0));
            when(userRepository.save(any(UserEntity.class))).thenAnswer(inv -> inv.getArgument(0));
            ActionLogResponseDto response = actionLogService.recordActionAndCalculatePoints(userId, requestDto);
            ArgumentCaptor<UserEntity> userCaptor = ArgumentCaptor.forClass(UserEntity.class);
            verify(userRepository).save(userCaptor.capture());
            assertThat(userCaptor.getValue().getCurrentPoints()).isEqualTo(95);
            assertThat(response.getNewCurrentPoints()).isEqualTo(95);
        }
    }
    
    @Nested
    @DisplayName("getActionLogsメソッドのテスト")
    class GetActionLogsTests {
        @Test
        @DisplayName("正常系: ログが存在する場合、ページ形式でDTOが返される")
        void getActionLogs_success() {
            Pageable pageable = Pageable.unpaged();
            Page<ActionLogEntity> page = new PageImpl<>(List.of(actionLogEntity));
            when(actionLogRepository.findByUserIdAndCreatedAtBetweenOrderByCreatedAtDesc(any(), any(), any(), any())).thenReturn(page);
            when(ruleRepository.findAllById(any())).thenReturn(List.of(ruleEntity));
            Page<ActionLogDetailDto> result = actionLogService.getActionLogs(userId, null, null, pageable);
            assertThat(result.getTotalElements()).isEqualTo(1);
            assertThat(result.getContent().get(0).getRuleTitle()).isEqualTo("Test Rule");
        }
    }

    @Nested
    @DisplayName("cancelActionメソッドのテスト")
    class CancelActionTests {
        @Test
        @DisplayName("正常系（達成の取り消し）: ポイントが巻き戻され、ログが更新される")
        void cancelAction_success_forGain() {
            when(actionLogRepository.findById(logId)).thenReturn(Optional.of(actionLogEntity));
            when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
            when(userRepository.save(any(UserEntity.class))).thenAnswer(inv -> inv.getArgument(0));
            ActionLogCancellationResponseDto response = actionLogService.cancelAction(userId, logId);
            ArgumentCaptor<UserEntity> userCaptor = ArgumentCaptor.forClass(UserEntity.class);
            verify(userRepository).save(userCaptor.capture());
            assertThat(userCaptor.getValue().getCurrentPoints()).isEqualTo(90);
            ArgumentCaptor<PointHistoryEntity> historyCaptor = ArgumentCaptor.forClass(PointHistoryEntity.class);
            verify(pointHistoryRepository).save(historyCaptor.capture());
            assertThat(historyCaptor.getValue().getType()).isEqualTo(PointHistoryType.CANCEL_GAIN);
            assertThat(response.getNewCurrentPoints()).isEqualTo(90);
        }
        
        @Test
        @DisplayName("異常系: ログが既に取り消し済みの場合、OptimisticLockExceptionがスローされる")
        void cancelAction_throwsException_whenAlreadyCancelled() {
            actionLogEntity.setIsCancelled(true);
            when(actionLogRepository.findById(logId)).thenReturn(Optional.of(actionLogEntity));
            assertThrows(OptimisticLockException.class, () -> {
                actionLogService.cancelAction(userId, logId);
            });
        }
    }
}