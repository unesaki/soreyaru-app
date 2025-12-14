package com.soreyaru.backend.controller;

import com.soreyaru.backend.dto.requestdto.RewardRequestDto;
import com.soreyaru.backend.dto.responsedto.ExchangeResponseDto;
import com.soreyaru.backend.dto.responsedto.RewardResponseDto;
import com.soreyaru.backend.service.RewardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rewards")
@RequiredArgsConstructor
public class RewardController {

    private final RewardService rewardService;

    @PostMapping
    public ResponseEntity<RewardResponseDto> createReward(@RequestBody @Validated RewardRequestDto requestDto, Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        RewardResponseDto createdReward = rewardService.createReward(userId, requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdReward);
    }

    @GetMapping
    public ResponseEntity<List<RewardResponseDto>> getRewards(Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        List<RewardResponseDto> rewards = rewardService.getActiveRewardsByUserId(userId);
        return ResponseEntity.ok(rewards);
    }

    @GetMapping("/{rewardId}")
    public ResponseEntity<RewardResponseDto> getRewardDetail(@PathVariable UUID rewardId, Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        RewardResponseDto reward = rewardService.getRewardDetail(userId, rewardId);
        return ResponseEntity.ok(reward);
    }

    @PatchMapping("/{rewardId}")
    public ResponseEntity<RewardResponseDto> updateReward(@PathVariable UUID rewardId, @RequestBody @Validated RewardRequestDto requestDto, Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        RewardResponseDto updatedReward = rewardService.updateReward(userId, rewardId, requestDto);
        return ResponseEntity.ok(updatedReward);
    }

    @DeleteMapping("/{rewardId}")
    public ResponseEntity<Void> deleteReward(@PathVariable UUID rewardId, Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        rewardService.deleteReward(userId, rewardId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{rewardId}/exchange")
    public ResponseEntity<ExchangeResponseDto> exchangeReward(@PathVariable UUID rewardId, Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        ExchangeResponseDto response = rewardService.exchangeReward(userId, rewardId);
        return ResponseEntity.ok(response);
    }
}
