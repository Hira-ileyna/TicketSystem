package com.ticketsystem.service;

import com.ticketsystem.dto.PageResponseDTO;
import com.ticketsystem.dto.ticket.TicketCreateDTO;
import com.ticketsystem.dto.ticket.TicketNoteCreateDTO;
import com.ticketsystem.dto.ticket.TicketResponseDTO;
import com.ticketsystem.dto.ticket.TicketUpdateStatusDTO;
import com.ticketsystem.entity.enums.TicketStatus;

/**
 * EN: Core ticket lifecycle operations - creation, pool listing, claiming, status transitions,
 *     and note-taking. Every method is implicitly scoped to the caller's company (tenant).
 * TR: Ana ticket yaşam döngüsü operasyonları - oluşturma, havuz listeleme, üstlenme, durum
 *     geçişleri ve not ekleme. Her metot, çağıranın firmasına (kiracı) örtük olarak bağlıdır.
 */
public interface TicketService {

    TicketResponseDTO createTicket(TicketCreateDTO dto);

    PageResponseDTO<TicketResponseDTO> getTicketPool(int page, int size);

    PageResponseDTO<TicketResponseDTO> getMyAssignedTickets(int page, int size);

    PageResponseDTO<TicketResponseDTO> getMyCreatedTickets(int page, int size);

    PageResponseDTO<TicketResponseDTO> getAllCompanyTickets(TicketStatus statusFilter, int page, int size);

    TicketResponseDTO getTicketById(Long ticketId);

    TicketResponseDTO claimTicket(Long ticketId);

    TicketResponseDTO updateTicketStatus(Long ticketId, TicketUpdateStatusDTO dto);

    TicketResponseDTO addNote(Long ticketId, TicketNoteCreateDTO dto);

    TicketResponseDTO assignTicket(Long ticketId, Long employeeId);
}
