package com.soreyaru.backend.service;

import com.soreyaru.backend.dto.responsedto.PointHistoryResponseDto;
import com.soreyaru.backend.entity.PointHistoryEntity;
import com.soreyaru.backend.entity.enums.PointHistoryType;
import com.soreyaru.backend.repository.PointHistoryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PointServiceImplTest {

    @InjectMocks
    private PointServiceImpl pointService;

    @Mock
    private PointHistoryRepository pointHistoryRepository;

    @Nested
    @DisplayName("getHistoryByUserIdメソッドのテスト")
    class GetHistoryByUserIdTests {

        @Test
        @DisplayName("正常系: 履歴が存在する場合、DTOのリストが返される")
        void getHistoryByUserId_returnsDtoList_whenHistoryExists() {
            // given
            UUID userId = UUID.randomUUID();

            PointHistoryEntity history1 = new PointHistoryEntity();
            history1.setHistoryId(UUID.randomUUID());
            history1.setUserId(userId);
            history1.setType(PointHistoryType.GAIN);
            history1.setAmount(10);
            history1.setDescription("ルール達成");

            PointHistoryEntity history2 = new PointHistoryEntity();
            history2.setHistoryId(UUID.randomUUID());
            history2.setUserId(userId);
            history2.setType(PointHistoryType.SPEND);
            history2.setAmount(50);
            history2.setDescription("報酬と交換");

            List<PointHistoryEntity> historyList = Arrays.asList(history1, history2);

            when(pointHistoryRepository.findByUserIdOrderByCreatedAtDesc(userId)).thenReturn(historyList);

            // when
            List<PointHistoryResponseDto> result = pointService.getHistoryByUserId(userId);

            // then
            assertThat(result).hasSize(2);
            assertThat(result.get(0).getDescription()).isEqualTo("ルール達成");
            assertThat(result.get(0).getType()).isEqualTo(PointHistoryType.GAIN);
            assertThat(result.get(0).getAmount()).isEqualTo(10);
            assertThat(result.get(1).getDescription()).isEqualTo("報酬と交換");
            assertThat(result.get(1).getType()).isEqualTo(PointHistoryType.SPEND);
            assertThat(result.get(1).getAmount()).isEqualTo(50);
        }

        @Test
        @DisplayName("正常系: 履歴が存在しない場合、空のリストが返される")
        void getHistoryByUserId_returnsEmptyList_whenNoHistory() {
            // given
            UUID userId = UUID.randomUUID();
            when(pointHistoryRepository.findByUserIdOrderByCreatedAtDesc(userId)).thenReturn(Collections.emptyList());

            // when
            List<PointHistoryResponseDto> result = pointService.getHistoryByUserId(userId);

            // then
            assertThat(result).isNotNull();
            assertThat(result).isEmpty();
        }
    }
}
