package com.ticket.booking.auth.service;

import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.ticket.booking.auth.dom.User;
import com.ticket.booking.auth.dto.TokenResponse;
import com.ticket.booking.auth.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public boolean registerUser(String email, String password) {

        String normalizedEmail = email.toLowerCase();
        boolean userExists = false;
        userExists = userRepository.findByEmail(normalizedEmail).isPresent();

        if (!userExists) {
            createUser(normalizedEmail, password);
        }

        return userExists;
    }

    public void createUser(String email, String password) {
        User newUser = new User();
        newUser.setEmail(email);
        newUser.setHashedPassword(passwordEncoder.encode(password));
        userRepository.save(newUser);
    }

    private static final String BAD_CREDENTIALS = "Invalid email or password";

    public TokenResponse loginUser(String email, String password) {

        String token = null;
        User user = userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, BAD_CREDENTIALS));

        if (!passwordEncoder.matches(password, user.getHashedPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, BAD_CREDENTIALS);
        }

        token = tokenService.generateToken(user.getId(), user.getRole());

        if(Objects.nonNull(token)){
            TokenResponse tokenResponse = new TokenResponse(user.getId(), user.getRole(), token);
            return tokenResponse;
        }

        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, BAD_CREDENTIALS);
    }
}