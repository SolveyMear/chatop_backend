package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.dto.UserResponse;
import com.example.demo.entity.User;
import com.example.demo.exception.EmailAlreadyUsedException;
import com.example.demo.exception.InvalidCredentialsException;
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

    @Test
    void registerRethrowsUnrelatedDataIntegrityErrors() {
        DataIntegrityViolationException databaseError =
                new DataIntegrityViolationException("unexpected constraint violation");
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password")).thenReturn("encoded-password");
        doThrow(databaseError).when(userRepository).save(any(User.class));

        DataIntegrityViolationException thrown = assertThrows(
                DataIntegrityViolationException.class,
                () -> authService.register(registerRequest()));

        assertEquals(databaseError, thrown);
        verify(userRepository, times(2)).findByEmail(EMAIL);
    }

    @Test
    void registerEncodesPasswordSavesUserAndReturnsToken() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password")).thenReturn("encoded-password");
        when(jwtService.generateToken(EMAIL)).thenReturn("jwt-token");

        AuthResponse response = authService.register(registerRequest());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();

        assertEquals(EMAIL, savedUser.getEmail());
        assertEquals("Anna", savedUser.getName());
        assertEquals("encoded-password", savedUser.getPassword());
        assertEquals(new AuthResponse("jwt-token"), response);
        verify(passwordEncoder).encode("password");
        verify(jwtService).generateToken(EMAIL);
    }

    @Test
    void loginReturnsTokenWhenCredentialsAreCorrect() {
        User user = new User();
        user.setEmail(EMAIL);
        user.setPassword("encoded-password");
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "encoded-password")).thenReturn(true);
        when(jwtService.generateToken(EMAIL)).thenReturn("jwt-token");

        AuthResponse response = authService.login(new LoginRequest(EMAIL, "password"));

        assertEquals(new AuthResponse("jwt-token"), response);
        verify(passwordEncoder).matches("password", "encoded-password");
        verify(jwtService).generateToken(EMAIL);
    }

    @Test
    void loginRejectsUnknownEmail() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(new LoginRequest(EMAIL, "password")));

        verifyNoInteractions(passwordEncoder, jwtService);
    }

    @Test
    void loginRejectsIncorrectPassword() {
        User user = new User();
        user.setEmail(EMAIL);
        user.setPassword("encoded-password");
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "encoded-password")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(new LoginRequest(EMAIL, "wrong-password")));

        verify(passwordEncoder).matches("wrong-password", "encoded-password");
        verifyNoInteractions(jwtService);
    }

    @Test
    void meReturnsPublicUserInformation() {
        User user = new User();
        user.setId(7);
        user.setName("Anna");
        user.setEmail(EMAIL);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        UserResponse response = authService.me(EMAIL);

        assertEquals(Integer.valueOf(7), response.id());
        assertEquals("Anna", response.name());
        assertEquals(EMAIL, response.email());
    }

    @Test
    void meRejectsUnknownEmail() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () -> authService.me(EMAIL));
    }

    private RegisterRequest registerRequest() {
        return new RegisterRequest(EMAIL, "Anna", "password");
    }
}
