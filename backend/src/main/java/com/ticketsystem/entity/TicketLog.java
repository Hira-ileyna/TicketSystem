package com.ticketsystem.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * EN: Audit/history entry for a Ticket - records every action taken (claim, status change,
 *     note added, resolved, etc.) forming the activity feed shown in the ticket detail view.
 * TR: Bir Ticket için denetim/geçmiş kaydı - yapılan her aksiyonu (üstlenme, durum değişikliği,
 *     not ekleme, çözümleme vb.) kaydeder ve ticket detay ekranındaki aktivite akışını oluşturur.
 */
@Entity
@Table(name = "ticket_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    @ToString.Exclude
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // EN: Short machine-readable action code, e.g. "CLAIMED", "STATUS_CHANGED", "NOTE_ADDED"
    // TR: Kısa, makine tarafından okunabilir aksiyon kodu, örn. "CLAIMED", "STATUS_CHANGED", "NOTE_ADDED"
    @Column(nullable = false, length = 50)
    private String action;

    @Column(columnDefinition = "TEXT")
    private String note;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
