package com.ticket.booking.auth.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ticket.booking.auth.dto.AuthRequest;
import com.ticket.booking.auth.dto.TokenResponse;
import com.ticket.booking.auth.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<Void> registerUser(@Valid @RequestBody AuthRequest user) {

        boolean userExists = authService.registerUser(user.getEmail(), user.getPassword());
        if (userExists) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> loginUser(@Valid @RequestBody AuthRequest user) {

        TokenResponse tokenResponse = authService.loginUser(user.getEmail(), user.getPassword());

        return ResponseEntity.ok(tokenResponse);
    }

}
