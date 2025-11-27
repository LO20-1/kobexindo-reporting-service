package io.lacak.kobexindoreportingservice.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.lacak.kobexindoreportingservice.config.JWTConfiguration;
import io.lacak.kobexindoreportingservice.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

@Component
@Slf4j
@RequiredArgsConstructor
public class JWTUtils {
    private final JWTConfiguration jwtConfiguration;

    public String generateToken(User user) {
        return createToken(Map.of("type", "Bearer", "email", user.getEmail(), "id", user.getId()),
            user);
    }

    private String createToken(Map<String, Object> claims, User user) {
        return Jwts.builder().claims().add(claims).subject(user.getEmail())
            .issuer("https://abc.xyz/auth").issuedAt(new Date(System.currentTimeMillis()))
//            .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
            .and()
            .signWith(getSecretKey()).compact();
    }

    public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public void validateToken(String token) {
        this.extractEmail(token);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser().verifyWith(getSecretKey()).build().parseSignedClaims(token)
            .getPayload();
    }

    private SecretKey getSecretKey() {
        SecretKey key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtConfiguration.getSecret()));
        return key;
    }
}
