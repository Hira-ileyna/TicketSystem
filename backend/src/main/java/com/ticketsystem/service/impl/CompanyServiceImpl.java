package com.ticketsystem.service.impl;

import com.ticketsystem.dto.company.CompanyCreateDTO;
import com.ticketsystem.dto.company.CompanyResponseDTO;
import com.ticketsystem.entity.Company;
import com.ticketsystem.entity.User;
import com.ticketsystem.entity.enums.Role;
import com.ticketsystem.exception.DuplicateResourceException;
import com.ticketsystem.exception.ResourceNotFoundException;
import com.ticketsystem.repository.CompanyRepository;
import com.ticketsystem.repository.TicketRepository;
import com.ticketsystem.repository.UserRepository;
import com.ticketsystem.service.CompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * EN: Implements SUPER_ADMIN tenant management - creating a company also provisions its
 *     first COMPANY_ADMIN account atomically (single transaction).
 * TR: SUPER_ADMIN kiracı yönetimini uygular - bir firma oluşturulurken ilk COMPANY_ADMIN
 *     hesabı da aynı işlem (transaction) içinde atomik olarak oluşturulur.
 */
@Service
@RequiredArgsConstructor
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public CompanyResponseDTO createCompany(CompanyCreateDTO dto) {
        if (companyRepository.existsByCode(dto.getCode())) {
            throw new DuplicateResourceException("A company with code '" + dto.getCode() + "' already exists");
        }
        if (userRepository.existsByEmail(dto.getAdminEmail())) {
            throw new DuplicateResourceException("A user with email '" + dto.getAdminEmail() + "' already exists");
        }

        Company company = Company.builder()
                .name(dto.getName())
                .code(dto.getCode())
                .contactEmail(dto.getContactEmail())
                .phone(dto.getPhone())
                .isActive(true)
                .build();
        company = companyRepository.save(company);

        User admin = User.builder()
                .fullName(dto.getAdminFullName())
                .email(dto.getAdminEmail())
                .password(passwordEncoder.encode(dto.getAdminPassword()))
                .role(Role.ROLE_COMPANY_ADMIN)
                .company(company)
                .isActive(true)
                .build();
        userRepository.save(admin);

        return toResponseDTO(company);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompanyResponseDTO> getAllCompanies() {
        return companyRepository.findAll().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CompanyResponseDTO getCompanyById(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
        return toResponseDTO(company);
    }

    @Override
    @Transactional
    public CompanyResponseDTO setCompanyActiveStatus(Long id, boolean active) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
        company.setActive(active);
        return toResponseDTO(companyRepository.save(company));
    }

    private CompanyResponseDTO toResponseDTO(Company company) {
        long totalUsers = userRepository.findAllByCompanyId(company.getId()).size();
        long totalTickets = ticketRepository.countAllByCompanyId(company.getId());

        return CompanyResponseDTO.builder()
                .id(company.getId())
                .name(company.getName())
                .code(company.getCode())
                .contactEmail(company.getContactEmail())
                .phone(company.getPhone())
                .isActive(company.isActive())
                .createdAt(company.getCreatedAt())
                .totalUsers(totalUsers)
                .totalTickets(totalTickets)
                .build();
    }
}
