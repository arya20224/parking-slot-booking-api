package com.pavitra.parkingapi.service;

import com.pavitra.parkingapi.dto.AuthDtos.*;
import com.pavitra.parkingapi.entity.Role;
import com.pavitra.parkingapi.entity.User;
import com.pavitra.parkingapi.repository.UserRepository;
import com.pavitra.parkingapi.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("An account with this email already exists");
        }

        User user = User.builder()
                .name(request.name())
                .email(request.email())
                // Never store the raw password. encode() runs it through BCrypt,
                // which is a one-way hash — there is no decode() method, by design.
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER) // everyone who self-registers is a USER, not ADMIN
                .build();

        userRepository.save(user);

        String token = jwtService.generateToken(user);
        return new AuthResponse(token, user.getEmail(), user.getRole().name());
    }

    public AuthResponse login(LoginRequest request) {
        // This line does the actual password check: it internally calls
        // passwordEncoder.matches(rawPassword, storedHash) via our
        // DaoAuthenticationProvider. Throws BadCredentialsException if wrong.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        String token = jwtService.generateToken(user);
        return new AuthResponse(token, user.getEmail(), user.getRole().name());
    }
}
