package com.shopkart.backend.address;

import com.shopkart.backend.user.User; 

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity 
@Table(name = "addresses")
@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder 
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, length=250)
    private String line1;

    @Column(length=250)
    private String line2;

    @Column(nullable=false, length=100)
    private String city;

    @Column(nullable=false, length=100)
    private String state;

    @Column(nullable=false, length=20)
    private String postalCode;

    @Column(nullable=false, length=100)
    private String country;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="user_id", nullable=false)
    private User user;

    @Column(nullable=false, updatable=false)
    private LocalDateTime createdAt;

    @Column(nullable=false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate(){
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate(){
        this.updatedAt = LocalDateTime.now();
    }
}
