package com.ticketsystem.entity;

import com.ticketsystem.entity.enums.Role;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * EN: Represents a platform user. Every user (except SUPER_ADMIN, conceptually) belongs
 *     to a single Company, which drives tenant-based data access restrictions.
 * TR: Platform kullanıcısını temsil eder. Her kullanıcı (kavramsal olarak SUPER_ADMIN hariç)
 *     tek bir Company'ye bağlıdır; bu bağlılık kiracı bazlı veri erişim kısıtlarını belirler.
 */
@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(columnNames = "email"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(nullable = false, length = 150)
    private String email;

    // EN: BCrypt-hashed password, never returned in DTOs
    // TR: BCrypt ile hash'lenmiş şifre, hiçbir zaman DTO'larda döndürülmez
    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Role role;

    // EN: Nullable ONLY for SUPER_ADMIN (platform-level user with no single tenant)
    // TR: Sadece SUPER_ADMIN için null olabilir (tek bir kiracıya bağlı olmayan platform kullanıcısı)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // EN: Convenience helper used by security layer to avoid null pointer issues
    // TR: Güvenlik katmanında null kontrolü kolaylaştırmak için yardımcı metot
    public Long getCompanyId() {
        return company != null ? company.getId() : null;
    }
}
