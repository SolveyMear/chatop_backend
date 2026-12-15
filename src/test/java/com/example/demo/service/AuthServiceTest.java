package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.dto.RegisterRequest;
import com.example.demo.entity.User;
import com.example.demo.exception.EmailAlreadyUsedException;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtService;

class AuthServiceTest {

    private static final String EMAIL = "anna@test.com";

    private final UserRepository userRepository = mock(UserRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final JwtService jwtService = mock(JwtService.class);
    private final AuthService authService =
            new AuthService(userRepository, passwordEncoder, jwtService);

    @Test
    void registerRejectsEmailAlreadyInUse() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(new User()));

        assertThrows(EmailAlreadyUsedException.class,
                () -> authService.register(registerRequest()));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registerMapsConcurrentDuplicateEmailToEmailAlreadyUsed() {
        AtomicInteger lookupCount = new AtomicInteger();
        when(userRepository.findByEmail(EMAIL))
                .thenAnswer(invocation -> lookupCount.getAndIncrement() == 0
                        ? Optional.empty()
                        : Optional.of(new User()));
        when(passwordEncoder.encode("password")).thenReturn("encoded-password");
        doThrow(new DataIntegrityViolationException("duplicate email"))
                .when(userRepository).save(any(User.class));

        assertThrows(EmailAlreadyUsedException.class,
                () -> authService.register(registerRequest()));

        verify(userRepository, times(2)).findByEmail(EMAIL);
    }

    private RegisterRequest registerRequest() {
        return new RegisterRequest(EMAIL, "Anna", "password");
    }
}
