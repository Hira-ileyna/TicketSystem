package com.ticketsystem.service.impl;

import com.ticketsystem.dto.PageResponseDTO;
import com.ticketsystem.dto.ticket.*;
import com.ticketsystem.entity.Company;
import com.ticketsystem.entity.Ticket;
import com.ticketsystem.entity.TicketLog;
import com.ticketsystem.entity.User;
import com.ticketsystem.entity.enums.Role;
import com.ticketsystem.entity.enums.TicketStatus;
import com.ticketsystem.exception.BusinessRuleException;
import com.ticketsystem.exception.ResourceNotFoundException;
import com.ticketsystem.repository.CompanyRepository;
import com.ticketsystem.repository.TicketRepository;
import com.ticketsystem.repository.UserRepository;
import com.ticketsystem.security.TenantContext;
import com.ticketsystem.security.UserPrincipal;
import com.ticketsystem.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * EN: Core ticket lifecycle business logic. Every read/write is anchored to the current
 *     user's companyId (via TenantContext) so tenant data never crosses boundaries, and
 *     every state transition is validated against the OPEN -> IN_PROGRESS -> RESOLVED -> CLOSED rules.
 * TR: Ana ticket yaşam döngüsü iş mantığı. Her okuma/yazma, mevcut kullanıcının companyId'sine
 *     (TenantContext üzerinden) bağlıdır - böylece kiracı verisi asla sınırları aşmaz - ve her
 *     durum geçişi OPEN -> IN_PROGRESS -> RESOLVED -> CLOSED kurallarına göre doğrulanır.
 */
@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final TenantContext tenantContext;

    @Override
    @Transactional
    public TicketResponseDTO createTicket(TicketCreateDTO dto) {
        UserPrincipal current = tenantContext.getCurrentUser();
        Long companyId = tenantContext.getCurrentCompanyId();

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        User createdBy = userRepository.findById(current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Ticket ticket = Ticket.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .priority(dto.getPriority())
                .status(TicketStatus.OPEN)
                .company(company)
                .createdBy(createdBy)
                .build();

        ticket.addLog(TicketLog.builder()
                .user(createdBy)
                .action("CREATED")
                .note("Ticket created")
                .build());

        return toResponseDTO(ticketRepository.save(ticket));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<TicketResponseDTO> getTicketPool(int page, int size) {
        Long companyId = tenantContext.getCurrentCompanyId();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Ticket> pool = ticketRepository.findAllByCompanyIdAndAssignedToIsNullAndStatus(
                companyId, TicketStatus.OPEN, pageable);

        return PageResponseDTO.from(pool.map(this::toResponseDTO));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<TicketResponseDTO> getMyAssignedTickets(int page, int size) {
        Long companyId = tenantContext.getCurrentCompanyId();
        Long userId = tenantContext.getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "updatedAt"));

        Page<Ticket> tickets = ticketRepository.findAllByCompanyIdAndAssignedToId(companyId, userId, pageable);
        return PageResponseDTO.from(tickets.map(this::toResponseDTO));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<TicketResponseDTO> getMyCreatedTickets(int page, int size) {
        Long companyId = tenantContext.getCurrentCompanyId();
        Long userId = tenantContext.getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Ticket> tickets = ticketRepository.findAllByCompanyIdAndCreatedById(companyId, userId, pageable);
        return PageResponseDTO.from(tickets.map(this::toResponseDTO));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<TicketResponseDTO> getAllCompanyTickets(TicketStatus statusFilter, int page, int size) {
        Long companyId = tenantContext.getCurrentCompanyId();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Ticket> tickets = statusFilter != null
                ? ticketRepository.findAllByCompanyIdAndStatus(companyId, statusFilter, pageable)
                : ticketRepository.findAllByCompanyId(companyId, pageable);

        return PageResponseDTO.from(tickets.map(this::toResponseDTO));
    }

    @Override
    @Transactional(readOnly = true)
    public TicketResponseDTO getTicketById(Long ticketId) {
        return toResponseDTO(getOwnedTicketOrThrow(ticketId));
    }

    @Override
    @Transactional
    public TicketResponseDTO claimTicket(Long ticketId) {
        UserPrincipal current = tenantContext.getCurrentUser();
        Ticket ticket = getOwnedTicketOrThrow(ticketId);

        if (ticket.getAssignedTo() != null) {
            throw new BusinessRuleException("This ticket has already been claimed by another employee");
        }
        if (ticket.getStatus() != TicketStatus.OPEN) {
            throw new BusinessRuleException("Only OPEN tickets can be claimed");
        }

        User employee = userRepository.findById(current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        ticket.setAssignedTo(employee);
        ticket.setStatus(TicketStatus.IN_PROGRESS);
        ticket.addLog(TicketLog.builder()
                .user(employee)
                .action("CLAIMED")
                .note(employee.getFullName() + " claimed this ticket")
                .build());

        return toResponseDTO(ticketRepository.save(ticket));
    }

    @Override
    @Transactional
    public TicketResponseDTO updateTicketStatus(Long ticketId, TicketUpdateStatusDTO dto) {
        UserPrincipal current = tenantContext.getCurrentUser();
        Ticket ticket = getOwnedTicketOrThrow(ticketId);

        validateStatusTransition(ticket.getStatus(), dto.getStatus());

        // EN: Employees may only change status on tickets assigned to them
        // TR: Çalışanlar sadece kendilerine atanan ticketların durumunu değiştirebilir
        if ("ROLE_EMPLOYEE".equals(current.getRole())
                && (ticket.getAssignedTo() == null || !ticket.getAssignedTo().getId().equals(current.getId()))) {
            throw new BusinessRuleException("You may only update tickets assigned to you");
        }

        User actor = userRepository.findById(current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        ticket.setStatus(dto.getStatus());
        if (dto.getStatus() == TicketStatus.RESOLVED && ticket.getResolvedAt() == null) {
            ticket.setResolvedAt(LocalDateTime.now());
        }

        ticket.addLog(TicketLog.builder()
                .user(actor)
                .action("STATUS_CHANGED")
                .note("Status changed to " + dto.getStatus()
                        + (dto.getNote() != null && !dto.getNote().isBlank() ? " - " + dto.getNote() : ""))
                .build());

        return toResponseDTO(ticketRepository.save(ticket));
    }

    @Override
    @Transactional
    public TicketResponseDTO addNote(Long ticketId, TicketNoteCreateDTO dto) {
        UserPrincipal current = tenantContext.getCurrentUser();
        Ticket ticket = getOwnedTicketOrThrow(ticketId);

        User actor = userRepository.findById(current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        ticket.addLog(TicketLog.builder()
                .user(actor)
                .action("NOTE_ADDED")
                .note(dto.getNote())
                .build());

        return toResponseDTO(ticketRepository.save(ticket));
    }

    @Override
    @Transactional
    public TicketResponseDTO assignTicket(Long ticketId, Long employeeId) {
        // EN: Used by COMPANY_ADMIN to manually assign/reassign a ticket to a specific employee
        // TR: COMPANY_ADMIN'in bir ticket'ı belirli bir çalışana manuel atamak/yeniden atamak için kullanılır
        UserPrincipal current = tenantContext.getCurrentUser();
        Long companyId = tenantContext.getCurrentCompanyId();
        Ticket ticket = getOwnedTicketOrThrow(ticketId);

        User employee = userRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));

        if (!companyId.equals(employee.getCompanyId()) || employee.getRole() != Role.ROLE_EMPLOYEE) {
            throw new BusinessRuleException("Target user must be an active employee of your company");
        }

        User actor = userRepository.findById(current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        ticket.setAssignedTo(employee);
        if (ticket.getStatus() == TicketStatus.OPEN) {
            ticket.setStatus(TicketStatus.IN_PROGRESS);
        }
        ticket.addLog(TicketLog.builder()
                .user(actor)
                .action("ASSIGNED")
                .note("Assigned to " + employee.getFullName() + " by " + actor.getFullName())
                .build());

        return toResponseDTO(ticketRepository.save(ticket));
    }

    // ----------------------------------------------------------------------------------
    // EN: Private helpers / TR: Yardımcı (private) metotlar
    // ----------------------------------------------------------------------------------

    private Ticket getOwnedTicketOrThrow(Long ticketId) {
        Long companyId = tenantContext.getCurrentCompanyId();
        return ticketRepository.findByIdAndCompanyId(ticketId, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));
    }

    private void validateStatusTransition(TicketStatus from, TicketStatus to) {
        boolean valid = switch (from) {
            case OPEN -> to == TicketStatus.IN_PROGRESS;
            case IN_PROGRESS -> to == TicketStatus.RESOLVED || to == TicketStatus.OPEN;
            case RESOLVED -> to == TicketStatus.CLOSED || to == TicketStatus.IN_PROGRESS;
            case CLOSED -> false;
        };
        if (!valid) {
            throw new BusinessRuleException("Invalid status transition from " + from + " to " + to);
        }
    }

    private TicketResponseDTO toResponseDTO(Ticket ticket) {
        Long resolutionMinutes = null;
        if (ticket.getResolvedAt() != null) {
            resolutionMinutes = Duration.between(ticket.getCreatedAt(), ticket.getResolvedAt()).toMinutes();
        }

        List<TicketLogDTO> logDTOs = ticket.getLogs().stream()
                .sorted((a, b) -> a.getCreatedAt().compareTo(b.getCreatedAt()))
                .map(l -> TicketLogDTO.builder()
                        .id(l.getId())
                        .userId(l.getUser().getId())
                        .userName(l.getUser().getFullName())
                        .action(l.getAction())
                        .note(l.getNote())
                        .createdAt(l.getCreatedAt())
                        .build())
                .toList();

        return TicketResponseDTO.builder()
                .id(ticket.getId())
                .title(ticket.getTitle())
                .description(ticket.getDescription())
                .status(ticket.getStatus())
                .priority(ticket.getPriority())
                .companyId(ticket.getCompany().getId())
                .createdById(ticket.getCreatedBy().getId())
                .createdByName(ticket.getCreatedBy().getFullName())
                .assignedToId(ticket.getAssignedTo() != null ? ticket.getAssignedTo().getId() : null)
                .assignedToName(ticket.getAssignedTo() != null ? ticket.getAssignedTo().getFullName() : null)
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .resolvedAt(ticket.getResolvedAt())
                .resolutionTimeMinutes(resolutionMinutes)
                .logs(logDTOs)
                .build();
    }
}
