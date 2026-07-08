package com.kleiverun.jobtracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Turn off CSRF: it protects browser forms, not a REST API
                .csrf(csrf -> csrf.disable())
                // Do not keep server-side login sessions; each request authenticates itself
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Anyone may register or reach the H2 console
                        .requestMatchers("/api/auth/**", "/h2-console/**").permitAll()
                        // Everything else requires a logged-in user
                        .anyRequest().authenticated())
                // Use HTTP Basic (username + password on each request)
                .httpBasic(Customizer.withDefaults())
                // Allow the H2 console to render inside a frame
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }
}