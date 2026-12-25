package com.shopkart.backend.user;

import com.shopkart.backend.user.dto.UpdateProfileRequest;
import com.shopkart.backend.user.dto.UserProfileResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.shopkart.backend.common.dto.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {
    final private UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getMyProfile(@AuthenticationPrincipal User currentUser){
        return ResponseEntity.ok(userService.getProfile(currentUser.getId()));
    }

    @PutMapping("/me")
    public ResponseEntity<UserProfileResponse> updateMyProfile(@AuthenticationPrincipal User currentUser, 
        @Valid @RequestBody UpdateProfileRequest request){
            return ResponseEntity.ok(userService.updateProfile(currentUser.getId(), request));
        }

    @GetMapping
    public ResponseEntity<PageResponse<UserProfileResponse>> getUsers(
        @RequestParam(required=false) Role role,
        @PageableDefault(size=10, sort="id") Pageable pageable) {
            return ResponseEntity.ok(userService.getUsers(role, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserProfileResponse> getUserById(@PathVariable @Positive(message = "User ID must be positive") Long id){
        return ResponseEntity.ok(userService.getProfile(id));
    }
}