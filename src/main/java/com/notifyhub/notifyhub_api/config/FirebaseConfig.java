package com.notifyhub.notifyhub_api.config;

import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;

@Slf4j
@Configuration
public class FirebaseConfig {

    private static final String SERVICE_ACCOUNT_PATH = "firebase-service-account.json";

    @PostConstruct
    public void initFirebase() throws IOException {
        if (!FirebaseApp.getApps().isEmpty()) {
            return;
        }
        ClassPathResource resource = new ClassPathResource(SERVICE_ACCOUNT_PATH);
        if (!resource.exists()) {
            log.warn("[Firebase] Service account '{}' not found on classpath; push disabled", SERVICE_ACCOUNT_PATH);
            return;
        }
        NetHttpTransport transport = new NetHttpTransport();
        try (InputStream serviceAccount = resource.getInputStream()) {
            GoogleCredentials credentials = GoogleCredentials.fromStream(serviceAccount, () -> transport);
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(credentials)
                    .setHttpTransport(transport)
                    .build();
            FirebaseApp.initializeApp(options);
            log.info("[Firebase] Initialized FirebaseApp");
        }
    }
}
