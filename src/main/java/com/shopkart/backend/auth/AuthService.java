package com.shopkart.backend.auth;

import com.shopkart.backend.auth.dto.AuthResponse;
import com.shopkart.backend.auth.dto.LoginRequest;
import com.shopkart.backend.auth.dto.RegisterRequest;
import com.shopkart.backend.common.exception.DuplicateResourceException;
import com.shopkart.backend.common.exception.ResourceNotFoundException;
import com.shopkart.backend.security.JwtService;
import com.shopkart.backend.user.Role;
import com.shopkart.backend.user.User;
import com.shopkart.backend.user.UserRepository;
import com.shopkart.backend.user.UserStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shopkart.backend.auth.dto.RefreshTokenRequest;

@Service
@RequiredArgsConstructor
public class AuthService {

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtService jwtService;
        private final AuthenticationManager authenticationManager;
        private final RefreshTokenService refreshTokenService;

        @Transactional
        public AuthResponse register(RegisterRequest request) {
                if (userRepository.existsByEmail(request.getEmail())) {
                        throw new DuplicateResourceException("User already exists with email: " + request.getEmail());
                }

                

                User user = User.builder()
                                .fullName(request.getFullName())
                                .email(request.getEmail())
                                .password(passwordEncoder.encode(request.getPassword()))
                                .role(Role.CUSTOMER)
                                .status(UserStatus.ACTIVE)
                                .build();

                User savedUser = userRepository.save(user);
                String accessToken = jwtService.generateToken(savedUser);
                RefreshToken refreshToken = refreshTokenService.createRefreshToken(savedUser);

                return buildAuthResponse(savedUser, accessToken, refreshToken.getToken());
        }

        public AuthResponse login(LoginRequest request) {
                authenticationManager.authenticate(
                                new UsernamePasswordAuthenticationToken(
                                                request.getEmail(),
                                                request.getPassword()));

                User user = userRepository.findByEmail(request.getEmail())
                                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND",
                                                "User not found with email: " + request.getEmail()));

                String accessToken = jwtService.generateToken(user);

                RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

                return buildAuthResponse(user, accessToken, refreshToken.getToken()); 
        }

        @Transactional
        public AuthResponse refreshToken(RefreshTokenRequest request) {
                RefreshToken refreshToken = refreshTokenService.verifyRefreshToken(request.getRefreshToken());
                User user = refreshToken.getUser();
                String newAccessToken = jwtService.generateToken(user);
                return buildAuthResponse(user, newAccessToken, refreshToken.getToken());
        }

        @Transactional
        public void logout(RefreshTokenRequest request) {
                refreshTokenService.revokeRefreshToken(request.getRefreshToken());
        }

        private AuthResponse buildAuthResponse(User user, String accessToken, String refreshToken) {
                return AuthResponse.builder()
                                .token(accessToken)
                                .refreshToken(refreshToken)
                                .id(user.getId())
                                .email(user.getEmail())
                                .fullName(user.getFullName())
                                .role(user.getRole())
                                .build();
        }
}
