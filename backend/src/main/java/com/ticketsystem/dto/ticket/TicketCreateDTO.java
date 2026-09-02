package com.ticketsystem.dto.ticket;

import com.ticketsystem.entity.enums.TicketPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** EN: Request body used by CUSTOMER (or COMPANY_ADMIN) to open a new ticket. / TR: CUSTOMER (veya COMPANY_ADMIN) tarafından yeni bir ticket açmak için kullanılan istek gövdesi. */
@Data
public class TicketCreateDTO {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Priority is required")
    private TicketPriority priority;
}
