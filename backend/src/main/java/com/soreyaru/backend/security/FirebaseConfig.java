package com.soreyaru.backend.security;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

@Configuration
@Profile("production") // 本番環境用のプロファイル
public class FirebaseConfig {

    @Bean
    public FirebaseApp firebaseApp() throws IOException {
        ClassPathResource resource = new ClassPathResource("firebase-service-account.json");
        if (!resource.exists()) {
            throw new RuntimeException("Firebase service account key file not found. Please put 'firebase-service-account.json' in 'src/main/resources'");
        }

        InputStream serviceAccount = resource.getInputStream();

        FirebaseOptions options = FirebaseOptions.builder()
                .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                .build();

        return FirebaseApp.initializeApp(options);
    }
}

/**
 * 本番用のFirebaseService実装。
 */
@Service
@Profile("production")
class FirebaseServiceImpl implements FirebaseService {

    @Override
    public Optional<VerifiedToken> verifyToken(String idToken) {
        try {
            FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(idToken);
            return Optional.of(new VerifiedToken(decodedToken.getUid(), decodedToken.getEmail()));
        } catch (Exception e) {
            // トークンが無効な場合はログを出力するなどしても良い
            return Optional.empty();
        }
    }
}
