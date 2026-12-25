package com.shopkart.backend.auth;

import com.shopkart.backend.common.exception.InvalidTokenException;
import com.shopkart.backend.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor 
@Transactional(readOnly = true)
public class RefreshTokenService {

    final private RefreshTokenRepository refreshTokenRepository;

    @Value("${application.security.jwt.refresh-expiration}")
    private long refreshExpirationMs;

    @Transactional 
    public RefreshToken createRefreshToken(User user){
        RefreshToken refreshToken = RefreshToken.builder()
            .user(user)
            .token(UUID.randomUUID().toString())
            .expiryDate(Instant.now().plusMillis(refreshExpirationMs))
            .revoked(false)
            .build();
        
        return refreshTokenRepository.save(refreshToken);
    }

    @Transactional
    public RefreshToken verifyRefreshToken(String token){
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token).orElseThrow(() -> new InvalidTokenException("Invalid Refresh Token!"));
        if(refreshToken.isRevoked()){
            throw new InvalidTokenException("Refresh token has been revoked");
        }
        if(refreshToken.getExpiryDate().isBefore(Instant.now())){
            throw new InvalidTokenException("Refresh token has been expired. Please login again");
        }
        if(!refreshToken.getUser().isEnabled()){
            throw new InvalidTokenException("Account is inactive. Please contact support.");
        }
        return refreshToken;
    }

    @Transactional
    public void revokeRefreshToken(String token){
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token).orElseThrow(()-> new InvalidTokenException("Invalid refresh token"));
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
    }
}
