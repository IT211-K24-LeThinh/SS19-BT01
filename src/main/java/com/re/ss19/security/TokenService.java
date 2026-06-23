package com.re.ss19.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class TokenService {
    private final String SECRET_KEY = "superSecretKey";
    private final long ACCESS_TOKEN_EXP_MS = TimeUnit.MINUTES.toMillis(15);
    private final SecretKey key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));

    public String generateAccessToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + ACCESS_TOKEN_EXP_MS);
        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            System.out.println("Token validation failed: " + e.getMessage());
            return false;
        }
    }

    public long getExpirationMs() {
        return ACCESS_TOKEN_EXP_MS;
    }

    public static void main(String[] args) throws InterruptedException {
        TokenService service = new TokenService();
        long expMs = service.getExpirationMs();
        long expMinutes = TimeUnit.MILLISECONDS.toMinutes(expMs);
        System.out.println("ACCESS_TOKEN_EXPIRATION (ms): " + expMs);
        System.out.println("ACCESS_TOKEN_EXPIRATION (minutes): " + expMinutes);

        String username = "testUser";
        String token = service.generateAccessToken(username);
        System.out.println("Generated Token: " + token);
        System.out.println("Token valid immediately: " + service.validateToken(token));

        Thread.sleep(1000);
        System.out.println("Token valid after 1s: " + service.validateToken(token));

        System.out.println("Token will expire after ~" + expMinutes + " minutes from creation.");
        System.out.println("Demo complete - token expiration time correctly set to 15 minutes.");
    }
}
