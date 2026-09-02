package com.ticketsystem.repository;

import com.ticketsystem.entity.TicketLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * EN: Data access for TicketLog (activity/history) records tied to a Ticket.
 * TR: Bir Ticket'a bağlı TicketLog (aktivite/geçmiş) kayıtları için veri erişimi.
 */
public interface TicketLogRepository extends JpaRepository<TicketLog, Long> {

    List<TicketLog> findAllByTicketIdOrderByCreatedAtAsc(Long ticketId);
}
