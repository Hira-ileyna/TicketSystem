package com.ticketsystem.controller;

import com.ticketsystem.dto.PageResponseDTO;
import com.ticketsystem.dto.ticket.*;
import com.ticketsystem.entity.enums.TicketStatus;
import com.ticketsystem.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * EN: Core ticket endpoints shared by COMPANY_ADMIN, EMPLOYEE and CUSTOMER, with role checks
 *     applied per-method via @PreAuthorize. Tenant isolation itself is enforced in the service layer.
 * TR: COMPANY_ADMIN, EMPLOYEE ve CUSTOMER tarafından paylaşılan ana ticket uç noktaları;
 *     rol kontrolleri her metotta @PreAuthorize ile uygulanır. Kiracı izolasyonu servis katmanında sağlanır.
 */
@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Tag(name = "Tickets", description = "Ticket lifecycle: create, pool, claim, status updates, notes")
@SecurityRequirement(name = "bearerAuth")
public class TicketController {

    private final TicketService ticketService;

    @PostMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'COMPANY_ADMIN')")
    @Operation(summary = "Open a new support ticket")
    public ResponseEntity<TicketResponseDTO> createTicket(@Valid @RequestBody TicketCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ticketService.createTicket(dto));
    }

    @GetMapping("/pool")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'COMPANY_ADMIN')")
    @Operation(summary = "List unassigned OPEN tickets available to claim")
    public ResponseEntity<PageResponseDTO<TicketResponseDTO>> getTicketPool(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ticketService.getTicketPool(page, size));
    }

    @GetMapping("/my-assigned")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @Operation(summary = "List tickets currently assigned to the logged-in employee")
    public ResponseEntity<PageResponseDTO<TicketResponseDTO>> getMyAssignedTickets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ticketService.getMyAssignedTickets(page, size));
    }

    @GetMapping("/my-requests")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "List tickets created by the logged-in customer")
    public ResponseEntity<PageResponseDTO<TicketResponseDTO>> getMyCreatedTickets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ticketService.getMyCreatedTickets(page, size));
    }

    @GetMapping
    @PreAuthorize("hasRole('COMPANY_ADMIN')")
    @Operation(summary = "List all tickets in the company, optionally filtered by status")
    public ResponseEntity<PageResponseDTO<TicketResponseDTO>> getAllCompanyTickets(
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ticketService.getAllCompanyTickets(status, page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get full ticket details including activity log")
    public ResponseEntity<TicketResponseDTO> getTicketById(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.getTicketById(id));
    }

    @PostMapping("/{id}/claim")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @Operation(summary = "Claim an unassigned ticket from the pool")
    public ResponseEntity<TicketResponseDTO> claimTicket(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.claimTicket(id));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'COMPANY_ADMIN')")
    @Operation(summary = "Update ticket status (OPEN -> IN_PROGRESS -> RESOLVED -> CLOSED)")
    public ResponseEntity<TicketResponseDTO> updateStatus(
            @PathVariable Long id, @Valid @RequestBody TicketUpdateStatusDTO dto) {
        return ResponseEntity.ok(ticketService.updateTicketStatus(id, dto));
    }

    @PostMapping("/{id}/notes")
    @Operation(summary = "Add a note/comment to a ticket's activity log")
    public ResponseEntity<TicketResponseDTO> addNote(
            @PathVariable Long id, @Valid @RequestBody TicketNoteCreateDTO dto) {
        return ResponseEntity.ok(ticketService.addNote(id, dto));
    }

    @PatchMapping("/{id}/assign")
    @PreAuthorize("hasRole('COMPANY_ADMIN')")
    @Operation(summary = "Manually assign or reassign a ticket to a specific employee")
    public ResponseEntity<TicketResponseDTO> assignTicket(
            @PathVariable Long id, @RequestParam Long employeeId) {
        return ResponseEntity.ok(ticketService.assignTicket(id, employeeId));
    }
}
