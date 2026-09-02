package com.ticketsystem.controller;

import com.ticketsystem.dto.company.CompanyCreateDTO;
import com.ticketsystem.dto.company.CompanyResponseDTO;
import com.ticketsystem.service.CompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * EN: SUPER_ADMIN-only endpoints for platform-wide tenant (company) management.
 *     Also protected at the SecurityConfig level via hasRole("SUPER_ADMIN").
 * TR: Platform genelinde kiracı (firma) yönetimi için sadece SUPER_ADMIN'e açık uç noktalar.
 *     SecurityConfig seviyesinde de hasRole("SUPER_ADMIN") ile korunmaktadır.
 */
@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
@Tag(name = "Companies", description = "SUPER_ADMIN tenant management")
@SecurityRequirement(name = "bearerAuth")
public class CompanyController {

    private final CompanyService companyService;

    @PostMapping
    @Operation(summary = "Create a new tenant company along with its first COMPANY_ADMIN")
    public ResponseEntity<CompanyResponseDTO> createCompany(@Valid @RequestBody CompanyCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(companyService.createCompany(dto));
    }

    @GetMapping
    @Operation(summary = "List all tenant companies")
    public ResponseEntity<List<CompanyResponseDTO>> getAllCompanies() {
        return ResponseEntity.ok(companyService.getAllCompanies());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a tenant company by id")
    public ResponseEntity<CompanyResponseDTO> getCompanyById(@PathVariable Long id) {
        return ResponseEntity.ok(companyService.getCompanyById(id));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Activate or deactivate a tenant company")
    public ResponseEntity<CompanyResponseDTO> setActiveStatus(@PathVariable Long id, @RequestParam boolean active) {
        return ResponseEntity.ok(companyService.setCompanyActiveStatus(id, active));
    }
}
