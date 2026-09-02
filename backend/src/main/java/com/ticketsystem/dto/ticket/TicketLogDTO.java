package com.ticketsystem.dto.ticket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** EN: A single activity/history entry shown in the ticket detail timeline. / TR: Ticket detay zaman çizelgesinde gösterilen tekil aktivite/geçmiş kaydı. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketLogDTO {
    private Long id;
    private Long userId;
    private String userName;
    private String action;
    private String note;
    private LocalDateTime createdAt;
}
