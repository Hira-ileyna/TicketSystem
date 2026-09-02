package com.ticketsystem.repository;

import com.ticketsystem.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * EN: Data access for Company (tenant) records - platform-level, used mainly by SUPER_ADMIN flows.
 * TR: Company (kiracı) kayıtları için veri erişimi - platform seviyesinde, çoğunlukla SUPER_ADMIN akışlarında kullanılır.
 */
public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findByCode(String code);

    boolean existsByCode(String code);

    boolean existsByContactEmail(String contactEmail);
}
