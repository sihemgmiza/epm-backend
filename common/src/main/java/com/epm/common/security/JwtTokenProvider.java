package com.epm.common.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.*;

@Component
@Slf4j
public class JwtTokenProvider {

    @Value("${epm.security.jwt.secret:defaultSecretKeyForDevelopmentPurposesOnly1234567890}")
    private String jwtSecret;

    @Value("${epm.security.jwt.expiration-minutes:60}")
    private int jwtExpirationMinutes;

    @Value("${epm.security.jwt.refresh-expiration-days:7}")
    private int refreshExpirationDays;

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(
            Base64.getEncoder().encodeToString(jwtSecret.getBytes())
        );
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateAccessToken(UserPrincipal user) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMinutes * 60 * 1000L);

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getUserId().toString());
        claims.put("employeeId", user.getEmployeeId().toString());
        claims.put("email", user.getEmail());
        claims.put("firstName", user.getFirstName());
        claims.put("lastName", user.getLastName());
        claims.put("roles", user.getRoles());
        claims.put("permissions", user.getPermissions());

        return Jwts.builder()
            .subject(user.getUsername())
            .claims(claims)
            .issuedAt(now)
            .expiration(expiryDate)
            .signWith(getSigningKey())
            .compact();
    }

    public String generateRefreshToken(UserPrincipal user) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + refreshExpirationDays * 24 * 60 * 60 * 1000L);

        return Jwts.builder()
            .subject(user.getUsername())
            .claim("userId", user.getUserId().toString())
            .claim("type", "refresh")
            .issuedAt(now)
            .expiration(expiryDate)
            .signWith(getSigningKey())
            .compact();
    }

    public String getUsernameFromToken(String token) {
        return parseToken(token).getPayload().getSubject();
    }

    @SuppressWarnings("unchecked")
    public UserPrincipal getUserPrincipalFromToken(String token) {
        Claims claims = parseToken(token).getPayload();

        return UserPrincipal.builder()
            .userId(UUID.fromString(claims.get("userId", String.class)))
            .employeeId(UUID.fromString(claims.get("employeeId", String.class)))
            .username(claims.getSubject())
            .email(claims.get("email", String.class))
            .firstName(claims.get("firstName", String.class))
            .lastName(claims.get("lastName", String.class))
            .roles(new HashSet<>((List<String>) claims.get("roles")))
            .permissions(new HashSet<>((List<String>) claims.get("permissions")))
            .build();
    }

    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }

    public boolean isRefreshToken(String token) {
        try {
            Claims claims = parseToken(token).getPayload();
            return "refresh".equals(claims.get("type"));
        } catch (Exception e) {
            return false;
        }
    }

    private Jws<Claims> parseToken(String token) {
        return Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token);
    }

    public long getExpirationMs() {
        return jwtExpirationMinutes * 60 * 1000L;
    }
}
