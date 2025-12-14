package com.soreyaru.backend.repository;

import com.soreyaru.backend.entity.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    /**
     * 外部認証プロバイダーのIDでユーザーを検索します。
     */
    Optional<UserEntity> findByAuthProviderId(String authProviderId);

    /**
     * 論理削除されていない全てのユーザーをページネーション形式で取得します。
     */
    Page<UserEntity> findAllByDeletedAtIsNull(Pageable pageable);
}
