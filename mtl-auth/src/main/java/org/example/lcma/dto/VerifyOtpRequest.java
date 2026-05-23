package org.example.lcma.dto;

import jakarta.validation.constraints.Email;

public class VerifyOtpRequest {
    @Email(message = "Please provide a valid email address")
    private String email;

    private String otp;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getOtp() { return otp; }
    public void setOtp(String otp) { this.otp = otp; }
}
