package org.example.lcma.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    private boolean success;        // true / false
    private String message;         // Success or error message
    private T data;                 // Actual response data
    private Object errors;          // Validation or business errors
    private int status;             // HTTP status code
    private String path;            // API path
    private LocalDateTime timestamp; // Response time
}
