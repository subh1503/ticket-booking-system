package com.ticket.booking.auth.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ticket.booking.auth.dom.User;
import com.ticket.booking.auth.repository.UserRepository;

@Service 
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    public boolean registerUser(String email, String password) {

        boolean userExists = false;
        userExists = userRepository.findByEmail(email).isPresent();

        if(!userExists){
            createUser(email, password);
        }

        return userExists;
    }
    
    public void createUser(String email, String password) {
        User newUser = new User();
        newUser.setEmail(email);
        newUser.setHashedPassword(passwordEncoder.encode(password));
        userRepository.save(newUser);
    }
}