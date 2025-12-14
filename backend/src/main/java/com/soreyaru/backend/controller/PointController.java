package com.soreyaru.backend.controller;

import com.soreyaru.backend.dto.responsedto.PointHistoryResponseDto;
import com.soreyaru.backend.service.PointService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/points")
@RequiredArgsConstructor
public class PointController {

    private final PointService pointService;

    /**
     * ポイント履歴取得API (GET /api/v1/points/history)
     */
    @GetMapping("/history")
    public ResponseEntity<List<PointHistoryResponseDto>> getPointHistory(Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        List<PointHistoryResponseDto> history = pointService.getHistoryByUserId(userId);
        return ResponseEntity.ok(history);
    }
}
