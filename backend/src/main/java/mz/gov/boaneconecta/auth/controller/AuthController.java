package mz.gov.boaneconecta.auth.controller;

import jakarta.validation.Valid;
import mz.gov.boaneconecta.auth.payload.request.ChangePasswordRequest;
import mz.gov.boaneconecta.auth.payload.request.LoginRequest;
import mz.gov.boaneconecta.auth.payload.request.RefreshTokenRequest;
import mz.gov.boaneconecta.auth.payload.request.RegisterRequest;
import mz.gov.boaneconecta.auth.payload.response.AuthResponse;
import mz.gov.boaneconecta.auth.service.AuthService;
import mz.gov.boaneconecta.core.response.ApiResponse;
import mz.gov.boaneconecta.core.security.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> registerCitizen(@Valid @RequestBody RegisterRequest request) {
        AuthResponse authResponse = authService.registerCitizen(request);
        return ResponseEntity.ok(ApiResponse.<AuthResponse>builder().success(true).message("User registered successfully!").data(authResponse).build());
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> authenticateUser(@Valid @RequestBody LoginRequest request) {
        AuthResponse authResponse = authService.login(request);
        return ResponseEntity.ok(ApiResponse.<AuthResponse>builder().success(true).message("User logged in successfully!").data(authResponse).build());
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        AuthResponse authResponse = authService.refreshToken(request.getRefreshToken());
        return ResponseEntity.ok(ApiResponse.<AuthResponse>builder().success(true).message("Token refreshed successfully!").data(authResponse).build());
    }

    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<String>> logoutUser() {
        UserDetailsImpl userDetails = authService.getCurrentUser();
        authService.logout(userDetails.getId());
        return ResponseEntity.ok(ApiResponse.<String>builder().success(true).message("User logged out successfully!").build());
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<AuthResponse.UserInfo>> getCurrentUser() {
        UserDetailsImpl userDetails = authService.getCurrentUser();
        AuthResponse.UserInfo userInfo = AuthResponse.UserInfo.builder()
                .id(userDetails.getId())
                .fullName(userDetails.getFullName())
                .email(userDetails.getEmail())
                .roles(userDetails.getAuthorities().stream().map(a -> a.getAuthority()).toList())
                .build();
        return ResponseEntity.ok(ApiResponse.<AuthResponse.UserInfo>builder().success(true).message("Current user info retrieved successfully!").data(userInfo).build());
    }

    @PostMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<String>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        UserDetailsImpl userDetails = authService.getCurrentUser();
        authService.changePassword(userDetails.getId(), request);
        return ResponseEntity.ok(ApiResponse.<String>builder().success(true).message("Password changed successfully!").build());
    }
}
