package com.ticket.booking.auth.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TokenResponse {

    private Long id;
    private String role;
    private String token;

    public TokenResponse(Long id, String role, String token) {
        this.id = id;
        this.role = role;
        this.token = token;
    }

}
