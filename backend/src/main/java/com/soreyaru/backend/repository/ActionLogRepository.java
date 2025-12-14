package com.soreyaru.backend.repository;

import com.soreyaru.backend.entity.ActionLogEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

@Repository
public interface ActionLogRepository extends JpaRepository<ActionLogEntity, UUID> {

    /**
     * ユーザーIDと期間に基づき、アクションログを作成日時の降順でページネーション形式で取得します。
     *
     * @param userId    ユーザーID
     * @param start     検索開始日時
     * @param end       検索終了日時
     * @param pageable  ページネーション情報
     * @return アクションログのページ
     */
    Page<ActionLogEntity> findByUserIdAndCreatedAtBetweenOrderByCreatedAtDesc(UUID userId, Instant start, Instant end, Pageable pageable);
}
