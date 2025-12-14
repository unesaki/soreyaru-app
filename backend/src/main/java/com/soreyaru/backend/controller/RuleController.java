package com.soreyaru.backend.controller;

import com.soreyaru.backend.dto.requestdto.RuleRequestDto;
import com.soreyaru.backend.dto.requestdto.RuleUpdateRequestDto;
import com.soreyaru.backend.dto.responsedto.RuleResponseDto;
import com.soreyaru.backend.service.RuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rules")
@RequiredArgsConstructor
public class RuleController {

    private final RuleService ruleService;

    /**
     * ルール新規登録API (POST /api/v1/rules)
     */
    @PostMapping
    public ResponseEntity<RuleResponseDto> createRule(
            @RequestBody @Validated RuleRequestDto requestDto,
            Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        RuleResponseDto createdRule = ruleService.createRule(userId, requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdRule);
    }

    /**
     * ルール一覧取得API (GET /api/v1/rules)
     */
    @GetMapping
    public ResponseEntity<List<RuleResponseDto>> getRules(Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        List<RuleResponseDto> rules = ruleService.getRulesByUserId(userId);
        return ResponseEntity.ok(rules);
    }

    /**
     * ルール単体取得API (GET /api/v1/rules/{ruleId})
     */
    @GetMapping("/{ruleId}")
    public ResponseEntity<RuleResponseDto> getRuleDetail(
            @PathVariable UUID ruleId,
            Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        RuleResponseDto rule = ruleService.getRuleDetail(userId, ruleId);
        return ResponseEntity.ok(rule);
    }

    /**
     * ルール更新API (PUT /api/v1/rules/{ruleId})
     */
    @PatchMapping("/{ruleId}")
    public ResponseEntity<RuleResponseDto> updateRule(
            @PathVariable UUID ruleId,
            @RequestBody @Validated RuleUpdateRequestDto requestDto,
            Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        RuleResponseDto updatedRule = ruleService.updateRule(userId, ruleId, requestDto);
        return ResponseEntity.ok(updatedRule);
    }

    /**
     * ルール削除API (DELETE /api/v1/rules/{ruleId})
     */
    @DeleteMapping("/{ruleId}")
    public ResponseEntity<Void> deleteRule(
            @PathVariable UUID ruleId,
            Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        ruleService.deleteRule(userId, ruleId);
        return ResponseEntity.noContent().build();
    }
}
