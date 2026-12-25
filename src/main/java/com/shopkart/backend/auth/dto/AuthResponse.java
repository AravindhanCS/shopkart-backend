package com.shopkart.backend.auth.dto;

import com.shopkart.backend.user.Role;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {

    private String token;
    private String refreshToken;
    private Long id;
    private String email;
    private String fullName;
    private Role role;
}
