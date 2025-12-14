package com.soreyaru.backend.security;

import com.soreyaru.backend.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TokenAuthenticationFilter extends OncePerRequestFilter {

    private final FirebaseService firebaseService;
    private final UserRepository userRepository;

    // TODO: 管理者ユーザーの判定ロジックは、より堅牢な方法（DBに専用ロールを持つなど）を検討
    private static final String ADMIN_EMAIL = "admin@soreyaru.com";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String token = resolveToken(request);

        if (token != null) {
            firebaseService.verifyToken(token).ifPresent(verifiedToken -> {
                String firebaseUid = verifiedToken.uid();

                // DBからユーザーを検索して内部的なUUIDを取得
                userRepository.findByAuthProviderId(firebaseUid).ifPresent(user -> {

                    // ★【修正点】論理削除済みのユーザーは認証しない
                    if (user.getDeletedAt() != null) {
                        return; // このリクエストでの認証処理を中断
                    }
                    
                    List<GrantedAuthority> authorities = new ArrayList<>();
                    authorities.add(new SimpleGrantedAuthority("ROLE_USER"));

                    // 特定のメールアドレスで管理者権限を付与
                    if (ADMIN_EMAIL.equals(user.getEmail())) {
                        authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
                    }

                    // Principalとして内部DBのuserId(UUID)の文字列をセット
                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(user.getUserId().toString(), null, authorities);

                    SecurityContextHolder.getContext().setAuthentication(auth);
                });
            });
        }
        filterChain.doFilter(request, response);
    }

    /**
     * リクエストヘッダーから "Bearer " トークンを解決する
     */
    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
