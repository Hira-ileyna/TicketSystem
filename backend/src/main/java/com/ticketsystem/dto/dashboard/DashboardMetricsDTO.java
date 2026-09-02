package com.ticketsystem.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * EN: Aggregated metrics shown on the COMPANY_ADMIN analytics dashboard.
 * TR: COMPANY_ADMIN analitik dashboard'unda gösterilen toplu (aggregated) metrikler.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardMetricsDTO {
    private long totalTickets;
    private long openTickets;
    private long inProgressTickets;
    private long resolvedTickets;
    private long closedTickets;

    // EN: Average resolution time across resolved tickets, in minutes
    // TR: Çözülmüş ticketlar için ortalama çözüm süresi, dakika cinsinden
    private Double averageResolutionTimeMinutes;

    private List<EmployeeWorkloadDTO> employeeWorkload;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EmployeeWorkloadDTO {
        private Long employeeId;
        private String employeeName;
        private long activeTicketCount;
    }
}
