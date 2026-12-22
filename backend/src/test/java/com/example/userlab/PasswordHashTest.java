package com.example.userlab;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHashTest {

    @Test
    void generateBcryptHashFromEnv() {
        String raw = System.getenv("LAB_PASSWORD");
        Assumptions.assumeTrue(raw != null && !raw.isBlank(), "Skip in CI when LAB_PASSWORD is not set");
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = encoder.encode(raw);
        assertTrue(encoder.matches(raw, hash));
        System.out.println("BCRYPT_HASH=" + hash);
    }
}
