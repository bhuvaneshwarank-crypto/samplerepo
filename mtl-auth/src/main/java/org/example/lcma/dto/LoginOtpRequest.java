package org.example.lcma.dto;

import lombok.Data;

@Data
public class LoginOtpRequest {
    private String username;
    private String otp;
}
