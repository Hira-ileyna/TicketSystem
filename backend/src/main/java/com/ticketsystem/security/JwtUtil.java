package com.ticketsystem.security;

import com.ticketsystem.config.JwtProperties;
import com.ticketsystem.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * EN: Responsible for generating and validating JWT tokens. The token embeds the user's
 *     id, role and companyId (tenant id) as custom claims - this is the core mechanism
 *     that lets the security filter resolve "which tenant is this request for" statelessly.
 * TR: JWT token'ları üretmek ve doğrulamaktan sorumludur. Token; kullanıcının id, role ve
 *     companyId (kiracı id) bilgisini özel claim olarak içerir - bu, security filter'ın
 *     "bu istek hangi kiracıya ait" sorusunu stateless şekilde çözmesini sağlayan çekirdek mekanizmadır.
 */
@Component
@RequiredArgsConstructor
public class JwtUtil {

    private final JwtProperties jwtProperties;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(User user) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + jwtProperties.getExpirationMs());

        return Jwts.builder()
                .subject(user.getEmail())
                .claim("userId", user.getId())
                .claim("role", user.getRole().name())
                // EN: companyId can be null for SUPER_ADMIN - handled downstream
                // TR: companyId, SUPER_ADMIN için null olabilir - sonraki katmanlarda ele alınır
                .claim("companyId", user.getCompanyId())
                .claim("fullName", user.getFullName())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    public Long extractCompanyId(String token) {
        Object companyId = extractAllClaims(token).get("companyId");
        return companyId != null ? Long.valueOf(companyId.toString()) : null;
    }

    public String extractRole(String token) {
        return extractAllClaims(token).get("role", String.class);
    }

    public boolean isTokenValid(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return claims.getExpiration().after(new Date());
        } catch (Exception e) {
            return false;
        }
    }
}
