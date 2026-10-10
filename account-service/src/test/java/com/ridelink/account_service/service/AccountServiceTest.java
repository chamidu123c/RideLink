package com.ridelink.account_service.service;

import com.ridelink.account_service.dto.AuthResponse;
import com.ridelink.account_service.dto.LoginRequest;
import com.ridelink.account_service.dto.RegisterRequest;
import com.ridelink.account_service.dto.UserResponse;
import com.ridelink.account_service.exception.BadRequestException;
import com.ridelink.account_service.exception.UnauthorizedException;
import com.ridelink.account_service.model.AccountStatus;
import com.ridelink.account_service.model.Role;
import com.ridelink.account_service.model.UserAccount;
import com.ridelink.account_service.repository.UserAccountRepository;
import com.ridelink.account_service.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {

    @Mock
    private UserAccountRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider tokenProvider;

    @InjectMocks
    private AccountService accountService;

    private UserAccount sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new UserAccount();
        sampleUser.setId(1L);
        sampleUser.setUsername("john_passenger");
        sampleUser.setEmail("john@example.com");
        sampleUser.setPassword("encoded_pwd");
        sampleUser.setFullName("John Doe");
        sampleUser.setPhoneNumber("+94771234567");
        sampleUser.setRole(Role.PASSENGER);
        sampleUser.setStatus(AccountStatus.ACTIVE);
    }

    @Test
    void testRegister_Success() {
        RegisterRequest request = new RegisterRequest(
                "john_passenger", "john@example.com", "password123",
                "John Doe", "+94771234567", Role.PASSENGER);

        when(userRepository.existsByUsername(request.getUsername())).thenReturn(false);
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encoded_pwd");
        when(userRepository.save(any(UserAccount.class))).thenReturn(sampleUser);
        when(tokenProvider.generateToken(1L, "john_passenger", "john@example.com", "PASSENGER"))
                .thenReturn("mock_jwt_token");

        AuthResponse response = accountService.register(request);

        assertNotNull(response);
        assertEquals("mock_jwt_token", response.getToken());
        assertEquals("john_passenger", response.getUsername());
        assertEquals(Role.PASSENGER, response.getRole());
        verify(userRepository, times(1)).save(any(UserAccount.class));
    }

    @Test
    void testRegister_DuplicateUsername_ThrowsBadRequest() {
        RegisterRequest request = new RegisterRequest(
                "john_passenger", "john@example.com", "password123",
                "John Doe", "+94771234567", Role.PASSENGER);

        when(userRepository.existsByUsername(request.getUsername())).thenReturn(true);

        assertThrows(BadRequestException.class, () -> accountService.register(request));
        verify(userRepository, never()).save(any(UserAccount.class));
    }

    @Test
    void testLogin_Success() {
        LoginRequest request = new LoginRequest("john_passenger", "password123");

        when(userRepository.findByUsername("john_passenger")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("password123", "encoded_pwd")).thenReturn(true);
        when(tokenProvider.generateToken(1L, "john_passenger", "john@example.com", "PASSENGER"))
                .thenReturn("mock_jwt_token");

        AuthResponse response = accountService.login(request);

        assertNotNull(response);
        assertEquals("mock_jwt_token", response.getToken());
        assertEquals(1L, response.getUserId());
    }

    @Test
    void testLogin_InvalidPassword_ThrowsUnauthorized() {
        LoginRequest request = new LoginRequest("john_passenger", "wrong_pwd");

        when(userRepository.findByUsername("john_passenger")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("wrong_pwd", "encoded_pwd")).thenReturn(false);

        assertThrows(UnauthorizedException.class, () -> accountService.login(request));
    }

    @Test
    void testLogin_SuspendedUser_ThrowsBadRequest() {
        sampleUser.setStatus(AccountStatus.SUSPENDED);
        LoginRequest request = new LoginRequest("john_passenger", "password123");

        when(userRepository.findByUsername("john_passenger")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("password123", "encoded_pwd")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> accountService.login(request));
    }

    @Test
    void testUpdateStatus_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(UserAccount.class))).thenReturn(sampleUser);

        UserResponse response = accountService.updateStatus(1L, AccountStatus.SUSPENDED);

        assertNotNull(response);
        verify(userRepository).save(sampleUser);
    }
}
