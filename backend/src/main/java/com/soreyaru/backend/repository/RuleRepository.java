package com.soreyaru.backend.repository;

import com.soreyaru.backend.entity.RuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface RuleRepository extends JpaRepository<RuleEntity, UUID> {

    // 特定のユーザが所有する、有効なルールのみを取得
    List<RuleEntity> findByUserIdAndIsActiveTrue(UUID userId);
    
    // 非アクティブなものを含む、全てのルールを取得
    List<RuleEntity> findByUserId(UUID userId);
}
