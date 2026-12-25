package com.shopkart.backend.address.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddressRequest {
    @NotBlank(message = "line1 cannot be blank")
    @Size(max = 250, message = "line1 cannot exceed 250 characters")
    private String line1;

    // optional
    @Size(max = 250, message = "line2 cannot exceed 250 characters")
    private String line2;

    @NotBlank(message = "city cannot be blank")
    @Size(max = 100, message = "city cannot exceed 100 characters")
    private String city;

    @NotBlank(message = "state cannot be blank")
    @Size(max = 100, message = "state cannot exceed 100 characters")
    private String state;

    @NotBlank(message = "postal code cannot be blank")
    @Pattern(regexp = "^[0-9]{6}$", message = "Postal code must be exactly 6 digits")
    private String postalCode;

    @NotBlank(message = "country cannot be blank")
    @Size(max = 100, message = "country cannot exceed 100 characters")
    private String country;
}
