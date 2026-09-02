package com.ticketsystem.service.impl;

import com.ticketsystem.dto.auth.LoginRequestDTO;
import com.ticketsystem.dto.auth.LoginResponseDTO;
import com.ticketsystem.entity.User;
import com.ticketsystem.repository.UserRepository;
import com.ticketsystem.security.JwtUtil;
import com.ticketsystem.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * EN: Authenticates users via Spring Security's AuthenticationManager (delegates password
 *     check to BCrypt through DaoAuthenticationProvider) and issues a JWT on success.
 * TR: Kullanıcıları Spring Security'nin AuthenticationManager'ı üzerinden doğrular (şifre
 *     kontrolünü DaoAuthenticationProvider aracılığıyla BCrypt'e devreder) ve başarı halinde JWT üretir.
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional(readOnly = true)
    public LoginResponseDTO login(LoginRequestDTO request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (org.springframework.security.core.AuthenticationException ex) {
            throw new BadCredentialsException("Invalid email or password");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!user.isActive()) {
            throw new BadCredentialsException("This account has been deactivated");
        }

        String token = jwtUtil.generateToken(user);

        return LoginResponseDTO.builder()
                .token(token)
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .companyId(user.getCompanyId())
                .companyName(user.getCompany() != null ? user.getCompany().getName() : null)
                .build();
    }
}
