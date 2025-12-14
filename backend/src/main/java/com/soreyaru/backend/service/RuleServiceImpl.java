package com.soreyaru.backend.service;

import com.soreyaru.backend.dto.requestdto.RuleRequestDto;
import com.soreyaru.backend.dto.requestdto.RuleUpdateRequestDto;
import com.soreyaru.backend.dto.responsedto.RuleResponseDto;
import com.soreyaru.backend.entity.RuleEntity;
import com.soreyaru.backend.exception.ForbiddenException;
import com.soreyaru.backend.exception.ResourceNotFoundException;
import com.soreyaru.backend.repository.RuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class RuleServiceImpl implements RuleService {

    private final RuleRepository ruleRepository;

    @Override
    public RuleResponseDto createRule(UUID userId, RuleRequestDto dto) {
        RuleEntity newRule = new RuleEntity();
        newRule.setUserId(userId);
        newRule.setTitle(dto.getTitle());
        newRule.setTriggerCondition(dto.getTriggerCondition());
        newRule.setActionTask(dto.getActionTask());
        newRule.setPointsReward(dto.getPointsReward());
        newRule.setIsActive(true); // 新規作成時は常に有効

        RuleEntity savedRule = ruleRepository.save(newRule);
        return RuleResponseDto.fromEntity(savedRule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RuleResponseDto> getRulesByUserId(UUID userId) {
        return ruleRepository.findByUserId(userId).stream()
                .map(RuleResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public RuleResponseDto getRuleDetail(UUID userId, UUID ruleId) {
        RuleEntity rule = findRuleByIdOrThrow(ruleId);
        checkRuleOwner(userId, rule);
        return RuleResponseDto.fromEntity(rule);
    }

    @Override
    public RuleResponseDto updateRule(UUID userId, UUID ruleId, RuleUpdateRequestDto dto) {
        RuleEntity rule = findRuleByIdOrThrow(ruleId);
        checkRuleOwner(userId, rule);

        // PATCHロジック: nullでないフィールドのみ更新
        if (StringUtils.hasText(dto.getTitle())) {
            rule.setTitle(dto.getTitle());
        }
        if (StringUtils.hasText(dto.getTriggerCondition())) {
            rule.setTriggerCondition(dto.getTriggerCondition());
        }
        if (StringUtils.hasText(dto.getActionTask())) {
            rule.setActionTask(dto.getActionTask());
        }
        if (dto.getPointsReward() != null) {
            rule.setPointsReward(dto.getPointsReward());
        }
        if (dto.getIsActive() != null) {
            rule.setIsActive(dto.getIsActive());
        }

        RuleEntity updatedRule = ruleRepository.save(rule);
        return RuleResponseDto.fromEntity(updatedRule);
    }

    @Override
    public void deleteRule(UUID userId, UUID ruleId) {
        RuleEntity rule = findRuleByIdOrThrow(ruleId);
        checkRuleOwner(userId, rule);

        // 設計に基づき、isActiveをfalseに更新（論理削除）
        rule.setIsActive(false);
        ruleRepository.save(rule);
    }

    /**
     * ruleIdでルールを検索し、存在しない場合は例外をスローします。
     */
    private RuleEntity findRuleByIdOrThrow(UUID ruleId) {
        return ruleRepository.findById(ruleId)
                .orElseThrow(() -> new ResourceNotFoundException("指定されたルールが見つかりません。 ruleId: " + ruleId));
    }

    /**
     * ルールの所有者と操作者が一致するか検証し、一致しない場合は例外をスローします。
     */
    private void checkRuleOwner(UUID userId, RuleEntity rule) {
        if (!rule.getUserId().equals(userId)) {
            throw new ForbiddenException("他ユーザーのルールを操作することはできません。");
        }
    }
}
