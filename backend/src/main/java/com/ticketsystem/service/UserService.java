package com.ticketsystem.service;

import com.ticketsystem.dto.user.UserCreateDTO;
import com.ticketsystem.dto.user.UserResponseDTO;
import com.ticketsystem.entity.enums.Role;

import java.util.List;

/** EN: COMPANY_ADMIN operations for managing staff/customers within their own tenant. / TR: COMPANY_ADMIN'in kendi kiracısındaki personel/müşterileri yönetmesi için operasyonlar. */
public interface UserService {
    UserResponseDTO createUser(UserCreateDTO dto);
    List<UserResponseDTO> getCompanyUsers(Role roleFilter);
    UserResponseDTO setUserActiveStatus(Long userId, boolean active);
}
