package com.ridelink.account_service.controller;

import com.ridelink.account_service.dto.UpdateStatusRequest;
import com.ridelink.account_service.dto.UserResponse;
import com.ridelink.account_service.model.AccountStatus;
import com.ridelink.account_service.model.Role;
import com.ridelink.account_service.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User Management Controller", description = "Endpoints for profile retrieval and admin account management")
public class UserController {

    private final AccountService accountService;

    public UserController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user profile by user ID", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        UserResponse response = accountService.getUserById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user profile", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<UserResponse> getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        UserResponse response = accountService.getUserByUsername(username);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin update user account status (ACTIVE, SUSPENDED, PENDING_APPROVAL)", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<UserResponse> updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest request) {
        UserResponse response = accountService.updateStatus(id, request.getStatus());
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin list all users, optionally filtered by role or status", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<UserResponse>> getAllUsers(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) AccountStatus status) {
        List<UserResponse> users = accountService.getAllUsers(role, status);
        return ResponseEntity.ok(users);
    }
}
