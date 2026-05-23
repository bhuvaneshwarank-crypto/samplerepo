package org.example.lcma.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Login response")
public class LoginResponse {
    @Schema(description = "JWT access token")
    private String token;
    
    @Schema(description = "JWT refresh token")
    private String refreshToken;
    
    @Schema(description = "Token type", example = "Bearer")
    private String type;

    // Getters and Setters
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
