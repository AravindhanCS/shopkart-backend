package com.shopkart.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import com.shopkart.backend.user.User;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${application.security.jwt.secret-key}")
    private String secretKey;

    @Value("${application.security.jwt.expiration}")
    private long jwtExpiration;

    /**
     * Generate a JWT token for the given user.
     * The token contains the user's id (as "subject") and expiry time.
     */
    public String generateToken(User user) {
        return Jwts.builder()
                .subject(String.valueOf(user.getId())) // user id
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSigningKey()) // sign with our secret key
                .compact();
    }

    /**
     * Extract the user id (subject) from a JWT token.
     */
    public Long extractUserId(String token) {
        return Long.parseLong(extractClaim(token, Claims::getSubject));
    }

    /**
     * Check if a token is valid:
     * 1. The user id in the token matches the Userid in db
     * 2. The token has not expired
     */
    public boolean isTokenValid(String token, User user) {
        final Long userId = extractUserId(token);
        return userId.equals(user.getId()) && !isTokenExpired(token);
    }

    // ── Private helper methods ──

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Generic method to extract any claim from a token.
     * A "claim" is a key-value pair inside the JWT payload.
     */
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey()) // verify the signature
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Convert the hex secret key string into a cryptographic SecretKey object.
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}