package org.example.projet_pfe.controller;


import org.example.projet_pfe.dto.AuthRequest;
import org.example.projet_pfe.dto.AuthResponse;
import org.example.projet_pfe.dto.RegisterRequest;
import lombok.RequiredArgsConstructor;

import org.example.projet_pfe.entity.User;
import org.springframework.web.bind.annotation.*;
import org.example.projet_pfe.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor

public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest request) {
        String token = authService.register(request);
        User user = authService.findUserByEmail(request.getEmail()); // You need to add this method
        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {
        String token = authService.login(request);
        User user = authService.findUserByEmail(request.getEmail());
        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }

}
