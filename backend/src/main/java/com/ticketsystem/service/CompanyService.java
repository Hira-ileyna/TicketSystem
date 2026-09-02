package com.ticketsystem.service;

import com.ticketsystem.dto.company.CompanyCreateDTO;
import com.ticketsystem.dto.company.CompanyResponseDTO;

import java.util.List;

/** EN: SUPER_ADMIN operations for managing tenant companies. / TR: Kiracı firmaları yönetmek için SUPER_ADMIN operasyonları. */
public interface CompanyService {
    CompanyResponseDTO createCompany(CompanyCreateDTO dto);
    List<CompanyResponseDTO> getAllCompanies();
    CompanyResponseDTO getCompanyById(Long id);
    CompanyResponseDTO setCompanyActiveStatus(Long id, boolean active);
}
