package com.ticket.booking.auth.service;

import java.sql.Date;
import java.time.Instant;

import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;

@Service
public class TokenService {

    private final SecretKey secretKey;

    public TokenService(SecretKey secretKey) {
        this.secretKey = secretKey;
    }

    public String generateToken(Long userId, String role) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(userId.toString())
                .claim("role", role)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(3600))) // Token valid for 1 hour
                .signWith(secretKey)
                .compact();
    }

}
