package com.notifyhub.notifyhub_api.config;

import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Configuration
public class FirebaseConfig {

    private static final String DEFAULT_FILENAME = "firebase-service-account.json";
    private static final String RENDER_SECRET_PATH = "/etc/secrets/" + DEFAULT_FILENAME;

    private final String configuredCredentialsPath;

    public FirebaseConfig(
            @Value("${app.firebase.credentials-path:}") String configuredCredentialsPath
    ) {
        this.configuredCredentialsPath = configuredCredentialsPath;
    }

    @PostConstruct
    public void initFirebase() throws IOException {
        if (!FirebaseApp.getApps().isEmpty()) {
            return;
        }
        Resource resource = resolveCredentialsResource();
        if (resource == null) {
            log.warn("[Firebase] Service account '{}' not found on filesystem or classpath; push disabled",
                    DEFAULT_FILENAME);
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
            log.info("[Firebase] Initialized FirebaseApp from {}", resource.getDescription());
        }
    }

    Resource resolveCredentialsResource() {
        List<Resource> candidates = new ArrayList<>();
        if (configuredCredentialsPath != null && !configuredCredentialsPath.isBlank()) {
            String trimmed = configuredCredentialsPath.trim();
            if (trimmed.startsWith("classpath:")) {
                candidates.add(new ClassPathResource(trimmed.substring("classpath:".length())));
            } else {
                candidates.add(new FileSystemResource(trimmed));
            }
        }
        candidates.add(new FileSystemResource(RENDER_SECRET_PATH));
        candidates.add(new FileSystemResource(DEFAULT_FILENAME));
        candidates.add(new ClassPathResource(DEFAULT_FILENAME));

        for (Resource candidate : candidates) {
            if (candidate.exists() && candidate.isReadable()) {
                return candidate;
            }
        }
        return null;
    }
}
