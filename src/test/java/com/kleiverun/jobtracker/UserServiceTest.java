package com.kleiverun.jobtracker.service;

import com.kleiverun.jobtracker.model.User;
import com.kleiverun.jobtracker.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void register_hashesPasswordAndSavesUser() {
        // Arrange
        when(userRepository.existsByUsername("kleiv")).thenReturn(false);
        when(passwordEncoder.encode("hemmelig123")).thenReturn("hashed-value");
        when(userRepository.save(org.mockito.ArgumentMatchers.any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        User result = userService.register("kleiv", "kleiv@epost.no", "hemmelig123");

        // Assert
        assertEquals("kleiv", result.getUsername());
        assertEquals("hashed-value", result.getHashedPassword());
        assertTrue(result.getHashedPassword() != null);
        verify(passwordEncoder).encode("hemmelig123");
        verify(userRepository).save(org.mockito.ArgumentMatchers.any(User.class));
    }

    @Test
    void register_throwsWhenUsernameIsTaken() {
        // Arrange
        when(userRepository.existsByUsername("kleiv")).thenReturn(true);

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () ->
                userService.register("kleiv", "kleiv@epost.no", "hemmelig123"));

        // The user should never be saved when the username is taken
        verify(userRepository, never()).save(org.mockito.ArgumentMatchers.any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }
}