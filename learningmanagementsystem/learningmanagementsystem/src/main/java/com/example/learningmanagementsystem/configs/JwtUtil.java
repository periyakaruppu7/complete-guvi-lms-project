package com.example.learningmanagementsystem.configs;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {

    private final SecretKey key;
    private final long expirationSeconds;

    public JwtUtil(@Value("${jwt.secret}") String base64Secret,
                   @Value("${jwt.expiration}") long expirationSeconds) {
        System.out.println("=== JwtUtil CONSTRUCTOR CALLED ===");
        System.out.println("🔐 JWT Secret provided: " + (base64Secret != null));
        System.out.println("🔐 JWT Expiration: " + expirationSeconds);
        
        if (base64Secret == null || base64Secret.trim().isEmpty()) {
            System.out.println("❌ JWT Secret is NULL or EMPTY!");
            throw new IllegalArgumentException("JWT secret cannot be null or empty");
        }
        
        try {
            System.out.println("🔄 Decoding Base64 secret...");
            byte[] keyBytes = Decoders.BASE64.decode(base64Secret);
            System.out.println("✅ Base64 secret decoded, length: " + keyBytes.length);
            
            this.key = Keys.hmacShaKeyFor(keyBytes);
            this.expirationSeconds = expirationSeconds;
            
            System.out.println("✅ JwtUtil initialized successfully");
            System.out.println("✅ Key algorithm: " + key.getAlgorithm());
            
        } catch (Exception e) {
            System.out.println("❌ JwtUtil initialization FAILED: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public String generateToken(String username) {
        System.out.println("=== JWT TOKEN GENERATION ===");
        System.out.println("👤 Username for token: " + username);
        
        try {
            long now = System.currentTimeMillis();
            Date issuedAt = new Date(now);
            Date expiration = new Date(now + expirationSeconds * 1000L);
            
            System.out.println("🔄 Building JWT token...");
            System.out.println("⏰ Issued at: " + issuedAt);
            System.out.println("⏰ Expires at: " + expiration);
            
            String token = Jwts.builder()
                    .setSubject(username)
                    .setIssuedAt(issuedAt)
                    .setExpiration(expiration)
                    .signWith(key)
                    .compact();
            
            System.out.println("✅ JWT Token generated successfully");
            System.out.println("✅ Token length: " + token.length());
            System.out.println("✅ Token preview: " + token.substring(0, Math.min(50, token.length())) + "...");
            
            return token;
            
        } catch (Exception e) {
            System.out.println("❌ JWT Generation ERROR: " + e.getClass().getSimpleName());
            System.out.println("❌ Error message: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public boolean validateToken(String token) {
        System.out.println("=== JWT TOKEN VALIDATION ===");
        System.out.println("🔐 Token to validate: " + token.substring(0, Math.min(30, token.length())) + "...");
        
        try {
            Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token);
            System.out.println("✅ JWT Token is VALID");
            return true;
        } catch (ExpiredJwtException e) {
            System.out.println("❌ JWT Token EXPIRED");
            return false;
        } catch (JwtException | IllegalArgumentException e) {
            System.out.println("❌ JWT Token INVALID: " + e.getMessage());
            return false;
        }
    }

    public String getUsernameFromToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            String username = claims.getSubject();
            System.out.println("✅ Username extracted from JWT: " + username);
            return username;
        } catch (JwtException e) {
            System.out.println("❌ Failed to extract username from JWT: " + e.getMessage());
            throw e;
        }
    }
}