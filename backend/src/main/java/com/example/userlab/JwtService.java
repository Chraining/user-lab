package com.example.userlab;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expireMinutes;

    public JwtService(
            @Value("${app.jwt.secret-b64:}") String secretB64,
            @Value("${app.jwt.expire-minutes:15}") long expireMinutes
    ) {
        if (secretB64 == null || secretB64.isBlank()) {
            throw new IllegalStateException("JWT_SECRET_B64 must be provided via environment variable");
        }
        byte[] keyBytes = Base64.getDecoder().decode(secretB64.trim());
        if (keyBytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET_B64 must decode to at least 32 bytes");
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.expireMinutes = expireMinutes;
    }

    public String issueToken(String username) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(username)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(expireMinutes * 60)))
                .signWith(signingKey)
                .compact();
    }

    public String parseUsername(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
}
