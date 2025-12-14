package com.soreyaru.backend.repository;

import com.soreyaru.backend.entity.RewardEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RewardRepository extends JpaRepository<RewardEntity, UUID> {

    /**
     * ユーザーIDに紐づく、有効なご褒美を全て取得します。
     *
     * @param userId ユーザーID
     * @return 有効なご褒美のリスト
     */
    List<RewardEntity> findByUserIdAndIsActiveTrue(UUID userId);
}
