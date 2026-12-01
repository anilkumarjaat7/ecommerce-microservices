package com.p1.dto;

import jakarta.validation.constraints.NotBlank;

public class RefreshTokenRequest{

    @NotBlank(message = "Refresh token is required")
    String refreshToken;

	public RefreshTokenRequest(@NotBlank(message = "Refresh token is required") String refreshToken) {
		super();
		this.refreshToken = refreshToken;
	}

	public String getRefreshToken() {
		return refreshToken;
	}

	public void setRefreshToken(String refreshToken) {
		this.refreshToken = refreshToken;
	}
    
    
}