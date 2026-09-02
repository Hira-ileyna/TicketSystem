package com.ticketsystem.service.impl;

import com.ticketsystem.dto.dashboard.DashboardMetricsDTO;
import com.ticketsystem.entity.Ticket;
import com.ticketsystem.entity.enums.TicketStatus;
import com.ticketsystem.repository.TicketRepository;
import com.ticketsystem.security.TenantContext;
import com.ticketsystem.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;

/**
 * EN: Computes the COMPANY_ADMIN dashboard metrics (ticket counts by status, average
 *     resolution time, and per-employee active workload) - all scoped to the caller's company.
 * TR: COMPANY_ADMIN dashboard metriklerini hesaplar (duruma göre ticket sayıları, ortalama
 *     çözüm süresi ve çalışan bazlı aktif iş yükü) - tümü çağıranın firmasına bağlıdır.
 */
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final TicketRepository ticketRepository;
    private final TenantContext tenantContext;

    @Override
    @Transactional(readOnly = true)
    public DashboardMetricsDTO getMetrics() {
        Long companyId = tenantContext.getCurrentCompanyId();

        long total = ticketRepository.countAllByCompanyId(companyId);
        long open = ticketRepository.countAllByCompanyIdAndStatus(companyId, TicketStatus.OPEN);
        long inProgress = ticketRepository.countAllByCompanyIdAndStatus(companyId, TicketStatus.IN_PROGRESS);
        long resolved = ticketRepository.countAllByCompanyIdAndStatus(companyId, TicketStatus.RESOLVED);
        long closed = ticketRepository.countAllByCompanyIdAndStatus(companyId, TicketStatus.CLOSED);

        Double avgResolutionMinutes = computeAverageResolutionMinutes(companyId);

        List<DashboardMetricsDTO.EmployeeWorkloadDTO> workload =
                ticketRepository.findWorkloadDistributionByCompanyId(companyId).stream()
                        .map(row -> DashboardMetricsDTO.EmployeeWorkloadDTO.builder()
                                .employeeId((Long) row[0])
                                .employeeName((String) row[1])
                                .activeTicketCount((Long) row[2])
                                .build())
                        .toList();

        return DashboardMetricsDTO.builder()
                .totalTickets(total)
                .openTickets(open)
                .inProgressTickets(inProgress)
                .resolvedTickets(resolved)
                .closedTickets(closed)
                .averageResolutionTimeMinutes(avgResolutionMinutes)
                .employeeWorkload(workload)
                .build();
    }

    private Double computeAverageResolutionMinutes(Long companyId) {
        // EN: Pull resolved+closed tickets and average their (resolvedAt - createdAt) delta.
        //     For very large datasets this should move to a SQL AVG() query instead.
        // TR: Çözülmüş+kapatılmış ticketları çekip (resolvedAt - createdAt) farklarının
        //     ortalamasını alır. Çok büyük veri setlerinde bu bir SQL AVG() sorgusuna taşınmalıdır.
        List<Ticket> resolvedTickets = ticketRepository
                .findAllByCompanyIdAndStatus(companyId, TicketStatus.RESOLVED, org.springframework.data.domain.Pageable.unpaged())
                .getContent();
        List<Ticket> closedTickets = ticketRepository
                .findAllByCompanyIdAndStatus(companyId, TicketStatus.CLOSED, org.springframework.data.domain.Pageable.unpaged())
                .getContent();

        List<Ticket> all = new java.util.ArrayList<>();
        all.addAll(resolvedTickets);
        all.addAll(closedTickets);

        return all.stream()
                .filter(t -> t.getResolvedAt() != null)
                .mapToLong(t -> Duration.between(t.getCreatedAt(), t.getResolvedAt()).toMinutes())
                .average()
                .stream().boxed().findFirst()
                .orElse(null);
    }
}
