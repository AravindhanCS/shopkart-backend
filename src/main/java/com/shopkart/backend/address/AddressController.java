package com.shopkart.backend.address;

import com.shopkart.backend.address.dto.AddressRequest;
import com.shopkart.backend.address.dto.AddressResponse;
import com.shopkart.backend.user.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/addresses")
@RequiredArgsConstructor
public class AddressController {
    private final AddressService addressService;

    @PostMapping
    public ResponseEntity<AddressResponse> addAddress (
        @AuthenticationPrincipal User currentUser,
        @Valid @RequestBody AddressRequest request ){
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(addressService.addAddress(currentUser.getId(), request));
        }

    @GetMapping
    public ResponseEntity<List<AddressResponse>> getMyAddress(@AuthenticationPrincipal User currentUser ){
        return ResponseEntity.ok(addressService.getMyAddress(currentUser.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AddressResponse> getAddressById(
        @AuthenticationPrincipal User currentUser,
        @PathVariable @Positive(message = "Address Id must be positive") Long id){
        return ResponseEntity.ok(addressService.getAddressById(id,currentUser.getId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AddressResponse> updateAddress(
        @AuthenticationPrincipal User currentUser,
        @PathVariable @Positive(message = "Address Id must be positive") Long id,
        @Valid @RequestBody AddressRequest request
    ){
        return ResponseEntity.ok(addressService.updateAddress(id, currentUser.getId(), request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAddress(
        @AuthenticationPrincipal User currentUser,
        @PathVariable @Positive(message = "Address Id must be positive") Long id
    ){
        addressService.deleteAddress(id,currentUser.getId());
        return ResponseEntity.noContent().build();
    }


}
