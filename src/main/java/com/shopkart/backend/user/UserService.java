package com.shopkart.backend.user;
import com.shopkart.backend.common.exception.DuplicateResourceException;
import com.shopkart.backend.common.exception.ResourceNotFoundException;
import com.shopkart.backend.user.dto.UpdateProfileRequest;
import com.shopkart.backend.user.dto.UserProfileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopkart.backend.common.dto.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor 
@Transactional(readOnly=true)
public class UserService {
    final private UserRepository userRepository;
    
    public UserProfileResponse getProfile(Long userId){
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND","User not found with id: "+userId));
        return mapToProfileResponse(user); 
    }

    @Transactional
    public UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request){
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND","User not found with id: "+userId));
        if(!user.getEmail().equalsIgnoreCase(request.getEmail()) && userRepository.existsByEmail(request.getEmail())){
            throw new DuplicateResourceException("User already exists with email: "+request.getEmail());
        }
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());
        User updatedUser = userRepository.saveAndFlush(user);
        return mapToProfileResponse(updatedUser);
    }

    PageResponse<UserProfileResponse> getUsers(Role role, Pageable pageable){
        Page<User> page = (role!=null)?userRepository.findByRole(role,pageable)
            :userRepository.findAll(pageable);

        return PageResponse.<UserProfileResponse>builder()
            .content(page.getContent().stream().map(this::mapToProfileResponse).toList())
            .pageNumber(page.getNumber())
            .pageSize(page.getSize())
            .totalElements(page.getTotalElements())
            .totalPages(page.getTotalPages())
            .last(page.isLast())
            .build();
    }

    private UserProfileResponse mapToProfileResponse(User user){
        return UserProfileResponse.builder()
            .id(user.getId())
            .fullName(user.getFullName())
            .email(user.getEmail())
            .role(user.getRole())
            .status(user.getStatus())
            .createdAt(user.getCreatedAt())
            .updatedAt(user.getUpdatedAt())
            .build();
    }
}
