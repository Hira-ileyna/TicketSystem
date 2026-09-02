package com.ticketsystem.dto.ticket;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** EN: Request body for adding a free-form note/comment to a ticket's activity log. / TR: Ticket aktivite geçmişine serbest metin not/yorum eklemek için istek gövdesi. */
@Data
public class TicketNoteCreateDTO {

    @NotBlank(message = "Note text is required")
    private String note;
}
