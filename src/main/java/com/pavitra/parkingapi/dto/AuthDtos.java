package com.pavitra.parkingapi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Grouping small, related DTOs in one file to keep things easy to navigate.
 * Each is a Java record — a concise, immutable data holder (no need to
 * write getters/constructors manually).
 */
public class AuthDtos {

    public record RegisterRequest(
            @NotBlank(message = "Name is required") String name,
            @Email(message = "A valid email is required") @NotBlank String email,
            @Size(min = 6, message = "Password must be at least 6 characters") String password
    ) {}

    public record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password
    ) {}

    public record AuthResponse(
            String token,
            String email,
            String role
    ) {}
}
