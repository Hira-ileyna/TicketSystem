package com.ticketsystem.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * EN: Represents a tenant (client company) in the multi-tenant SaaS system.
 *     Every User and Ticket belongs to exactly one Company for data isolation.
 * TR: Çok kiracılı (multi-tenant) SaaS sistemindeki bir kiracıyı (müşteri firmayı) temsil eder.
 *     Veri izolasyonu için her User ve Ticket tam olarak bir Company'ye bağlıdır.
 */
@Entity
@Table(name = "companies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    // EN: Unique short code used for tenant identification (e.g. "ACME01")
    // TR: Kiracı tanımlaması için kullanılan benzersiz kısa kod (örn. "ACME01")
    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(name = "contact_email", length = 150)
    private String contactEmail;

    @Column(length = 30)
    private String phone;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
