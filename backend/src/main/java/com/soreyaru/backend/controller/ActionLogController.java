package com.soreyaru.backend.controller;

import com.soreyaru.backend.dto.requestdto.ActionLogRequestDto;
import com.soreyaru.backend.dto.responsedto.ActionLogCancellationResponseDto;
import com.soreyaru.backend.dto.responsedto.ActionLogDetailDto;
import com.soreyaru.backend.dto.responsedto.ActionLogResponseDto;
import com.soreyaru.backend.service.ActionLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/logs")
@RequiredArgsConstructor
public class ActionLogController {

    private final ActionLogService actionLogService;

    @PostMapping
    public ResponseEntity<ActionLogResponseDto> recordAction(
            @RequestBody @Validated ActionLogRequestDto requestDto,
            Principal principal) {

        UUID userId = UUID.fromString(principal.getName());
        ActionLogResponseDto responseDto = actionLogService.recordActionAndCalculatePoints(userId, requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @GetMapping
    public ResponseEntity<Page<ActionLogDetailDto>> getActionLogs(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            Pageable pageable,
            Principal principal) {

        UUID userId = UUID.fromString(principal.getName());
        Page<ActionLogDetailDto> responseDto = actionLogService.getActionLogs(userId, from, to, pageable);
        return ResponseEntity.ok(responseDto);
    }

    @PostMapping("/{logId}/cancel")
    public ResponseEntity<ActionLogCancellationResponseDto> cancelActionLog(
            @PathVariable UUID logId,
            Principal principal) {

        UUID userId = UUID.fromString(principal.getName());
        ActionLogCancellationResponseDto responseDto = actionLogService.cancelAction(userId, logId);
        return ResponseEntity.ok(responseDto);
    }
}
