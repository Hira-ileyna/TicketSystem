package com.ticketsystem.repository;

import com.ticketsystem.entity.User;
import com.ticketsystem.entity.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * EN: Data access for User records. Company-scoped finder methods enforce tenant isolation
 *     at the query level, as required for COMPANY_ADMIN / EMPLOYEE / CUSTOMER visibility rules.
 * TR: User kayıtları için veri erişimi. Şirket bazlı (company-scoped) sorgu metotları,
 *     COMPANY_ADMIN / EMPLOYEE / CUSTOMER görünürlük kuralları için kiracı izolasyonunu sağlar.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("SELECT u FROM User u WHERE u.company.id = :companyId")
    List<User> findAllByCompanyId(@Param("companyId") Long companyId);

    @Query("SELECT u FROM User u WHERE u.company.id = :companyId AND u.role = :role")
    List<User> findAllByCompanyIdAndRole(@Param("companyId") Long companyId, @Param("role") Role role);
    
}
