package ku.restaurant.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import jakarta.annotation.PostConstruct;

import javax.crypto.SecretKey;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    @Value("${jwt.idle-timeout:900000}")
    private long idleTimeout;

    private SecretKey key;

    private record TokenSession(
            long expiresAt,
            long lastActivity
    ) {}

    private final Map<String, TokenSession> tokenStore =
            new ConcurrentHashMap<>();

    @PostConstruct
    void init() {
        key = Keys.hmacShaKeyFor(
                Base64.getDecoder().decode(secret)
        );
    }

    public String generateToken(String username) {

        long now = System.currentTimeMillis();

        tokenStore.entrySet().removeIf(e ->
                e.getValue().expiresAt() <= now
                        || now - e.getValue().lastActivity() >= idleTimeout
        );

        String id = UUID.randomUUID().toString();

        String token = Jwts.builder()
                .id(id)
                .subject(username)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expiration))
                .signWith(key, Jwts.SIG.HS256)
                .compact();

        tokenStore.put(
                id,
                new TokenSession(now + expiration, now)
        );

        return token;
    }

    private Claims parseClaims(String token) {

        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private Claims claims(String token) {

        Claims c = parseClaims(token);

        if (c.getId() == null) {
            throw new JwtException("Missing token ID");
        }

        TokenSession session = tokenStore.computeIfPresent(
                c.getId(),
                (id, old) -> {

                    long now = System.currentTimeMillis();

                    if (now >= old.expiresAt()
                            || now - old.lastActivity() >= idleTimeout) {
                        return null;
                    }

                    return new TokenSession(
                            old.expiresAt(),
                            now
                    );
                }
        );

        if (session == null) {
            throw new JwtException(
                    "Inactive or expired session"
            );
        }

        return c;
    }

    public String getUsernameFromToken(String token) {
        return claims(token).getSubject();
    }

    public boolean validateJwtToken(String token) {
        claims(token);
        return true;
    }

    public void invalidateToken(String token) {

        Claims c = parseClaims(token);

        if (c.getId() != null) {
            tokenStore.remove(c.getId());
        }
    }
}