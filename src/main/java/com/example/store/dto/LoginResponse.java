package com.example.store.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds
) {

}
