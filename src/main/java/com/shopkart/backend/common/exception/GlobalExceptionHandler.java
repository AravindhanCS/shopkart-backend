package com.shopkart.backend.common.exception;

import com.shopkart.backend.common.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.validation.FieldError;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

        /**
         * Handles invalid credentials during login (401).
         */
        @ExceptionHandler(BadCredentialsException.class)
        public ResponseEntity<ErrorResponse> handleBadCredentials(
                        BadCredentialsException ex, HttpServletRequest request) {

                return buildErrorResponse(HttpStatus.UNAUTHORIZED,"UNAUTHORIZED",ex.getMessage(),request);
        }

        /**
         * Handles resource not found (404).
         */
        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleResourceNotFound(
                        ResourceNotFoundException ex, HttpServletRequest request) {

                return buildErrorResponse(HttpStatus.NOT_FOUND,ex.getErrorCode(),ex.getMessage(),request);
        }

        /**
         * Handles duplicate resource conflicts (409).
         */
        @ExceptionHandler(DuplicateResourceException.class)
        public ResponseEntity<ErrorResponse> handleDuplicateResource(
                        DuplicateResourceException ex, HttpServletRequest request) {

                return buildErrorResponse(HttpStatus.CONFLICT,"DUPLICATE_RESOURCE",ex.getMessage(),request);
        }

        /**
         * Handles @Valid validation failures (400).
         * Collects all field error messages into one string.
         */
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ErrorResponse> handleValidationErrors(
                        MethodArgumentNotValidException ex, HttpServletRequest request) {

                String messages = ex.getBindingResult().getFieldErrors()
                                .stream()
                                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                                .collect(Collectors.joining("; "));

                return buildErrorResponse(HttpStatus.BAD_REQUEST,"VALIDATION_FAILED",messages,request);
        }

        /**
         * Handles authentication failures (401) delegated from
         * CustomAuthenticationEntryPoint.
         */
        @ExceptionHandler(org.springframework.security.core.AuthenticationException.class)
        public ResponseEntity<ErrorResponse> handleAuthenticationException(
                        org.springframework.security.core.AuthenticationException ex, HttpServletRequest request) {

                return buildErrorResponse(HttpStatus.UNAUTHORIZED,"UNAUTHORIZED","Full authentication is required to access this resource",request);
        }

        /**
         * Handles authorization failures (403) delegated from
         * CustomAccessDeniedHandler.
         */
        @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
        public ResponseEntity<ErrorResponse> handleAccessDenied(
                        org.springframework.security.access.AccessDeniedException ex, HttpServletRequest request) {

                return buildErrorResponse(HttpStatus.FORBIDDEN,"FORBIDDEN","You do not have permission to access this resource",request);
        }

        /**
         * Handles URL parameter type mismatches (400), e.g. passing a string where a
         * number is expected.
         */
        @ExceptionHandler(MethodArgumentTypeMismatchException.class)
        public ResponseEntity<ErrorResponse> handleTypeMismatch(
                        MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
                return buildErrorResponse(HttpStatus.BAD_REQUEST,"VALIDATION_FAILED","Failed to convert value for parameter: " + ex.getName(),request);
        }

        /**
         * Fallback catch-all handler for any unhandled exceptions (500).
         * Prevents internal stack traces from leaking to clients.
         */
        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponse> handleInternalServerError(
                        Exception ex, HttpServletRequest request) {
                return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR,"INTERNAL_SERVER_ERROR","An unexpected internal server error occurred. Please contact support.",request);
        }

        @ExceptionHandler(DisabledException.class)
        public ResponseEntity<ErrorResponse> handleDisabledUser(
                        DisabledException ex, HttpServletRequest request) {
                return buildErrorResponse(HttpStatus.FORBIDDEN, "FORBIDDEN", "Account is inactive. Please contact support.", request);
        }

        @ExceptionHandler(InvalidTokenException.class)
        public ResponseEntity<ErrorResponse> handleInvalidToken(InvalidTokenException ex, HttpServletRequest request) {
                return buildErrorResponse(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", ex.getMessage(), request);
        }

        @ExceptionHandler(ResourceInUseException.class)
        public ResponseEntity<ErrorResponse> resourceInUse(ResourceInUseException ex, HttpServletRequest request) {
                return buildErrorResponse(HttpStatus.CONFLICT, "RESOURCE_IN_USE", ex.getMessage(), request);
        }

        /**
         * Handles Spring MVC method-level validation failures (e.g., @NotEmpty
         * List<@Valid ...>, @RequestParam constraints) (400).
         */
        @ExceptionHandler(HandlerMethodValidationException.class)
        public ResponseEntity<ErrorResponse> handlerMethodValidation(HandlerMethodValidationException ex,
                        HttpServletRequest request) {
                String message = ex.getParameterValidationResults().stream()
                                .flatMap(result -> {
                                        String prefix = result.getContainerIndex() != null
                                                        ? "[" + result.getContainerIndex() + "]"
                                                        : "";
                                        return result.getResolvableErrors().stream()
                                                        .map(error -> prefix + ((error instanceof FieldError fieldError)
                                                                        ? fieldError.getField() + ":"
                                                                                        + fieldError.getDefaultMessage()
                                                                        : error.getDefaultMessage()));
                                })
                                .collect(Collectors.joining(";"));

                return buildErrorResponse(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", message, request);
        }

        @ExceptionHandler({ IllegalArgumentException.class, PropertyReferenceException.class })
        public ResponseEntity<ErrorResponse> handleInvalidArguement(RuntimeException ex, HttpServletRequest request) {
                return buildErrorResponse(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", ex.getMessage(), request);
        }

        /**
         * Handles malformed JSON, missing request body, or invalid enum/field types (400).
         */
        @ExceptionHandler(HttpMessageNotReadableException.class)
        ResponseEntity<ErrorResponse> handleUnreadableJson( HttpMessageNotReadableException ex, HttpServletRequest request){
                return buildErrorResponse(HttpStatus.BAD_REQUEST,"VALIDATION_FAILED","Invalid request body or malformed JSON",request);
        }

        @ExceptionHandler(MissingServletRequestParameterException.class)
        ResponseEntity<ErrorResponse> handleMissingParam(MissingServletRequestParameterException ex, HttpServletRequest request){
                return buildErrorResponse(HttpStatus.BAD_REQUEST,"VALIDATION_FAILED","Missing required parameter: " + ex.getParameterName(), request);
        }

        private ResponseEntity<ErrorResponse> buildErrorResponse(HttpStatus status, String errorCode, String message, HttpServletRequest request){
                ErrorResponse error = ErrorResponse.builder()
                                .timestamp(LocalDateTime.now())
                                .status(status.value())
                                .errorCode(errorCode)
                                .message(message)
                                .path(request.getRequestURI())
                                .build();
                return ResponseEntity.status(status).body(error);
                                
        }

}
