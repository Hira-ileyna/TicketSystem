package com.ticketsystem.dto.company;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** EN: Request body for SUPER_ADMIN creating a new tenant company (with its first COMPANY_ADMIN). / TR: SUPER_ADMIN'in yeni bir kiracı firma (ve ilk COMPANY_ADMIN'i ile) oluşturması için istek gövdesi. */
@Data
public class CompanyCreateDTO {

    @NotBlank(message = "Company name is required")
    private String name;

    @NotBlank(message = "Company code is required")
    private String code;

    @Email(message = "Contact email must be valid")
    private String contactEmail;

    private String phone;

    // EN: Initial COMPANY_ADMIN account created together with the company
    // TR: Firma ile birlikte oluşturulan ilk COMPANY_ADMIN hesabı
    @NotBlank(message = "Admin full name is required")
    private String adminFullName;

    @NotBlank(message = "Admin email is required")
    @Email(message = "Admin email must be valid")
    private String adminEmail;

    @NotBlank(message = "Admin password is required")
    private String adminPassword;
}
