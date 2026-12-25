package com.shopkart.backend.address;

import com.shopkart.backend.address.dto.AddressRequest;
import com.shopkart.backend.address.dto.AddressResponse;
import com.shopkart.backend.user.User;
import com.shopkart.backend.user.UserRepository;
import com.shopkart.backend.common.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public AddressResponse addAddress(Long userId, AddressRequest request){
        User user = userRepository.findById(userId).orElseThrow(
            () -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found with id: " + userId)
        );

        Address address = Address.builder()
                .line1(request.getLine1())
                .line2(request.getLine2())
                .city(request.getCity())
                .state(request.getState())
                .postalCode(request.getPostalCode())
                .country(request.getCountry())
                .user(user)
                .build();

        return mapToResponse(addressRepository.save(address));
    }

    public List<AddressResponse> getMyAddress(Long userId){
        return addressRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public AddressResponse getAddressById(Long id, Long userId){
        return mapToResponse(findOwnAddress(id,userId));
    }

    @Transactional
    public AddressResponse updateAddress(Long addressId, Long userId, AddressRequest request){
        Address address = findOwnAddress(addressId, userId);
        address.setLine1(request.getLine1());
        address.setLine2(request.getLine2());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPostalCode(request.getPostalCode());
        address.setCountry(request.getCountry());

        return mapToResponse(addressRepository.saveAndFlush(address));
    }

    @Transactional
    public void deleteAddress(Long addressId, Long userId){
        Address address = findOwnAddress(addressId,userId);
        addressRepository.delete(address);
    }

    private Address findOwnAddress(Long addressId, Long userId){
        return addressRepository.findByIdAndUserId(addressId,userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "ADDRESS_NOT_FOUND","Address not found with id: "+addressId
                ));
    }

    private AddressResponse mapToResponse(Address address){
        return AddressResponse.builder()
                .id(address.getId())
                .line1(address.getLine1())
                .line2(address.getLine2())
                .city(address.getCity())
                .state(address.getState())
                .postalCode(address.getPostalCode())
                .country(address.getCountry())
                .userId(address.getUser().getId())
                .createdAt(address.getCreatedAt())
                .updatedAt(address.getUpdatedAt())
                .build();
    }
}
