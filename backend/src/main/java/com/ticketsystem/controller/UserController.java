package com.ticketsystem.controller;

import com.ticketsystem.dto.user.UserCreateDTO;
import com.ticketsystem.dto.user.UserResponseDTO;
import com.ticketsystem.entity.enums.Role;
import com.ticketsystem.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * EN: COMPANY_ADMIN-only endpoints for managing EMPLOYEE/CUSTOMER accounts within their tenant.
 * TR: COMPANY_ADMIN'e özel; kendi kiracısındaki EMPLOYEE/CUSTOMER hesaplarını yönetme uç noktaları.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "COMPANY_ADMIN staff/customer management")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('COMPANY_ADMIN')")
public class UserController {

    private final UserService userService;

    @PostMapping
    @Operation(summary = "Create a new EMPLOYEE or CUSTOMER account in your company")
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(dto));
    }

    @GetMapping
    @Operation(summary = "List all users in your company, optionally filtered by role")
    public ResponseEntity<List<UserResponseDTO>> getCompanyUsers(
            @RequestParam(required = false) Role role) {
        return ResponseEntity.ok(userService.getCompanyUsers(role));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Activate or deactivate a user in your company")
    public ResponseEntity<UserResponseDTO> setActiveStatus(
            @PathVariable Long id, @RequestParam boolean active) {
        return ResponseEntity.ok(userService.setUserActiveStatus(id, active));
    }
}
