package com.epm.user.controller;

import com.epm.common.dto.ApiResponse;
import com.epm.user.dto.PasswordChangeDTO;
import com.epm.user.dto.UserDTO;
import com.epm.user.dto.UserUpdateDTO;
import com.epm.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/profile")
@RequiredArgsConstructor
@Tag(name = "Profile", description = "Current user profile APIs")
public class ProfileController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<ApiResponse<UserDTO>> getProfile(
            @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(ApiResponse.success(userService.findById(userId)));
    }

    @PutMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update current user profile")
    public ResponseEntity<ApiResponse<UserDTO>> updateProfile(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody UserUpdateDTO dto) {
        return ResponseEntity.ok(ApiResponse.success(userService.update(userId, dto), "Profile updated"));
    }

    @PostMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Change own password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody PasswordChangeDTO dto) {
        userService.changePassword(userId, dto);
        return ResponseEntity.ok(ApiResponse.success(null, "Password changed successfully"));
    }
}
