package com.ticketsystem.dto.user;

import com.ticketsystem.entity.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** EN: Request body used by COMPANY_ADMIN to create EMPLOYEE/CUSTOMER accounts within their own company. / TR: COMPANY_ADMIN'in kendi firmasında EMPLOYEE/CUSTOMER hesabı oluşturmak için kullandığı istek gövdesi. */
@Data
public class UserCreateDTO {

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    @NotNull(message = "Role is required")
    private Role role; // EN: restricted to EMPLOYEE / CUSTOMER at service layer / TR: servis katmanında EMPLOYEE / CUSTOMER ile sınırlanır
}
