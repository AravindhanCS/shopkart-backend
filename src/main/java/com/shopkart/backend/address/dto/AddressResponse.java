package com.shopkart.backend.address.dto;

import java.time.LocalDateTime;

import lombok.*;

@Getter 
@Setter
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
public class AddressResponse {
    private Long id;
    private String line1;
    private String line2;
    private String city;
    private String state;
    private String postalCode;
    private String country;
    private Long userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
