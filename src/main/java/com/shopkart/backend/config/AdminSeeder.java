package com.shopkart.backend.config;
import com.shopkart.backend.user.Role;
import com.shopkart.backend.user.User;
import com.shopkart.backend.user.UserRepository;
import com.shopkart.backend.user.UserStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor 
public class AdminSeeder implements CommandLineRunner{
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${application.admin.full-name}")
    private String adminName;
    @Value("${application.admin.email}")
    private String email;
    @Value("${application.admin.password}")
    private String password;

    @Override
    public void run(String... args){
        if(userRepository.existsByEmail(email)) return;
        User admin = User.builder()
            .fullName(adminName)
            .email(email)
            .password(passwordEncoder.encode(password))
            .role(Role.ADMIN)
            .status(UserStatus.ACTIVE)
            .build();

        userRepository.save(admin);
    }
}
