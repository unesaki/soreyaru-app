package com.soreyaru.backend.service;

import com.soreyaru.backend.dto.requestdto.UserSyncRequestDto;
import com.soreyaru.backend.dto.requestdto.UserUpdateRequestDto;
import com.soreyaru.backend.dto.responsedto.UserMeResponseDto;
import com.soreyaru.backend.dto.responsedto.UserSyncResponseDto;
import lombok.AllArgsConstructor;
import lombok.Getter;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface UserService {

    /**
     * syncUserメソッドの結果を保持する内部クラス。
     * DTOと、新規作成されたかどうかを示すフラグを持つ。
     */
    @Getter
    @AllArgsConstructor
    class UserSyncResult {
        private final UserSyncResponseDto dto;
        private final boolean isCreated;
    }

    /**
     * 外部認証IDに基づきユーザー情報を同期（登録または更新）します。
     */
    UserSyncResult syncUser(UserSyncRequestDto dto);

    /**
     * 認証済みユーザーの詳細情報を取得します。
     */
    UserMeResponseDto getUserDetail(UUID userId);

    /**
     * 論理削除されていない全てのユーザーをページネーション形式で取得します。（管理者向け）
     */
    Page<UserMeResponseDto> getAllUsers(Pageable pageable);

    /**
     * ユーザーのプロフィール情報（表示名、メールアドレス）を部分更新します。
     */
    UserMeResponseDto updateProfile(UUID userId, UserUpdateRequestDto dto);

    /**
     * ユーザーアカウントを論理削除します。
     */
    void deleteAccount(UUID userId);
}
