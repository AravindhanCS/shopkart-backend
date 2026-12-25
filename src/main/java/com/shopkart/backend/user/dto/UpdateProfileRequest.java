package com.shopkart.backend.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor 
@AllArgsConstructor
@Builder
public class UpdateProfileRequest {
    
    @NotBlank(message="Full name is required")
    @Size(max = 100, message="Full name should not exceed 100 characters")
    private String fullName;

    @NotBlank(message="Email is required")
    @Size(max = 150, message="Email should not exceed 150 characters")
    @Email(message = "Invalid email format")
    private String email;
}
