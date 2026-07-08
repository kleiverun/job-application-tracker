/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kleiverun.jobtracker.service;

import com.kleiverun.jobtracker.model.User;
import com.kleiverun.jobtracker.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 *
 * @author kleiv
 */
@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    public User register(String username, String email, String rawPassword){
        if(userRepository.existsByUsername(username)){
            throw new IllegalArgumentException("Username is already taken");
        }
        String hashed = passwordEncoder.encode(rawPassword);
        User user = new User(username, email, hashed);
        return userRepository.save(user);
    }

}
