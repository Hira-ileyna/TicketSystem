package com.ticketsystem.entity;

import com.ticketsystem.entity.enums.TicketPriority;
import com.ticketsystem.entity.enums.TicketStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * EN: Core support ticket entity. Always scoped to a Company (tenant isolation) and
 *     tracked through status transitions OPEN -> IN_PROGRESS -> RESOLVED -> CLOSED.
 * TR: Ana destek ticket varlığı. Her zaman bir Company'ye bağlıdır (kiracı izolasyonu)
 *     ve OPEN -> IN_PROGRESS -> RESOLVED -> CLOSED durum geçişleriyle takip edilir.
 */
@Entity
@Table(name = "tickets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private TicketStatus status = TicketStatus.OPEN;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private TicketPriority priority = TicketPriority.MEDIUM;

    // EN: Tenant isolation key - every query MUST filter by this field
    // TR: Kiracı izolasyon anahtarı - her sorgu MUTLAKA bu alana göre filtrelenmelidir
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    // EN: Null until an employee claims the ticket from the pool
    // TR: Bir çalışan havuzdan ticket'ı üstlenene kadar null kalır
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to_id")
    private User assignedTo;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    private List<TicketLog> logs = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // EN: Helper to keep the bidirectional relation consistent
    // TR: Çift yönlü ilişkiyi tutarlı tutmak için yardımcı metot
    public void addLog(TicketLog log) {
        logs.add(log);
        log.setTicket(this);
    }
}
