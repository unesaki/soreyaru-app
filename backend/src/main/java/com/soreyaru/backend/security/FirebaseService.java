package com.soreyaru.backend.security;

import java.util.Optional;

/**
 * Firebaseの認証サービスを抽象化するインターフェース。
 * プロファイルによって本番実装と開発用ダミー実装を切り替える。
 */
public interface FirebaseService {

    /**
     * 認証サービスからの検証済みトークン情報を保持するレコード。
     * @param uid 認証サービスにおける一意なID
     * @param email ユーザーのメールアドレス
     */
    record VerifiedToken(String uid, String email) {}

    /**
     * IDトークンを検証し、VerifiedTokenを返す。
     * @param idToken クライアントから送られたIDトークン
     * @return 検証済みのトークン情報 (Optional)
     */
    Optional<VerifiedToken> verifyToken(String idToken);
}
