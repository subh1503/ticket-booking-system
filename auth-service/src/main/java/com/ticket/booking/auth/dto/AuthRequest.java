package com.ticket.booking.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class AuthRequest {

    @Email 
    @NotBlank 
    private String email;

    @NotBlank 
    @Size (min = 8, max = 20, message = "Password must be at least 8 characters long")
    private String password;

}
