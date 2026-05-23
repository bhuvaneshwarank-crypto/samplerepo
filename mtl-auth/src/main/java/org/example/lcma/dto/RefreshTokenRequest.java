package org.example.lcma.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Refresh token request")
public class RefreshTokenRequest {
    @Schema(description = "Refresh token")
    private String refreshToken;

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
