package com.ticketsystem.service.impl;

import com.ticketsystem.dto.user.UserCreateDTO;
import com.ticketsystem.dto.user.UserResponseDTO;
import com.ticketsystem.entity.Company;
import com.ticketsystem.entity.User;
import com.ticketsystem.entity.enums.Role;
import com.ticketsystem.entity.enums.TicketStatus;
import com.ticketsystem.exception.BusinessRuleException;
import com.ticketsystem.exception.DuplicateResourceException;
import com.ticketsystem.exception.ResourceNotFoundException;
import com.ticketsystem.repository.CompanyRepository;
import com.ticketsystem.repository.TicketRepository;
import com.ticketsystem.repository.UserRepository;
import com.ticketsystem.security.TenantContext;
import com.ticketsystem.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * EN: Implements COMPANY_ADMIN staff/customer management, always scoped to the caller's
 *     own company via TenantContext so one tenant can never see or modify another's users.
 * TR: COMPANY_ADMIN'in personel/müşteri yönetimini uygular; TenantContext aracılığıyla her
 *     zaman çağıranın kendi firmasına bağlıdır, böylece bir kiracı diğerinin kullanıcılarını
 *     asla göremez veya değiştiremez.
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final TicketRepository ticketRepository;
    private final PasswordEncoder passwordEncoder;
    private final TenantContext tenantContext;

    @Override
    @Transactional
    public UserResponseDTO createUser(UserCreateDTO dto) {
        if (dto.getRole() != Role.ROLE_EMPLOYEE && dto.getRole() != Role.ROLE_CUSTOMER) {
            throw new BusinessRuleException("Company admins may only create EMPLOYEE or CUSTOMER accounts");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("A user with email '" + dto.getEmail() + "' already exists");
        }

        Long companyId = tenantContext.getCurrentCompanyId();
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + companyId));

        User user = User.builder()
                .fullName(dto.getFullName())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(dto.getRole())
                .company(company)
                .isActive(true)
                .build();

        return toResponseDTO(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDTO> getCompanyUsers(Role roleFilter) {
        Long companyId = tenantContext.getCurrentCompanyId();

        List<User> users = roleFilter != null
                ? userRepository.findAllByCompanyIdAndRole(companyId, roleFilter)
                : userRepository.findAllByCompanyId(companyId);

        return users.stream().map(this::toResponseDTO).toList();
    }

    @Override
    @Transactional
    public UserResponseDTO setUserActiveStatus(Long userId, boolean active) {
        Long companyId = tenantContext.getCurrentCompanyId();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // EN: Tenant isolation guard - a company admin can only touch their own company's users
        // TR: Kiracı izolasyon kontrolü - bir firma admini sadece kendi firmasının kullanıcılarına dokunabilir
        if (!companyId.equals(user.getCompanyId())) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }

        user.setActive(active);
        return toResponseDTO(userRepository.save(user));
    }

    private UserResponseDTO toResponseDTO(User user) {
        long openTicketCount = 0;
        if (user.getRole() == Role.ROLE_EMPLOYEE) {
            openTicketCount = ticketRepository
                    .findAllByCompanyIdAndAssignedToId(user.getCompanyId(), user.getId(), org.springframework.data.domain.Pageable.unpaged())
                    .stream()
                    .filter(t -> t.getStatus() == TicketStatus.OPEN || t.getStatus() == TicketStatus.IN_PROGRESS)
                    .count();
        }

        return UserResponseDTO.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .companyId(user.getCompanyId())
                .companyName(user.getCompany() != null ? user.getCompany().getName() : null)
                .isActive(user.isActive())
                .createdAt(user.getCreatedAt())
                .openTicketCount(openTicketCount)
                .build();
    }
}
