package com.kleiverun.jobtracker.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.kleiverun.jobtracker.model.User;
import com.kleiverun.jobtracker.service.JwtService;
import com.kleiverun.jobtracker.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.kleiverun.jobtracker.service.RateLimitService;
import jakarta.servlet.http.HttpServletRequest;
@RestController
@RequestMapping("/api/auth")
public class UserController {

private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RateLimitService rateLimitService;

    public UserController(UserService userService,
                          AuthenticationManager authenticationManager,
                          JwtService jwtService,
                          RateLimitService rateLimitService) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.rateLimitService = rateLimitService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        try {
            User created = userService.register(
                    request.username(),
                    request.email(),
                    request.password()
            );
            return ResponseEntity.status(201).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request,
                                   HttpServletRequest servletRequest) {

        String clientIp = servletRequest.getRemoteAddr();

        if (!rateLimitService.tryConsume(clientIp)) {
            return ResponseEntity.status(429)
                    .body("Too many login attempts. Please try again later.");
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password())
            );
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401).body("Invalid username or password");
        }

        String token = jwtService.generateToken(request.username());
        return ResponseEntity.ok(new LoginResponse(token));
    }

    public record RegisterRequest(
            @NotBlank(message = "Username is required")
            String username,

            @Email(message = "Email must be a valid email address")
            String email,

            @NotBlank(message = "Password is required")
            @Size(min = 8, message = "Password must be at least 8 characters")
            String password) {
    }

    public record LoginRequest(
            @NotBlank(message = "Username is required")
            String username,

            @NotBlank(message = "Password is required")
            String password) {
    }

    public record LoginResponse(String token) {
    }
}