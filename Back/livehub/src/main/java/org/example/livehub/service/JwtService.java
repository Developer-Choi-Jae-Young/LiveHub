package org.example.livehub.service;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.example.livehub.constants.AppConstants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Slf4j
@Component
public class JwtService {
    private Key key;

    public JwtService(@Value("${spring.jwt.secret}") String secret) {
        byte[] byteSecretKey = Decoders.BASE64.decode(secret);
        this.key = Keys.hmacShaKeyFor(byteSecretKey);
    }

    public String getUserId(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody().get("userId", String.class);
    }

    public long getId(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody().get("id", Integer.class);
    }

    public String getName(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody().get("name", String.class);
    }

    public String getRole(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody().get("role", String.class);
    }

    public Boolean isExpired(String token) {
        try {
            Date expiration = Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody().getExpiration();
            boolean isExpired = expiration.before(new Date());
            if (isExpired) {
                log.debug("Token has expired at: {}", expiration);
            }
            return isExpired;
        } catch (ExpiredJwtException e) {
            log.debug("Token has expired: {}", e.getMessage());
            return true; // 만료된 토큰은 true 반환
        } catch (Exception e) {
            log.warn("Error parsing token: {}", e.getMessage());
            return true; // 다른 예외가 발생하면 true 반환 (예를 들어 토큰이 잘못된 경우)
        }
    }

    public String createAccessToken(String userId, long id, String name, String role) {
        return createToken(userId, id, name, role, AppConstants.TimeConstants.ONE_HOUR_MS);
    }

    public String createRefreshToken(String userId, long id, String name, String role) {
        return createToken(userId, id, name, role, AppConstants.TimeConstants.SEVEN_DAYS_MS);
    }
    
    private String createToken(String userId, long id, String name, String role, Long expiredMs) {
        Claims claims = Jwts.claims();
        claims.put("userId", userId);
        claims.put("id", id);
        claims.put("name", name);
        claims.put("role", role);

        long now = System.currentTimeMillis();
        Date issuedAt = new Date(now);
        Date expiration = new Date(now + expiredMs);

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(issuedAt)
                .setExpiration(expiration)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }
}
