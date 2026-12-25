package com.shopkart.backend.common.exception;

import lombok.Getter;

@Getter
public class ResourceNotFoundException extends RuntimeException {

    private final String errorCode;

    public ResourceNotFoundException(String message){
        this("RESOURCE_NOT_FOUND",message);
    }

    public ResourceNotFoundException(String errorCode, String message) {
        super(message);
        this.errorCode=errorCode;
    }
}
