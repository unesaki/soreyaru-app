package com.soreyaru.backend.repository;

import com.soreyaru.backend.entity.PointHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PointHistoryRepository extends JpaRepository<PointHistoryEntity, UUID> {

    /**
     * ユーザーIDに基づき、ポイント履歴を作成日時の降順で全て取得します。
     *
     * @param userId ユーザーID
     * @return ポイント履歴のリスト
     */
    List<PointHistoryEntity> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
