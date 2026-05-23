package org.example.lcma.dto;

import jakarta.validation.constraints.Email;

public class ResendOtpRequest {
    @Email(message = "Please provide a valid email address")
    private String email;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
