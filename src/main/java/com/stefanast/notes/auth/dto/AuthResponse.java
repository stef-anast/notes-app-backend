package com.stefanast.notes.auth.dto;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresInMinutes,
        Long userId,
        String username,
        String email
) {}
