package com.soreyaru.backend.security;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 開発用のFirebaseServiceダミー実装。
 * 'firebase-service-account.json' がない環境でもアプリケーションを起動させるため。
 */
@Service
@Profile("default") // Active profileが未設定の場合に有効
public class DummyFirebaseServiceImpl implements FirebaseService {

    @Override
    public Optional<VerifiedToken> verifyToken(String idToken) {
        // 開発用のダミーロジック
        // "admin-token" という文字列なら管理者ユーザーのUIDとemailを返す
        if ("admin-token".equals(idToken)) {
            return Optional.of(new VerifiedToken("admin-firebase-uid", "admin@soreyaru.com"));
        }
        // "user-token" という文字列なら一般ユーザーのUIDとemailを返す
        if ("user-token".equals(idToken)) {
            return Optional.of(new VerifiedToken("user-firebase-uid", "user@soreyaru.com"));
        }
        // それ以外は無効なトークンとして扱う
        return Optional.empty();
    }
}
