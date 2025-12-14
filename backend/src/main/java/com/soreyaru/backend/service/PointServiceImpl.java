package com.soreyaru.backend.service;

import com.soreyaru.backend.dto.responsedto.PointHistoryResponseDto;
import com.soreyaru.backend.repository.PointHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PointServiceImpl implements PointService {

    private final PointHistoryRepository pointHistoryRepository;

    @Override
    public List<PointHistoryResponseDto> getHistoryByUserId(UUID userId) {
        return pointHistoryRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(PointHistoryResponseDto::fromEntity)
                .collect(Collectors.toList());
    }
}
