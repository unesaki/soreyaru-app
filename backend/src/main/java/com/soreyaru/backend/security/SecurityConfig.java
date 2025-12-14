package com.soreyaru.backend.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final TokenAuthenticationFilter tokenAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // APIサーバーなのでCSRFは無効化
                .csrf(csrf -> csrf.disable())
                // セッション管理をステートレスに
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // HTTPリクエストに対する認可設定
                .authorizeHttpRequests(auth -> auth
                        // ユーザー同期APIは、新規登録のために認証なしで許可
                        .requestMatchers(HttpMethod.POST, "/api/v1/users/sync").permitAll()

                        // 【管理者専用】ユーザー一覧取得APIは 'ADMIN' ロールが必要
                        .requestMatchers(HttpMethod.GET, "/api/v1/users").hasRole("ADMIN")

                        // 上記以外のすべてのリクエストは認証が必要
                        .anyRequest().authenticated()
                )
                // 作成したカスタムフィルターを、ユーザー名・パスワード認証フィルターの前に登録
                .addFilterBefore(tokenAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
