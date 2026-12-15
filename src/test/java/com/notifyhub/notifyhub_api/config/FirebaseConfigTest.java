package com.notifyhub.notifyhub_api.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class FirebaseConfigTest {

    @Test
    void resolvesConfiguredFilesystemPathFirst(@TempDir Path tempDir) throws IOException {
        Path credentialsFile = tempDir.resolve("custom-firebase.json");
        Files.writeString(credentialsFile, "{}");

        FirebaseConfig config = new FirebaseConfig(credentialsFile.toString());
        Resource resolved = config.resolveCredentialsResource();

        assertNotNull(resolved);
        assertEquals(
                credentialsFile.toAbsolutePath().normalize(),
                resolved.getFile().toPath().toAbsolutePath().normalize()
        );
    }

    @Test
    void skipsMissingConfiguredPathSafely(@TempDir Path tempDir) throws IOException {
        Path missingFile = tempDir.resolve("missing.json");
        FirebaseConfig config = new FirebaseConfig(missingFile.toString());

        Resource resolved = config.resolveCredentialsResource();
        if (resolved == null) {
            assertDoesNotThrow(config::initFirebase);
        } else {
            assertNotEquals(
                    missingFile.toAbsolutePath().normalize(),
                    resolved.getFile().toPath().toAbsolutePath().normalize()
            );
        }
    }
}
