package com.ticketsystem.service;

import com.ticketsystem.dto.auth.LoginRequestDTO;
import com.ticketsystem.dto.auth.LoginResponseDTO;

/** EN: Handles authentication and login token issuance. / TR: Kimlik doğrulama ve login token üretimini yönetir. */
public interface AuthService {
    LoginResponseDTO login(LoginRequestDTO request);
}
