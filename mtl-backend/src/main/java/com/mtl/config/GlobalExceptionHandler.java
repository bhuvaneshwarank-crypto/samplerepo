package com.mtl.config;

import com.mtl.dto.ApiResponse;
import com.mtl.exception.ResourceNotFoundException;
import com.mtl.exception.ServiceException;
import com.mtl.exception.UnauthorizedException;

import com.mtl.exception.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>>
    handleResourceNotFoundException(ResourceNotFoundException exception) {

        ApiResponse<Object> response = new ApiResponse<>(404, exception.getMessage(), null);

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(response);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiResponse<Object>>
    handleValidationException(ValidationException exception) {

        ApiResponse<Object> response = new ApiResponse<>(400, exception.getMessage(), null);
        return ResponseEntity
                .badRequest()
                .body(response);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponse<Object>> handleUnauthorizedException(UnauthorizedException exception) {

        ApiResponse<Object> response = new ApiResponse<>(401, exception.getMessage(), null);

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(response);
    }

    @ExceptionHandler(ServiceException.class)
    public ResponseEntity<ApiResponse<Object>> handleServiceException(ServiceException exception) {
        ApiResponse<Object> response =
                new ApiResponse<>(500, "Something went wrong", null);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }
}
