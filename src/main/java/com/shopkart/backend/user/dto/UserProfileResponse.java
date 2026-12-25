package com.shopkart.backend.user.dto;

import com.shopkart.backend.user.Role;
import com.shopkart.backend.user.UserStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
public class UserProfileResponse {

    private Long id;
    private String fullName;
    private String email;
    private Role role;
    private UserStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
