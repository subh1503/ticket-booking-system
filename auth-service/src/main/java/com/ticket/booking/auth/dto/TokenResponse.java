package com.ticket.booking.auth.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TokenResponse {

    private Long id;
    private String role;

    public TokenResponse(Long id, String role) {
        this.id = id;
        this.role = role;
    }

}
