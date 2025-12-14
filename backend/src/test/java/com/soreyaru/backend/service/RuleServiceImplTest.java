package com.soreyaru.backend.service;

import com.soreyaru.backend.dto.requestdto.RuleRequestDto;
import com.soreyaru.backend.dto.requestdto.RuleUpdateRequestDto;
import com.soreyaru.backend.dto.responsedto.RuleResponseDto;
import com.soreyaru.backend.entity.RuleEntity;
import com.soreyaru.backend.exception.ForbiddenException;
import com.soreyaru.backend.exception.ResourceNotFoundException;
import com.soreyaru.backend.repository.RuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RuleServiceImplTest {

    @InjectMocks
    private RuleServiceImpl ruleService;

    @Mock
    private RuleRepository ruleRepository;

    private UUID userId;
    private UUID ruleId;
    private RuleEntity ruleEntity;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        ruleId = UUID.randomUUID();
        ruleEntity = new RuleEntity();
        ruleEntity.setRuleId(ruleId);
        ruleEntity.setUserId(userId);
        ruleEntity.setTitle("Test Rule");
        ruleEntity.setIsActive(true);
    }

    @Nested
    @DisplayName("createRuleメソッドのテスト")
    class CreateRuleTests {
        @Test
        @DisplayName("正常系: ルールが正しく作成され、レスポンスDTOが返される")
        void createRule_success() {
            // given
            RuleRequestDto dto = new RuleRequestDto();
            dto.setTitle("New Rule");
            dto.setTriggerCondition("If test");
            dto.setActionTask("Then test");
            dto.setPointsReward(10);

            // リポジトリのsaveメソッドが呼ばれた時のエンティティをキャプチャする
            ArgumentCaptor<RuleEntity> captor = ArgumentCaptor.forClass(RuleEntity.class);
            when(ruleRepository.save(captor.capture())).thenReturn(new RuleEntity());

            // when
            ruleService.createRule(userId, dto);
            RuleEntity capturedEntity = captor.getValue();

            // then
            verify(ruleRepository, times(1)).save(any(RuleEntity.class));
            assertThat(capturedEntity.getUserId()).isEqualTo(userId);
            assertThat(capturedEntity.getTitle()).isEqualTo("New Rule");
            assertThat(capturedEntity.getIsActive()).isTrue();
        }
    }

    @Nested
    @DisplayName("getRulesByUserIdメソッドのテスト")
    class GetRulesByUserIdTests {
        @Test
        @DisplayName("正常系: ユーザーに紐づくルールのリストが返される")
        void getRulesByUserId_success() {
            // given
            when(ruleRepository.findByUserId(userId)).thenReturn(Collections.singletonList(ruleEntity));

            // when
            List<RuleResponseDto> result = ruleService.getRulesByUserId(userId);

            // then
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getRuleId()).isEqualTo(ruleId);
        }
    }

    @Nested
    @DisplayName("getRuleDetailメソッドのテスト")
    class GetRuleDetailTests {

        @Test
        @DisplayName("正常系: 所有者である場合、ルールの詳細DTOが返される")
        void getRuleDetail_success_whenOwner() {
            // given
            when(ruleRepository.findById(ruleId)).thenReturn(Optional.of(ruleEntity));

            // when
            RuleResponseDto result = ruleService.getRuleDetail(userId, ruleId);

            // then
            assertThat(result).isNotNull();
            assertThat(result.getRuleId()).isEqualTo(ruleId);
            assertThat(result.getTitle()).isEqualTo("Test Rule");
        }

        @Test
        @DisplayName("異常系: ルールが存在しない場合、ResourceNotFoundExceptionがスローされる")
        void getRuleDetail_failure_whenRuleNotFound() {
            // given
            when(ruleRepository.findById(ruleId)).thenReturn(Optional.empty());

            // when & then
            assertThrows(ResourceNotFoundException.class, () -> {
                ruleService.getRuleDetail(userId, ruleId);
            });
        }

        @Test
        @DisplayName("異常系: 所有者でない場合、ForbiddenExceptionがスローされる")
        void getRuleDetail_failure_whenNotOwner() {
            // given
            UUID anotherUserId = UUID.randomUUID();
            when(ruleRepository.findById(ruleId)).thenReturn(Optional.of(ruleEntity));

            // when & then
            assertThrows(ForbiddenException.class, () -> {
                ruleService.getRuleDetail(anotherUserId, ruleId);
            });
        }
    }

    @Nested
    @DisplayName("updateRuleメソッドのテスト")
    class UpdateRuleTests {
        private RuleUpdateRequestDto updateDto;

        @BeforeEach
        void setUp() {
            // This setup is for the parent class, keep it.
            // Individual tests can create their own DTOs.
        }

        @Test
        @DisplayName("正常系: 一部のフィールド（タイトルのみ）が正しく更新される")
        void updateRule_patchesTitleOnly_success() {
            // given
            ruleEntity.setPointsReward(50); // Set an original value
            
            updateDto = new RuleUpdateRequestDto();
            updateDto.setTitle("Updated Title Only");
            
            when(ruleRepository.findById(ruleId)).thenReturn(Optional.of(ruleEntity));
            when(ruleRepository.save(any(RuleEntity.class))).thenAnswer(inv -> inv.getArgument(0));

            // when
            ruleService.updateRule(userId, ruleId, updateDto);

            // then
            ArgumentCaptor<RuleEntity> captor = ArgumentCaptor.forClass(RuleEntity.class);
            verify(ruleRepository).save(captor.capture());
            RuleEntity capturedEntity = captor.getValue();

            assertThat(capturedEntity.getTitle()).isEqualTo("Updated Title Only");
            assertThat(capturedEntity.getPointsReward()).isEqualTo(50); // Assert that it remains unchanged
            assertThat(capturedEntity.getIsActive()).isTrue(); // Assert that it remains unchanged
        }

        @Test
        @DisplayName("異常系: 更新対象のルールが存在しない場合、ResourceNotFoundExceptionがスローされる")
        void updateRule_failure_whenNotFound() {
            // given
            updateDto = new RuleUpdateRequestDto();
            updateDto.setTitle("Any title");
            when(ruleRepository.findById(ruleId)).thenReturn(Optional.empty());

            // when & then
            assertThrows(ResourceNotFoundException.class, () -> {
                ruleService.updateRule(userId, ruleId, updateDto);
            });
        }

        @Test
        @DisplayName("異常系: 所有者でない場合、ForbiddenExceptionがスローされる")
        void updateRule_failure_whenNotOwner() {
            // given
            updateDto = new RuleUpdateRequestDto();
            updateDto.setTitle("Any title");
            UUID anotherUserId = UUID.randomUUID();
            when(ruleRepository.findById(ruleId)).thenReturn(Optional.of(ruleEntity));

            // when & then
            assertThrows(ForbiddenException.class, () -> {
                ruleService.updateRule(anotherUserId, ruleId, updateDto);
            });
        }
    }

    @Nested
    @DisplayName("deleteRuleメソッドのテスト")
    class DeleteRuleTests {

        @Test
        @DisplayName("正常系: ルールが論理削除される(isActiveがfalseになる)")
        void deleteRule_success() {
            // given
            when(ruleRepository.findById(ruleId)).thenReturn(Optional.of(ruleEntity));

            // when
            ruleService.deleteRule(userId, ruleId);


            // then
            ArgumentCaptor<RuleEntity> captor = ArgumentCaptor.forClass(RuleEntity.class);
            verify(ruleRepository).save(captor.capture());
            RuleEntity capturedEntity = captor.getValue();

            assertThat(capturedEntity.getIsActive()).isFalse();
        }

        @Test
        @DisplayName("異常系: 削除対象のルールが存在しない場合、ResourceNotFoundExceptionがスローされる")
        void deleteRule_failure_whenNotFound() {
            // given
            when(ruleRepository.findById(ruleId)).thenReturn(Optional.empty());

            // when & then
            assertThrows(ResourceNotFoundException.class, () -> {
                ruleService.deleteRule(userId, ruleId);
            });
        }

        @Test
        @DisplayName("異常系: 所有者でない場合、ForbiddenExceptionがスローされる")
        void deleteRule_failure_whenNotOwner() {
            // given
            UUID anotherUserId = UUID.randomUUID();
            when(ruleRepository.findById(ruleId)).thenReturn(Optional.of(ruleEntity));

            // when & then
            assertThrows(ForbiddenException.class, () -> {
                ruleService.deleteRule(anotherUserId, ruleId);
            });
        }
    }
}
