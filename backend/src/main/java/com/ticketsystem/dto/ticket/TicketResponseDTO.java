package com.ticketsystem.dto.ticket;

import com.ticketsystem.entity.enums.TicketPriority;
import com.ticketsystem.entity.enums.TicketStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/** EN: Full ticket representation returned to clients, including its activity log. / TR: Aktivite geçmişi dahil, istemciye döndürülen tam ticket temsili. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketResponseDTO {
    private Long id;
    private String title;
    private String description;
    private TicketStatus status;
    private TicketPriority priority;

    private Long companyId;

    private Long createdById;
    private String createdByName;

    private Long assignedToId;
    private String assignedToName;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;

    // EN: Resolution time in minutes, computed when resolvedAt is present - used for SLA reporting
    // TR: resolvedAt mevcut olduğunda hesaplanan çözüm süresi (dakika) - SLA raporlaması için kullanılır
    private Long resolutionTimeMinutes;

    private List<TicketLogDTO> logs;
}
