package com.ticketsystem.repository;

import com.ticketsystem.entity.Ticket;
import com.ticketsystem.entity.enums.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * EN: Data access for Ticket records. EVERY method here is company-scoped (companyId parameter)
 *     to guarantee strict multi-tenant data isolation at the database query level.
 * TR: Ticket kayıtları için veri erişimi. BURADAKİ HER METOT şirket bazlıdır (companyId parametresi)
 *     ve veritabanı sorgusu seviyesinde katı çoklu kiracı (multi-tenant) veri izolasyonunu garanti eder.
 */
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // EN: Fetch a single ticket but ONLY if it belongs to the given company - prevents
    //     cross-tenant access even if an attacker guesses another company's ticket ID.
    // TR: Tek bir ticket'ı getirir ama SADECE belirtilen şirkete aitse - bir saldırganın
    //     başka bir firmanın ticket ID'sini tahmin etmesi durumunda dahi erişimi engeller.
    Optional<Ticket> findByIdAndCompanyId(Long id, Long companyId);

    Page<Ticket> findAllByCompanyId(Long companyId, Pageable pageable);

    Page<Ticket> findAllByCompanyIdAndStatus(Long companyId, TicketStatus status, Pageable pageable);

    // EN: Unassigned pool - tickets open for any employee of the company to claim
    // TR: Atanmamış havuz - firmanın herhangi bir çalışanının üstlenebileceği açık ticketlar
    Page<Ticket> findAllByCompanyIdAndAssignedToIsNullAndStatus(
            Long companyId, TicketStatus status, Pageable pageable);

    // EN: Tickets currently assigned to a specific employee ("My Tickets" view)
    // TR: Belirli bir çalışana atanmış ticketlar ("Üzerimdeki İşler" görünümü)
    Page<Ticket> findAllByCompanyIdAndAssignedToId(Long companyId, Long assignedToId, Pageable pageable);

    // EN: Tickets created by a specific customer ("My Requests" view)
    // TR: Belirli bir müşteri tarafından açılan ticketlar ("Taleplerim" görünümü)
    Page<Ticket> findAllByCompanyIdAndCreatedById(Long companyId, Long createdById, Pageable pageable);

    long countAllByCompanyIdAndStatus(Long companyId, TicketStatus status);

    long countAllByCompanyId(Long companyId);

    // EN: Employee workload distribution for the dashboard analytics
    // TR: Dashboard analitiği için çalışan iş yükü dağılımı
    @Query("""
            SELECT t.assignedTo.id, t.assignedTo.fullName, COUNT(t)
            FROM Ticket t
            WHERE t.company.id = :companyId AND t.assignedTo IS NOT NULL
              AND t.status IN ('OPEN', 'IN_PROGRESS')
            GROUP BY t.assignedTo.id, t.assignedTo.fullName
            """)
    List<Object[]> findWorkloadDistributionByCompanyId(@Param("companyId") Long companyId);
}
