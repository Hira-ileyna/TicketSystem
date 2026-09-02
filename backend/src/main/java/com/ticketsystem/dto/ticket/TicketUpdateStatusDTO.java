package com.ticketsystem.dto.ticket;

import com.ticketsystem.entity.enums.TicketStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** EN: Request body for updating a ticket's status (with an optional resolution note). / TR: Ticket durumunu güncellemek için istek gövdesi (opsiyonel çözüm notu ile). */
@Data
public class TicketUpdateStatusDTO {

    @NotNull(message = "Status is required")
    private TicketStatus status;

    private String note; // EN: optional note explaining the transition / TR: geçişi açıklayan opsiyonel not
}
